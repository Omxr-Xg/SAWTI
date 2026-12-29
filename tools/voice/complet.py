import os,sys,subprocess,zipfile,tempfile
from pathlib import Path
os.umask(0o077)
os.environ.update(HF_HUB_OFFLINE="1",TRANSFORMERS_OFFLINE="1",HF_HUB_DISABLE_TELEMETRY="1")
import derja as d, sawti, numpy as np

catalogue=Path(__file__).with_name("catalogue.txt").read_text(encoding="utf8").splitlines()
def main():
    if "--accord" not in sys.argv: sys.exit("Ajouter --accord si la personne autorise la synthèse.")
    from lot import selected
    root=selected()
    prior=max((root/"voix1-pilote").glob("export-*/SAWTI-voix1.zip"),key=lambda p:p.stat().st_mtime)
    ref=d.load(root/"derja-v1/references.json")[0]
    folder=root/"complet-v1"
    folder.mkdir(exist_ok=True)
    with zipfile.ZipFile(prior) as old:
        kept={old.read(n).decode("utf8"):old.read(n[:-3]+"wav") for n in old.namelist() if n.endswith(".txt")}
    if not kept or not kept.keys()<=set(catalogue): sys.exit("Vérifier le pack initial.")
    print(len(kept),"phrases conservées. Les autres seront générées sur ce Mac.")
    model=None
    files={}
    for i,text in enumerate(catalogue,1):
        f=folder/f"{i}.wav"
        if text in kept:
            if not f.exists(): f.write_bytes(kept[text])
        elif not f.exists():
            import mlx.core as mx
            if model is None: model=d.omni()
            print(i,"/",len(catalogue),text,flush=True)
            for seed in [137,245,366]:
                mx.random.seed(seed)
                np.random.seed(seed)
                part=next(model.generate(text=text,language="aeb",ref_text=ref["text"],ref_audio=str(root/ref["name"])))
                x=np.asarray(part.audio,dtype=np.float32).reshape(-1)
                if part.sample_rate!=24000 or not np.isfinite(x).all(): continue
                try: data=sawti.wav((np.clip(x,-1,1)*32767).astype("<i2").tobytes())
                except ValueError: continue
                tmp=f.with_suffix(".part")
                tmp.write_bytes(data)
                tmp.replace(f)
                break
        if not f.exists():
            print("Échec audio",i)
            continue
        sawti.wav(sawti.pcm(f.read_bytes()))
        files[i]=f
    review=folder/"controle.json"
    status=d.load(review) if review.exists() else {}
    if "--ecouter" in sys.argv:
        for i in [121,122,123,43]+[k for k in files if k not in (121,122,123,43)]:
            if i not in files or str(i) in status or catalogue[i-1] in kept: continue
            while True:
                print(i,catalogue[i-1])
                d.play(files[i])
                ans=input("o garder / n exclure / Entrée réécouter / q arrêter et exporter > ").strip()
                if ans in ("o","n","q"): break
            if ans=="q": break
            status[str(i)]=ans
            d.store(review,status)
    dest=Path(tempfile.mkdtemp(dir=folder,prefix="envoi-"))/"SAWTI-prive.zip"
    included={i:f for i,f in files.items() if status.get(str(i))!="n"}
    with zipfile.ZipFile(dest,"x",zipfile.ZIP_DEFLATED) as z:
        for i,f in included.items(): z.write(f,f"{i}.wav")
        z.writestr("catalogue.txt","".join((text if i in included else "")+"\n" for i,text in enumerate(catalogue,1)))
        z.writestr("controle.txt","".join(f"{i}\n" for i in included if catalogue[i-1] in kept or status.get(str(i))=="o"))
    print(len(included),"sons exportés sur",len(catalogue),"•",sum(catalogue[i-1] not in kept and status.get(str(i))!="o" for i in included),"sans écoute confirmée.")
    print(dest)
    if sys.platform=="darwin": subprocess.run(["open","-R",str(dest)])
if __name__=="__main__": main()
