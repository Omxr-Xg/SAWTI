# Voix sur Android · 1.0 RC1

La voix embarquée pour les textes inédits vise les appareils ARM64 récents comme le Galaxy S24. Cet essai demande environ 701 Mo de stockage supplémentaire et peut mobiliser plus de 1 Go de mémoire à l’exécution. Prévoir de la marge. Chaque phrase peut prendre plusieurs dizaines de secondes. La qualité est variable, avec un risque de mots déformés ou omis. Faire un premier essai accompagné et garder un autre moyen d’appeler à l’aide.

## Ajouter un profil vocal

1. Ouvrir **⚙ → التدريب**. Sur Wi-Fi, télécharger les modèles depuis Hugging Face, soit 1,03 Go au total ou 331 Mo supplémentaires si le moteur de base est déjà installé. La somme SHA-256 de chaque fichier est contrôlée au téléchargement.
2. Revenir dans cet onglet et choisir **زيد صوت من تسجيل**. Sélectionner un fichier audio lisible par Android, par exemple un M4A AAC sur le téléphone. Un fournisseur de fichiers distant peut télécharger la source.
3. Indiquer la seconde de départ et une durée de 1 à 8 secondes. Privilégier une phrase complète, sans musique ni autre locuteur. Confirmer avoir le droit de générer des phrases avec cette voix. Écouter et ajuster le découpage.
4. Nommer le profil et transcrire exactement le passage en tunisien. Choisir **حضّر الصوت وجرّب**. Garder SAWTI ouvert pendant le calcul. Écouter « عسلامة، شنوة حوالك؟ ». Si la voix ou les mots ne conviennent pas, changer de passage ou fermer.
5. Confirmer avec **موافق، سجّل واستعمل الصوت** pour conserver le profil et activer la génération locale. Répéter ces étapes pour une autre voix. Le profil sélectionné sert aux textes inédits. La mise en mémoire des résultats est vidée lors du changement de profil.

Le nom, la transcription et les codes audio sont des données sensibles. Ils restent dans les préférences privées du téléphone, hors sauvegarde Android, sans chiffrement applicatif supplémentaire. SAWTI ne conserve pas de copie du fichier importé. **امسح الصوت** supprime le profil et laisse le fichier source intact. Supprimer le profil actif rétablit la référence du projet.

## Activer le moteur de base

1. Installer l’APK en mise à jour. En cas d’erreur de signature, conserver l’installation existante et les données.
2. Sur Wi-Fi, en mode complet, ouvrir **صوتي بلا ماك · BETA** en bas de l’accueil, puis **نزّل الصوت**. Garder l’application ouverte. Le téléchargement en provenance de Hugging Face est direct. Les trois fichiers sont contrôlés par SHA-256 avant installation. Si une interruption survient, relancer depuis ce menu pour tenter la reprise.
3. Quand le téléphone indique que la voix est prête, passer en mode avion pour l’essai. Saisir une phrase qui ne figure pas dans le catalogue, comme « نحب نخرج شوية للبحر ». Appuyer sur **احكي**. Le bouton d’arrêt interrompt la demande. Une génération interrompue peut encore occuper le processeur le temps de terminer l’étape en cours, sans lecture tardive.
4. Contrôler l’intelligibilité, les négations, le délai, l’accent et la ressemblance avec la personne. Tester les mots français, les noms et les nombres séparément. Si la qualité est insuffisante, utiliser **وقّف** dans le menu du moteur. Pour éviter tout recours à un Mac associé précédemment, ouvrir le menu du Mac et choisir **افصل الماك**.

## Ordre des voix

Enregistrement personnalisé associé au texte, puis clip intégré, puis moteur de génération sur téléphone si activé. Sinon le Mac est utilisé s’il a été associé. En cas d’échec du moteur choisi, SAWTI essaie la voix arabe Android disponible hors ligne. Le bouton d’aide reste local. Les enregistrements déjà présents ne sont pas régénérés. Les brouillons ne sont pas envoyés à Hugging Face. Le clavier et les réglages du système restent indépendants.

## Origine et limites

La référence par défaut est encodée à partir de la phrase synthétique validée numéro 69, « نحب نحكي معاك ». Six autres expressions originales sont distribuées dans le catalogue. Le modèle reçoit la consigne linguistique aeb. Les longs messages sont séparés en passages de 56 caractères maximum. L’application garde les huit derniers segments générés en mémoire pour accélérer une répétition, jusqu’au déchargement du moteur. Les trois réseaux ou fichiers nécessaires au calcul sont téléchargés depuis les révisions fixées dans PhoneVoice.java.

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
