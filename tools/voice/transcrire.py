import sys, os, json, subprocess
from pathlib import Path
os.umask(0o077)
os.environ["HF_HUB_DISABLE_TELEMETRY"]="1"
mode = sys.argv[1] if len(sys.argv)>1 else "essai"
if mode not in ("modele","essai","tout"): sys.exit("Choisir modele, essai ou tout.")
if mode!="modele": os.environ["HF_HUB_OFFLINE"]="1"
from huggingface_hub import snapshot_download
model = snapshot_download("mlx-community/whisper-large-v3-mlx",allow_patterns=["config.json","weights.npz"],local_files_only=mode!="modele")
if mode=="modele":
    print("Modèle en cache. Prêt pour l’essai local.")
    sys.exit()
import numpy as np
from scipy.io.wavfile import read
from scipy.signal import resample_poly
import mlx_whisper
from lot import selected
root=selected()
rows=json.loads((root/"revue.json").read_text(encoding="utf8"))
path=root/"whisper-relecture.json"
db=json.loads(path.read_text(encoding="utf8")) if path.exists() else {}
def save():
    tmp=path.with_suffix(".tmp")
    tmp.write_text(json.dumps(db,ensure_ascii=False,indent=2),encoding="utf8")
    tmp.replace(path)
if mode=="essai":
    clean=[r for r in rows if not r["alertes"] and r["texte"] is None]
    rows=[clean[i] for i in np.linspace(0,len(clean)-1,min(5,len(clean)),dtype=int)]
print("Entrée = valider, /r = réécouter, /p = passer, /x = écarter, /q = quitter. Sinon écris la correction.")
for i,row in enumerate(rows,1):
    name=row["wav"]
    audio=root/name
    if row["texte"] is not None or db.get(name,{}).get("valide") is not None: continue
    print(i,"/",len(rows),name,*row["alertes"],flush=True)
    if name not in db:
        rate,x=read(audio)
        assert rate==24000 and x.ndim==1 and x.dtype==np.int16
        samples=resample_poly(x.astype(np.float32)/32768,2,3).astype(np.float32)
        result=mlx_whisper.transcribe(samples,path_or_hf_repo=str(model),language="ar",task="transcribe",temperature=0.0,condition_on_previous_text=False,verbose=None)
        db[name]={"proposition":result["text"].strip(),"valide":None}
        save()
    draft=db[name]["proposition"]
    while True:
        print(draft or "(aucune proposition)")
        subprocess.run(["afplay",str(audio)],check=True)
        ans=input("> ").strip()
        if ans=="/q": sys.exit()
        if ans=="/r" or not (ans or draft): continue
        if ans=="/p": break
        db[name]["valide"]="" if ans=="/x" else (ans or draft)
        save()
        break
good=[v for v in db.values() if v["valide"]]
print("Validés",len(good),"dont sans correction",sum(v["valide"]==v["proposition"] for v in good))
