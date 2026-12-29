# Parole libre · Mac Apple Silicon

Les 123 expressions intégrées dans SAWTI 0.9 se lisent dès l’installation sur le téléphone, même sans Wi-Fi. Le Mac est facultatif. Pour les messages inédits, le téléphone utilise la voix système sauf si un Mac a été associé. Seuls les appareils associés au Mac qui détient la référence familiale peuvent lui demander de synthétiser du texte avec cette voix. Un autre utilisateur peut préparer sa propre référence avec son accord.

## Démarrage avec un lot OmniVoice déjà testé

Placer le dossier SAWTI-Live dans le kit existant. Ouvrir Terminal dans le dossier parent où se trouve .venv. Utiliser le même compte Mac qui a déjà téléchargé OmniVoice et évalué la référence 1.

    caffeinate -i .venv/bin/python SAWTI-Live/live.py --accord

Le serveur choisit le dernier lot connu par l’atelier. Pour le changer, définir la variable SAWTI_LOT avec le nom du dossier lot avant de lancer le serveur. Lancer avec --ip suivi de l’adresse du Wi-Fi privé si l’interface choisie est incorrecte. Autoriser les connexions locales de Python si macOS le demande. Laisser le Mac éveillé, le couvercle ouvert et la fenêtre active. Ctrl+C arrête le serveur.

## Sur le téléphone

1. Utiliser le même Wi-Fi privé que le Mac. Depuis l’accueil en mode complet, toucher صوتي مع الماك · BETA.
2. Saisir l’adresse IPv4 affichée dans Terminal. Toucher اربط.
3. Vérifier que les 16 caractères de l’empreinte correspondent exactement des deux côtés. En cas de différence, annuler. Sinon saisir le code temporaire à six chiffres et toucher فعّل. Ce code est utilisable une fois pendant dix minutes, avec cinq essais au maximum. Relancer le serveur pour obtenir un nouveau code.
4. Écrire une nouvelle phrase puis toucher احكي. Les messages longs sont découpés en passages de 56 caractères maximum. La génération peut prendre plusieurs secondes par passage. En cas d’échec du Mac, le téléphone essaie la voix système. L’aide reste locale.

Le serveur utilise le port TCP 48731. Il fournit son certificat public à la demande. Les échanges de code, les phrases et le son passent ensuite par TLS avec vérification du certificat associé. Aucun journal des textes. Ne pas exposer le port sur Internet. L’association persiste au redémarrage. Associer à nouveau si l’adresse change. Le bouton افصل الماك retire l’association sur le téléphone. Pour révoquer les accès sur le Mac, relancer une fois avec --renouveler puis associer à nouveau. Faire de même après expiration du certificat au bout d’un an. Ne pas distribuer le dossier liaison.
