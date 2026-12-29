"""Essais locaux SAWTI. Ne modifie ni les WAV ni les relectures de l'atelier."""
import argparse, json, os, random, re, subprocess, sys, tempfile, unicodedata, zipfile
from pathlib import Path
import numpy as np
import sawti

BASE = Path.home() / "Sawti-prive"
REPO = "mlx-community/OmniVoice-bfloat16"
REV = "6119f7072580cc30c3cbdf496269216b03ad9742"
TARGET = "نحب نحكي معاك"
RATE = 24000

def load(p):
    return json.loads(p.read_text(encoding="utf8"))

def store(p, obj):
    tmp = p.with_suffix(".tmp")
    tmp.write_text(json.dumps(obj, ensure_ascii=False, indent=2), encoding="utf8")
    tmp.replace(p)

def model_path(online=False):
    from huggingface_hub import snapshot_download
    return snapshot_download(REPO, revision=REV, local_files_only=not online,
                             allow_patterns=["*.json","*.safetensors","*.jinja","audio_tokenizer/*"])

def omni():
    import mlx.core as mx
    from transformers import AutoTokenizer
    from mlx_audio.codec.models.higgs_audio.higgs_audio import HiggsAudioTokenizer
    from mlx_audio.tts.models.omnivoice.omnivoice import Model, OmniVoiceConfig
    folder = Path(model_path())
    net = Model(OmniVoiceConfig.from_dict(load(folder/"config.json")))
    weights = net.sanitize(dict(mx.load(str(folder/"model.safetensors"))))
    net.load_weights(list(weights.items()))
    mx.eval(net.parameters())
    net.text_tokenizer = AutoTokenizer.from_pretrained(str(folder),local_files_only=True)
    net.audio_tokenizer = HiggsAudioTokenizer.from_pretrained(str(folder))
    return net

def candidates(root):
    db = load(root/"whisper-relecture.json")
    for r in load(root/"revue.json"):
        name = r["wav"]
        if not re.fullmatch(r"V[0-9]+-[0-9]+\.wav",name): continue
        text = db.get(name,{}).get("valide")
        if not text or r["alertes"] or not 2 <= r["fin"]-r["debut"] <= 12: continue
        raw = sawti.pcm((root/name).read_bytes())
        x = np.frombuffer(raw,dtype="<i2").astype(float)/32768
        seconds = len(x)/RATE
        if len(x)<480: continue
        frames = x[:len(x)//480*480].reshape(-1,480)
        dbfs = 10*np.log10(np.mean(frames**2,axis=1)+1e-12)
        lo,hi = np.percentile(dbfs,[10,90])
        if hi < -45: continue
        score = min(hi-lo,38)-2*abs(seconds-7)-max(0,-26-hi)-1000*np.mean(abs(x)>.99)
        yield dict(name=name,text=text,seconds=seconds,score=float(score))

def ranked(rows):
    seen, first, rest = set(), [], []
    for row in sorted(rows,key=lambda r:-r["score"]):
        if not 2 <= row["seconds"] <= 10: continue
        source = row["name"].split("-")[0]
        (first if source not in seen else rest).append(row)
        seen.add(source)
    return first+rest

def play(path):
    subprocess.run(["afplay",str(path)],check=True)

def check(root,r):
    while True:
        print(r["name"],round(r["seconds"],1),"s •",r["text"])
        play(root/r["name"])
        choice = input("o = exact et autorisé, r = réécouter, Entrée = passer, q = finir, ou écrire le texte corrigé > ").strip()
        if choice=="q": return None
        if not choice: return False
        if choice=="r": continue
        if choice=="o": return r
        r = dict(r,text=choice)

def references(root, rows, out):
    p = out/"references.json"
    refs = load(p) if p.exists() else []
    print("Garde seulement la voix seule, nette, sans information privée. Vérifie aussi les mots français.")
    for r in ranked(rows):
        if len(refs)>=3: break
        if any(x["name"]==r["name"] for x in refs): continue
        accepted = check(root,r)
        if accepted is None: break
        if accepted:
            refs.append(accepted)
            store(p,refs)
    return refs

def generate(root,out,refs,engine):
    import mlx.core as mx
    model = None
    files = []
    for i,r in enumerate(refs,1):
        dest = out/f"{engine}-{i}.wav"
        if not dest.exists():
            if model is None:
                if engine=="omni": model=omni()
                else:
                    from mlx_audio.tts import load as load_tts
                    model=load_tts(sawti.MODEL)
            mx.random.seed(42)
            np.random.seed(42)
            opts = dict(language="aeb",ref_text=r["text"]) if engine=="omni" else dict(lang_code="ar",temperature=.7,max_new_tokens=350,verbose=False)
            print("Génération",i,"sur",len(refs),flush=True)
            part = next(model.generate(text=TARGET,ref_audio=str(root/r["name"]),**opts))
            x = np.asarray(part.audio,dtype=np.float32).reshape(-1)
            if part.sample_rate!=RATE or not np.isfinite(x).all(): raise ValueError("Audio inattendu")
            data = sawti.wav((np.clip(x,-1,1)*32767).astype("<i2").tobytes())
            tmp=dest.with_suffix(".part")
            tmp.write_bytes(data)
            tmp.replace(dest)
        files.append(dest.name)
    return files

def compare(out):
    files=sorted(p.name for p in out.glob("*.wav"))
    if not files: sys.exit("Aucun essai disponible.")
    random.SystemRandom().shuffle(files)
    ratings={}
    print("Phrase attendue •",TARGET)
    for i,f in enumerate(files,1):
        while True:
            print("Essai",i,"/",len(files))
            play(out/f)
            s=input("Sur 5 • ressemblance accent naturel (ex. 3 4 2), x si mots incorrects, Entrée pour réécouter > ").strip()
            if s=="x": ratings[f]=None; break
            if re.fullmatch(r"[0-5] [0-5] [0-5]",s):
                ratings[f]=list(map(int,s.split())); break
    store(out/"notes.json",ratings)
    print("Résultats • ressemblance, accent, naturel")
    for f,v in ratings.items(): print(f,v if v else "mots incorrects")
    print("Dossier privé",out)

def originals(root,rows,query):
    matches = [r for r in rows if query.casefold() in r["text"].casefold()]
    if not matches: sys.exit("Aucune correspondance dans les transcriptions candidates.")
    print("Vérifie le texte exact et le sens hors contexte. Exclure toute information privée.")
    clips={}
    for r in matches:
        selected=check(root,r)
        if selected is None: break
        if not selected: continue
        t=selected["text"]
        if len(t.encode("utf-16-le"))>400 or any(unicodedata.category(c) in ("Cc","Cf") or c=="�" for c in t) or not any(c.isalnum() for c in t) or t in clips:
            print("Libellé invalide ou déjà choisi. Extrait ignoré.")
            continue
        clip=sawti.wav(sawti.pcm((root/r["name"]).read_bytes()))
        if sum(map(len,clips.values()))+len(clip)>12*1024**2 or len(clips)>=120:
            print("Lot plein. Reprendre avec une recherche plus précise.")
            break
        clips[t]=clip
    if clips and input(f"Exporter {len(clips)} originaux pour SAWTI ? o pour confirmer > ").strip()=="o":
        folder=Path(tempfile.mkdtemp(prefix="originaux-",dir=root))
        with zipfile.ZipFile(folder/"voix.zip","x",zipfile.ZIP_DEFLATED) as z:
            for i,(text,data) in enumerate(clips.items(),1):
                z.writestr(f"{i:03}.txt",text.encode())
                z.writestr(f"{i:03}.wav",data)
        print(folder/"voix.zip")

def main():
    os.umask(0o077)
    os.environ["HF_HUB_DISABLE_TELEMETRY"]="1"
    parser=argparse.ArgumentParser()
    parser.add_argument("action",choices=["modele","essai","chatterbox","ecouter","originaux"])
    parser.add_argument("--accord",action="store_true")
    parser.add_argument("--mot",default="")
    parser.add_argument("--lot",default=None)
    args=parser.parse_args()
    if args.action=="modele":
        model_path(True)
        print("OmniVoice en cache.")
        return
    os.environ.update(HF_HUB_OFFLINE="1",TRANSFORMERS_OFFLINE="1")
    if not args.lot:
        from lot import selected
        args.lot=selected().name
    if not re.fullmatch("lot-[0-9]{8}-[0-9]{6}",args.lot): parser.error("Nom de lot incorrect")
    root=BASE/args.lot
    if not (root/"whisper-relecture.json").exists(): sys.exit("Lot ou relecture introuvable dans Sawti-prive.")
    out=root/"derja-v1"
    out.mkdir(exist_ok=True)
    if args.action=="ecouter": return compare(out)
    if not args.accord: parser.error("--accord confirme l’accord de la personne pour cet usage.")
    rows=list(candidates(root))
    if args.action=="originaux": return originals(root,rows,args.mot)
    refs=references(root,rows,out)
    if not refs: sys.exit("Aucune référence choisie.")
    generate(root,out,refs,"omni" if args.action=="essai" else "chatterbox")
    compare(out)

if __name__=="__main__":
    try: main()
    except (KeyboardInterrupt,EOFError): print("Arrêt. Les extraits déjà créés restent disponibles.")
