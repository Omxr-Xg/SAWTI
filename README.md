# صوتي · SAWTI 0.7 · pilote

Prototype de communication en tunisien écrit en caractères arabes. Android 8 ou plus récent. Aucun compte, aucune permission réseau ni caméra. La permission micro est facultative et demandée uniquement à l’activation du mode sonore. Voir le [guide du balayage](BALAYAGE.md).

## Essai en mode avion

1. Activer le clavier arabe et installer une voix arabe hors ligne dans les paramètres de synthèse vocale du téléphone. Le moteur et le clavier sont des applications distinctes. Vérifier leurs réglages de confidentialité.
2. Choisir une des sept catégories puis une phrase. Un appui sur une phrase, un favori ou une suggestion déclenche immédiatement sa lecture. Toucher وقّف pour interrompre ou احكي pour répéter ou lire une saisie libre. La navigation et la frappe restent silencieuses. Les 120 formulations restent à valider avec les utilisateurs.
3. Taper نحب pour voir jusqu’à quatre propositions locales. Toucher ☆ pour mémoriser une phrase sur le téléphone et ★ pour la retirer. Vérifier après redémarrage.
4. Essayer تبسيط pour réduire le nombre de choix puis الكلّ pour revenir. Les boutons إي, لا et عاونّي lancent directement la lecture. ارجع restaure le brouillon après une réponse rapide. L’aide ne contacte personne. Garder un moyen de communication de secours.
5. En bas de l’accueil complet, ouvrir الأصوات والاقتراحات puis جرّب الصوت التونسي. Toucher اسمع التسجيل et écouter jusqu’au bout avant de choisir اعتمد التسجيل. Ignorer les phrases qui sonnent mal. Les douze extraits fictifs sont facultatifs. Pour les inclure dans une compilation, placer le pack fourni séparément dans app/src/main/assets/derja.zip avant de compiler. Le dépôt public fonctionne sans ce fichier et le test du pack est alors ignoré.
6. Le même menu permet d’importer un pack ZIP ou un fichier local pour la phrase écrite. Les nouveaux enregistrements validés sont copiés dans le stockage privé. Le retrait du dernier lien supprime cette copie. Les anciens liens dépendent toujours du fichier d’origine. Conserver les originaux en lieu sûr.

Sans enregistrement associé ni voix locale compatible, les phrases restent lisibles. Pour عاونّي بالله, un signal sonore local est tenté en dernier recours. Le volume multimédia, le Bluetooth et les réglages du téléphone influent sur son audibilité. Une voix arabe générique peut mal prononcer le tunisien. La synthèse personnalisée est expérimentale sur [Mac](tools/voice/README.md). Le suivi du regard reste à développer.

## Développement

Java et vues Android natives. Ouvrir le projet avec Android Studio, SDK 34 et JDK 17. Depuis la racine, avec ANDROID_HOME configuré, lancer

    ./gradlew clean assemblePilot testPilotUnitTest lintPilot

Le wrapper télécharge Gradle 8.9 et vérifie son empreinte. Les premiers tests téléchargent aussi les dépendances Robolectric. L’APK pilote est produit dans app/build/outputs/apk/pilot. Sa signature utilise la clé de test locale. Une compilation faite sur une autre machine utilisera généralement une autre clé et ne pourra pas remplacer cette installation. Ne pas désinstaller une version contenant des données à conserver.

Voir [l’audit et la recette sur téléphone](AUDIT-0.7.md) avant utilisation.

Tests du lexique depuis la racine avec un JDK moderne

    javac -encoding UTF-8 -d build/test app/src/main/java/tn/sawti/Words.java app/src/main/java/tn/sawti/Library.java tests/*.java
    java -ea -cp build/test tn.sawti.WordsTest
    java -ea -cp build/test tn.sawti.LibraryTest

Avant diffusion, tester notamment la taille du texte, le clavier ouvert, les erreurs audio et les appuis accidentels sur appareil réel. Utiliser une clé de production distincte.

## Bibliothèque locale

En mode complet, saisir le texte, revenir à l’accueil avec ارجع puis toucher جُملي en bas de l’accueil (صوتي) et choisir un sujet. Pour modifier, déplacer ou supprimer une phrase personnelle, la sélectionner et rouvrir جُملي. Les phrases fournies sont fixes. Un changement de texte conserve le favori et détache le son. Un changement de sujet seul conserve le son.

Library gère les suggestions et les modifications. AndroidStore conserve les clés SharedPreferences de la 0.1 et ajoute custom: suivi du texte pour les phrases personnelles. Les brouillons ne sont pas ajoutés au lexique sans action explicite. Le classement facultatif compte les choix de phrases fournies. Le désactiver efface les compteurs. La suppression du dernier lien vers un son libère le droit de lecture persistant sans effacer le fichier original.

Les tests JVM simples simulent le stockage. Les tests Robolectric exercent aussi les préférences Android simulées. Sur Android, vérifier la mise à jour depuis 0.1, la persistance après fermeture et la révocation des droits avec deux phrases partageant un fichier.

## Interface 0.4

Adaptation Android du [prototype Figma Make sur sigma](https://github.com/Omxr-Xg/SAWTI/tree/69002cb614e8c1dd2b1bcf2886d943102d8986f4). Les tracés des illustrations et des icônes du fichier src/App.tsx sont intégrés sous forme de ressources vectorielles Android. Police Tajawal Bold embarquée, licence dans app/src/main/assets/Tajawal-OFL.txt. Aucun chargement de police en ligne.

Le champ démarre vide. Toucher le champ ouvre le clavier système. Le bouton clavier ouvre le pavé arabe à cinq colonnes avec deux emplacements de suggestions. Un appui sur la gomme efface la sélection ou le caractère précédent. Un appui long efface le texte et ارجع permet de le retrouver. La même commande principale lance puis arrête la parole. Les trois réponses directes sont immédiates. En mode simplifié, quatre phrases essentielles restent disponibles en plus des favoris.

Les six premiers indices de catégories sont conservés. المرض est ajouté en dernier. Les formulations personnelles au féminin sont proposées par défaut. Le vocabulaire reste à valider avec la personne utilisatrice. Le rapport AUDIT.md porte sur la version 0.3 et reste une référence pour la recette sur téléphone.
