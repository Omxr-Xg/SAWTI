"""SAWTI • Serveur vocal local, un téléphone à la fois."""
import hashlib, time
import argparse, base64, hmac, ipaddress, os, secrets, socket, ssl, struct, subprocess, sys
from pathlib import Path
os.umask(0o077)
os.environ.update(HF_HUB_OFFLINE="1",TRANSFORMERS_OFFLINE="1",HF_HUB_DISABLE_TELEMETRY="1")
import derja as d
import sawti
import numpy as np

PORT=48731
HOME=d.BASE/"liaison"
NETWORKS=[ipaddress.ip_network(x) for x in ("10.0.0.0/8","172.16.0.0/12","192.168.0.0/16")]

def local(addr):
    return any(ipaddress.ip_address(addr) in n for n in NETWORKS)

def address():
    for name in ["en0","en1","en2","en3","en4","en5"]:
        p=subprocess.run(["/usr/sbin/ipconfig","getifaddr",name],capture_output=True,text=True)
        if p.returncode==0 and p.stdout.strip() and local(p.stdout.strip()): return p.stdout.strip()
    sys.exit("Connecte le Mac au Wi-Fi privé ou indique --ip suivi de son adresse IPv4 privée.")

def security(ip,rotate=False):
    HOME.mkdir(mode=0o700,parents=True,exist_ok=True)
    key=HOME/"mac.key"
    cert=HOME/"mac.pem"
    token=HOME/"acces"
    if rotate or not all(p.is_file() for p in [key,cert,token]):
        cfg=HOME/"ssl.cnf"
        cfg.write_text("[req]\ndistinguished_name=dn\nprompt=no\nx509_extensions=ext\n[dn]\nCN=SAWTI\n[ext]\nbasicConstraints=critical,CA:FALSE\nkeyUsage=critical,digitalSignature,keyEncipherment\nextendedKeyUsage=serverAuth\n")
        subprocess.run(["/usr/bin/openssl","req","-new","-x509","-newkey","rsa:2048","-nodes","-sha256","-days","365","-config",str(cfg),"-keyout",str(key),"-out",str(cert)],check=True,stdout=subprocess.DEVNULL,stderr=subprocess.PIPE)
        token.write_text(secrets.token_hex(32))
    ctx=ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    ctx.minimum_version=ssl.TLSVersion.TLSv1_2
    ctx.load_cert_chain(cert,key)
    secret=token.read_text().strip()
    der=ssl.PEM_cert_to_DER_cert(cert.read_text())
    return ctx,secret.encode(),der

class Pairing:
    def __init__(self,der):
        self.cert=der
        self.fingerprint=hashlib.sha256(der).hexdigest()[:16].upper()
        self.pin=f"{secrets.randbelow(1000000):06}"
        self.left=5
        self.expires=time.monotonic()+600

    def confirm(self,code):
        if self.left<=0 or time.monotonic()>self.expires: return False
        self.left-=1
        if not hmac.compare_digest(code,self.pin.encode()): return False
        self.left=0
        return True

def synthesizer():
    import mlx.core as mx
    from lot import selected
    root=selected()
    ref=d.load(root/"derja-v1/references.json")[0]
    audio=root/ref["name"]
    if not audio.is_file(): sys.exit("Référence 1 introuvable. Conserver le dossier Sawti-prive.")
    model=d.omni()
    def speak(text):
        mx.random.seed(42)
        np.random.seed(42)
        sample=next(model.generate(text=text,language="aeb",ref_text=ref["text"],ref_audio=str(audio)))
        x=np.asarray(sample.audio,dtype=np.float32).reshape(-1)
        if sample.sample_rate!=24000 or not np.isfinite(x).all(): raise ValueError()
        return sawti.wav((np.clip(x,-1,1)*32767).astype("<i2").tobytes())
    return speak

def serve_one(sock,ctx,secret,speak,pair):
    raw,peer=sock.accept()
    with raw:
        if not local(peer[0]): return
        raw.settimeout(5)
        if raw.recv(1,socket.MSG_PEEK)==b"C":
            if raw.recv(1)==b"C":
                raw.sendall(struct.pack("!I",len(pair.cert))+pair.cert)
            return
        with ctx.wrap_socket(raw,server_side=True) as conn:
            with conn.makefile("rb") as f:
                op=f.read(1)
                if op==b"P":
                    if pair.confirm(f.read(6)):
                        conn.sendall(secret)
                        print("Téléphone associé. Code désactivé.",flush=True)
                    return
                if not hmac.compare_digest(op+f.read(63),secret): return
                n=struct.unpack("!I",f.read(4))[0]
                if not 1<=n<=224: return
                data=f.read(n)
                if len(data)!=n:return
                text=data.decode("utf8").strip()
                if not text or len(text)>56:return
                result=speak(text)
                conn.sendall(struct.pack("!I",len(result))+result)

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--accord",action="store_true",required=True)
    parser.add_argument("--renouveler",action="store_true")
    parser.add_argument("--ip")
    opts=parser.parse_args()
    ip=opts.ip or address()
    if not local(ip):sys.exit("Utiliser une adresse privée du réseau local.")
    ctx,secret,der=security(ip,opts.renouveler)
    print("Chargement de la référence 1 et d’OmniVoice…",flush=True)
    speak=synthesizer()
    with socket.socket(socket.AF_INET,socket.SOCK_STREAM) as sock:
        sock.setsockopt(socket.SOL_SOCKET,socket.SO_REUSEADDR,1)
        sock.bind((ip,PORT))
        sock.listen(3)
        print("SAWTI prête sur",ip,"• laisser ce Terminal ouvert. Ctrl+C pour arrêter.",flush=True)
        pair=Pairing(der)
        print("Empreinte à comparer sur le téléphone",pair.fingerprint)
        print("Code à usage unique valable 10 minutes",pair.pin,flush=True)
        while True:
            try:serve_one(sock,ctx,secret,speak,pair)
            except (OSError,struct.error,ValueError,RuntimeError,StopIteration):
                print("Demande interrompue ou audio indisponible.",flush=True)
if __name__=="__main__":
    try:main()
    except KeyboardInterrupt: print("SAWTI arrêtée.")
