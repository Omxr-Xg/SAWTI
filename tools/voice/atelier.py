"""SAWTI • préparation locale. Depuis le dossier du kit : python atelier.py puis python atelier.py ecouter"""
import datetime, hashlib, json, os, shutil, subprocess, sys, wave
from pathlib import Path
import numpy as np

RATE = 24000
BASE = Path.home() / "Sawti-prive"
SOURCE = Path("voix_maman")

def save(path, data):
    temp = path.with_suffix(".tmp")
    temp.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf8")
    temp.replace(path)

def read(path):
    return json.loads(path.read_text(encoding="utf8"))

def write_wav(path, samples):
    with wave.open(str(path), "wb") as w:
        w.setparams((1, 2, RATE, 0, "NONE", ""))
        w.writeframes(samples.tobytes())

def segments(x):
    # Énergie par tranches de 20 ms. Conserver les passages longs pour la revue.
    step = RATE // 50
    y = np.pad(x.astype(float), (0, (-len(x)) % step)).reshape(-1, step)
    levels = 10*np.log10(np.mean(y*y, axis=1)/32768**2 + 1e-12)
    threshold = np.clip(np.percentile(levels, 95)-23, -58, -32)
    active = np.flatnonzero(levels > threshold)
    for block in np.split(active, np.flatnonzero(np.diff(active) >= 24)+1):
        if not len(block):
            continue
        a,b = max(0,(int(block[0])-9)*step), min(len(x),(int(block[-1])+11)*step)
        flags = []
        if b-a < RATE: flags.append("court")
        if b-a > 15*RATE: flags.append("long, à redécouper")
        if np.mean(np.abs(x[a:b].astype(float)) >= 32760) > .001: flags.append("saturation possible")
        if np.percentile(levels[block],95) < -35: flags.append("faible")
        if np.percentile(levels,10) > -36: flags.append("fond élevé ou parole continue")
        yield a,b,flags

def prepare():
    files = sorted(p for p in SOURCE.iterdir() if p.is_file() and p.suffix.lower()==".m4a")
    if not files: sys.exit("Aucun M4A trouvé dans voix_maman.")
    ff = shutil.which("ffmpeg")
    if not ff:
        import imageio_ffmpeg
        ff = imageio_ffmpeg.get_ffmpeg_exe()
    root = BASE / datetime.datetime.now().strftime("lot-%Y%m%d-%H%M%S")
    root.mkdir(parents=True)
    rows, records, seen = [], [], {}
    total = unique = errors = duplicates = 0
    for i,path in enumerate(files,1):
        ident = f"V{i:03}"
        record = dict(id=ident, source=path.name)
        records.append(record)
        try:
            data = subprocess.check_output([ff,"-nostdin","-v","error","-xerror","-protocol_whitelist","file,pipe","-i",str(path.resolve()),"-map","0:a:0","-ac","1","-ar",str(RATE),"-f","s16le","-"],stderr=subprocess.DEVNULL)
            if not data: raise ValueError()
        except (subprocess.CalledProcessError,ValueError):
            errors += 1
            record["erreur"] = True
            print(ident, "décodage impossible")
            continue
        x = np.frombuffer(data,dtype="<i2")
        total += len(x)
        record["secondes"] = len(x)/RATE
        digest = hashlib.sha256(data).hexdigest()
        if digest in seen:
            duplicates += 1
            record["doublon"] = seen[digest]
            continue
        seen[digest] = ident
        unique += len(x)
        write_wav(root/(ident+".wav"), x)
        count = 0
        for count,(a,b,flags) in enumerate(segments(x),1):
            clip = f"{ident}-{count:03}.wav"
            write_wav(root/clip,x[a:b])
            rows.append(dict(wav=clip, debut=a/RATE, fin=b/RATE, alertes=flags, texte=None))
        record["extraits"] = count
        print(ident, round(len(x)/RATE,2),"s •",count,"extraits")
    save(root/"inventaire.json",records)
    save(root/"revue.json",rows)
    if rows: save(BASE/"dernier.json",root.name)
    print("BILAN")
    print(len(files),"fichiers •", errors,"erreurs •",duplicates,"doublons exacts")
    print("Durée décodée",round(total/RATE,2),"s • hors doublons",round(unique/RATE,2),"s")
    print(len(rows),"extraits proposés dont",sum(bool(r["alertes"]) for r in rows),"signalés")
    print("Dossier",root.name)
    if rows: print("Pour écouter ce lot : python atelier.py ecouter",root.name)

def review():
    root = BASE / (sys.argv[2] if len(sys.argv)>2 else read(BASE/"dernier.json"))
    path = root/"revue.json"
    rows = read(path)
    print("Écris exactement les mots entendus, y compris le français. Entrée = réécouter, - = écarter, / = passer, q = quitter.")
    for row in rows:
        if row["texte"] is not None: continue
        print(row["wav"],round(row["fin"]-row["debut"],2),"s",", ".join(row["alertes"]))
        while True:
            subprocess.run(["afplay",str(root/row["wav"])],check=True)
            text = input("Transcription > ").strip()
            if not text: continue
            if text=="q": return
            if text=="/": break
            row["texte"] = "" if text=="-" else text
            save(path, rows)
            break
    print(sum(bool(r["texte"]) for r in rows),"transcriptions enregistrées")

if __name__ == "__main__":
    os.umask(0o077)
    try:
        if len(sys.argv)==1: prepare()
        elif sys.argv[1]=="ecouter": review()
        else: sys.exit("Utilisation : python atelier.py [ecouter [lot]]")
    except (EOFError, KeyboardInterrupt): print("Arrêt. Les réponses déjà validées sont conservées.")
    except (OSError, subprocess.CalledProcessError) as e: sys.exit(str(e))
