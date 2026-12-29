# Préparer la voix sur Mac Apple Silicon

Essai expérimental en arabe avec Chatterbox Multilingual et MLX Audio. Le modèle peut changer l’accent, omettre une négation ou inventer un mot. Vérifier chaque sortie avec la personne. Son accord doit couvrir l’imitation de sa voix et son utilisation sur le téléphone. Aucun besoin de transmettre les vocaux au développeur.

## Préparer le Mac

Installer Python 3.12 pour macOS depuis python.org. Décompresser le kit. Dans Terminal, taper `cd ` puis glisser le dossier contenant sawti.py et valider. Prévoir plusieurs Go pour les modèles. Garder la même fenêtre ouverte.

    python3.12 -m venv .venv
    .venv/bin/python -m pip install -r requirements.txt
    .venv/bin/python sawti.py modeles
    KIT="$PWD"
    PY="$KIT/.venv/bin/python"
    mkdir -m 700 "$HOME/Sawti-prive" && cd "$HOME/Sawti-prive"
    pwd

Vérifier que le dossier actif est Sawti-prive, hors synchronisation. Si le dossier existe déjà, y entrer avec `cd "$HOME/Sawti-prive"`. Couper le réseau. Copier dans ce dossier un seul vocal WhatsApp où elle parle seule, clairement, sans musique. Le nom utilisé ici est vocal.opus. Garder son vrai format.

## Essayer deux phrases

Choisir le début en secondes pour isoler 6 à 10 secondes. Écouter la référence avant de continuer. Arrêter si une autre personne est audible.

    "$PY" "$KIT/sawti.py" extraire vocal.opus --debut 1 --duree 8 --accord
    afplay reference.wav

Commencer par deux phrases courantes. La génération reste à tester sur le Mac M4.

    sed -n '6,7p' "$KIT/phrases.txt" > deux.txt
    "$PY" "$KIT/sawti.py" generer reference.wav essai --phrases deux.txt --accord
    afplay essai/001.wav
    afplay essai/002.wav

Si elle reconnaît sa voix et valide le sens des deux phrases, créer le pack.

    "$PY" "$KIT/sawti.py" exporter essai voix.zip

Transférer uniquement voix.zip par câble et choisir الأصوات والاقتراحات puis اختار ملفّ أصوات ZIP. Chaque extrait doit être réécouté avant activation. Pour les douze phrases, relancer generer avec un nouveau dossier et sans --phrases. Employer des noms de sortie neufs. Les fichiers restent lisibles par le compte Mac. Protéger les copies et supprimer les essais inutiles, y compris le ZIP transféré après import. La suppression dans SAWTI laisse ces originaux intacts.
