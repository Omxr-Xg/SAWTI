# Voix sur Android · essai 0.10

La voix embarquée pour les textes inédits vise les appareils ARM64 récents comme le Galaxy S24. Cet essai demande environ 701 Mo de stockage supplémentaire et peut mobiliser plus de 1 Go de mémoire à l’exécution. Prévoir de la marge. Chaque phrase peut prendre plusieurs dizaines de secondes. La qualité est variable, avec un risque de mots déformés ou omis. Faire un premier essai accompagné et garder un autre moyen d’appeler à l’aide.

## Activer

1. Installer l’APK en mise à jour. En cas d’erreur de signature, conserver l’installation existante et les données.
2. Sur Wi-Fi, en mode complet, ouvrir **صوتي بلا ماك · BETA** en bas de l’accueil, puis **نزّل الصوت**. Garder l’application ouverte. Le téléchargement en provenance de Hugging Face est direct. Les trois fichiers sont contrôlés par SHA-256 avant installation. Si une interruption survient, relancer depuis ce menu pour tenter la reprise.
3. Quand le téléphone indique que la voix est prête, passer en mode avion pour l’essai. Saisir une phrase qui ne figure pas dans le catalogue, comme « نحب نخرج شوية للبحر ». Appuyer sur **احكي**. Le bouton d’arrêt interrompt la demande. Une génération interrompue peut encore occuper le processeur le temps de terminer l’étape en cours, sans lecture tardive.
4. Contrôler l’intelligibilité, les négations, le délai, l’accent et la ressemblance avec la personne. Tester les mots français, les noms et les nombres séparément. Si la qualité est insuffisante, utiliser **وقّف** dans le menu du moteur. Pour éviter tout recours à un Mac associé précédemment, ouvrir le menu du Mac et choisir **افصل الماك**.

## Ordre des voix

Enregistrement personnalisé associé au texte, puis clip intégré, puis moteur de génération sur téléphone si activé. Sinon le Mac est utilisé s’il a été associé. En cas d’échec du moteur choisi, SAWTI essaie la voix arabe Android disponible hors ligne. Le bouton d’aide reste local. Les enregistrements déjà présents ne sont pas régénérés. Les brouillons ne sont pas envoyés à Hugging Face. Le clavier et les réglages du système restent indépendants.

## Origine et limites

La référence de cette expérience est encodée à partir de la phrase synthétique validée numéro 69, « نحب نحكي معاك ». L’échantillon original de la personne est resté sur le Mac. Le modèle reçoit la consigne linguistique aeb. Les longs messages sont séparés en passages de 56 caractères maximum. L’application garde seulement le dernier son généré en mémoire pour accélérer une répétition, jusqu’au déchargement du moteur. Les trois réseaux ou fichiers nécessaires au calcul sont téléchargés depuis les révisions fixées dans PhoneVoice.java.

- [OmniVoice](https://huggingface.co/k2-fsa/OmniVoice) de Zhu et coll. Modèle sous licence CC BY-NC, usage non commercial.
- [Modèle converti en ONNX par gluschenko](https://huggingface.co/gluschenko/omnivoice-onnx), variante qint8 par canal.
- [Décodeur et tokenizer de hussainak11](https://huggingface.co/hussainak11/omnivoice-mobile-onnx).
- [ONNX Runtime](https://github.com/microsoft/onnxruntime), version Android 1.24.3.

La génération a été exercée sur CPU Linux avec le code Java du moteur. Le téléchargement dans l’application, la vitesse, la mémoire et la lecture sur le Samsung restent à vérifier sur appareil physique. Aucun hébergement de serveur n’est nécessaire.

## Vérification sur poste de développement

Depuis la racine, préparer MODEL_DIR avec les trois fichiers listés dans PhoneVoice.java, puis définir ORT_JAR vers com.microsoft.onnxruntime:onnxruntime:1.24.3 pour le poste de développement. Avec un JDK 17 et Bash, exécuter

    mkdir -p build/check
    javac -cp "$ORT_JAR" -d build/check app/src/main/java/tn/sawti/{Words,VoicePack,DerjaEngine}.java tools/mobile/Check.java
    java -cp "build/check:$ORT_JAR" tn.sawti.Check "$MODEL_DIR"

Trois fichiers sample*.wav sont écrits dans MODEL_DIR. Comparer les mots entendus et les textes de la console. La génération doit être évaluée à l’oreille, même si les fichiers ont un format correct.
