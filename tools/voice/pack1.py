import os, sys, subprocess, tempfile
os.umask(0o077)
os.environ.update(HF_HUB_OFFLINE="1",TRANSFORMERS_OFFLINE="1",HF_HUB_DISABLE_TELEMETRY="1")
import derja as d
import sawti
import numpy as np

texts=[d.TARGET,"نحب نرتاح","نحب نشرب شوية ماء","ما فهمتنيش","توحّشتك","يعطيك الصحّة"]

def main():
    if "--accord" not in sys.argv: sys.exit("Utiliser --accord uniquement avec l’accord de la personne.")
    from lot import selected
    root=selected()
    previous=root/"derja-v1"
    ref=d.load(previous/"references.json")[0]
    work=root/"voix1-pilote"
    work.mkdir(exist_ok=True)
    files=[previous/"omni-1.wav"]
    model=None
    for i,text in enumerate(texts[1:],1):
        file=work/f"test-{i}.wav"
        if not file.exists():
            import mlx.core as mx
            if model is None: model=d.omni()
            print(i,"/ 5",text,flush=True)
            mx.random.seed(42)
            np.random.seed(42)
            part=next(model.generate(text=text,language="aeb",ref_text=ref["text"],ref_audio=str(root/ref["name"])))
            x=np.asarray(part.audio,dtype=np.float32).reshape(-1)
            if part.sample_rate!=24000 or not np.isfinite(x).all(): sys.exit("Sortie audio invalide")
            data=sawti.wav((np.clip(x,-1,1)*32767).astype("<i2").tobytes())
            tmp=file.with_suffix(".tmp")
            tmp.write_bytes(data)
            tmp.replace(file)
        files.append(file)
    selected=[]
    print("Vérifie les mots, la négation et la voix. Entrée pour réécouter, o pour garder, n pour écarter.")
    for text,file in zip(texts,files):
        while True:
            print(text)
            d.play(file)
            ans=input("o / n / Entrée > ").strip().lower()
            if ans=="o": selected.append((text,file))
            if ans in ("o","n"): break
    if not selected: return print("Aucun extrait sélectionné.")
    dest=d.Path(tempfile.mkdtemp(dir=work,prefix="export-"))
    (dest/"phrases.txt").write_text("\n".join(t for t,_ in selected)+"\n",encoding="utf8")
    for i,(_,file) in enumerate(selected,1):
        (dest/f"{i:03}.wav").write_bytes(file.read_bytes())
    pack=dest/"SAWTI-voix1.zip"
    sawti.pack(dest,pack)
    print(pack)
    if sys.platform=="darwin": subprocess.run(["open","-R",str(pack)])
if __name__=="__main__": main()
