import json, os, re
from pathlib import Path

def selected():
    base=Path.home()/"Sawti-prive"
    name=os.environ.get("SAWTI_LOT")
    if not name and (base/"dernier.json").exists():
        name=json.loads((base/"dernier.json").read_text())
    if not name or not re.fullmatch(r"lot-[0-9]{8}-[0-9]{6}",name):
        raise SystemExit("Définir SAWTI_LOT avec le nom du lot de l'atelier.")
    return base/name
