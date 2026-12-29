import sys,zipfile,tempfile,os
from pathlib import Path
base=Path(__file__).resolve().parent
sys.path.insert(0,str(base))
import sawti
os.umask(0o077)
expected=(base/"catalogue.txt").read_text().splitlines()
target=base.parents[1]/"app/src/main/assets/prive"
with zipfile.ZipFile(sys.argv[1]) as z:
    if any(e.file_size>720044 for e in z.infolist()): raise ValueError('Taille')
    labels=z.read("catalogue.txt").decode().splitlines()
    if len(labels)!=len(expected) or any(t and t!=s for t,s in zip(labels,expected)): raise ValueError("Catalogue")
    verified=set(z.read("controle.txt").decode().splitlines())
    assets={}
    for i,t in enumerate(labels,1):
        if t:
            raw=z.read(f"{i}.wav")
            if sawti.wav(sawti.pcm(raw))!=raw: raise ValueError("Format")
            assets[f"{i}.wav"]=raw
    if not assets: raise ValueError('Vide')
    print(len(assets),"sons dont",len(verified),"déclarés écoutés")
    if "--installer" in sys.argv:
        target.mkdir(exist_ok=False)
        for f,data in assets.items(): (target/f).write_bytes(data)
        (target/"catalogue.txt").write_bytes(z.read("catalogue.txt"))
        (target/"controle.txt").write_bytes(z.read("controle.txt"))
