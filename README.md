# صوتي · SAWTI 0.2

Prototype de communication en tunisien écrit en caractères arabes. Android 8 ou plus récent. Aucun compte, aucune permission réseau, caméra ou micro demandée par l’application.

## Essai en mode avion

1. Activer le clavier arabe et installer une voix arabe hors ligne dans les paramètres de synthèse vocale du téléphone. Le moteur et le clavier sont des applications distinctes. Vérifier leurs réglages de confidentialité.
2. Choisir une des six catégories puis une phrase. Vérifier le texte et toucher احكي pour parler ou وقّف pour arrêter. Les 54 formulations restent à valider avec les utilisateurs.
3. Taper نحب pour voir jusqu’à quatre propositions locales. Toucher ☆ pour mémoriser une phrase sur le téléphone et ★ pour la retirer. Vérifier après redémarrage.
4. Essayer تبسيط pour réduire le nombre de choix puis الكلّ pour revenir. Les boutons إي, لا et عاونّي lancent directement la lecture. رجوع restaure le brouillon après une réponse rapide. L’aide ne contacte personne. Garder un moyen de communication de secours.
5. Pour une prononciation précise, sélectionner une phrase, descendre en bas de l’accueil complet et toucher تسجيل للجملة المكتوبة. Choisir un fichier local autorisé contenant exactement la phrase. Vérifier à l’écoute. Le lien dépend du texte exact et du fichier d’origine. La deuxième option retire le lien sans supprimer le fichier. Ne jamais publier de données personnelles.

Sans enregistrement associé ni voix locale compatible, seul le texte est disponible. Une voix arabe générique peut mal prononcer le tunisien. Aucun clonage vocal, balayage sonore ou suivi du regard dans cette version.

## Développement

Java et vues Android natives. Ouvrir le projet dans Android Studio avec SDK 34, JDK 17 et Gradle 8.9 installé localement. Lancer gradle :app:assembleDebug. Aucun wrapper inclus.

Tests du lexique depuis la racine avec un JDK moderne

    javac -encoding UTF-8 -d build/test app/src/main/java/tn/sawti/Words.java app/src/main/java/tn/sawti/Library.java tests/*.java
    java -ea -cp build/test tn.sawti.WordsTest
    java -ea -cp build/test tn.sawti.LibraryTest

Avant diffusion, tester notamment la taille du texte, le clavier ouvert, les erreurs audio et les appuis accidentels sur appareil réel. Utiliser une clé de production distincte.

## Bibliothèque locale 0.2

En mode complet, saisir le texte puis toucher جُملي en bas de l’accueil (صوتي) et choisir un sujet. Pour modifier, déplacer ou supprimer une phrase personnelle, la sélectionner et rouvrir جُملي. Les phrases fournies sont fixes. Un changement de texte conserve le favori et détache le son. Un changement de sujet seul conserve le son.

Library gère les suggestions et les modifications. AndroidStore conserve les clés SharedPreferences de la 0.1 et ajoute custom: suivi du texte pour les phrases personnelles. Les brouillons ne sont pas ajoutés au lexique sans action explicite. Aucun historique d’utilisation. La suppression du dernier lien vers un son libère le droit de lecture persistant sans effacer le fichier original.

Les tests JVM simulent le stockage. Sur Android, vérifier la mise à jour depuis 0.1, la persistance après fermeture et la révocation des droits avec deux phrases partageant un fichier.
