<p align="center"><img src="docs/logo.svg" alt="صوتي" width="104" height="104"></p>

# صوتي · SAWTI

### لكل إنسان الحقّ في أن يُسمَع

*Chaque personne a le droit d'être entendue.*

SAWTI est une application gratuite et solidaire qui permet aux personnes ayant des difficultés à parler de retrouver une voix, dans leur langue et leur dialecte.

Née de l'histoire d'un fils qui voulait aider sa mère atteinte de SLA, SAWTI a pour ambition de permettre à chacun de continuer à communiquer avec ses proches, quelles que soient ses ressources.

**Gratuit. Sans publicité. Sans abonnement. Accessible hors ligne.**

*Créé pour ma mère. Partagé avec le monde.*

---

<div dir="rtl">

**صوتي تطبيق أندرويد يعاون اللّي يصعب عليهم الكلام باش يعبّروا بالتونسي.** إضغط على جملة باش تسمعها في الحين، ولا اكتب اللّي تحبّ تقولُه. تنجّم تكبّر الخطّ والأزرار وتجرّب صوتك من تسجيل عندك.

[حمّل النسخة التجريبيّة للأندرويد](https://github.com/Omxr-Xg/SAWTI/raw/refs/heads/main/distribution/SAWTI-1.0.0-rc1.apk)

من ⚙ الإعدادات، اختار **تسهيل الاستعمال** باش تبدّل شكل الصفحة، ولا **التدريب** باش تزيد صوت. اختار تسجيل واضح، اكتب نفس الكلام، اسمع التجربة وبعد قرّر إذا تحبّ تستعمل الصوت. التوليد ينجم يغلط في النطق.

من **تسهيل الاستعمال**، إختار **اقتراحات حسب عاداتي** كان تحبّ التطبيق يتعلّم شنوة تقول عادة في كلّ وقت من النهار وشنوة تقول بعد جملة معيّنة. تنجّم توقّفها وتمسح العدّادات وقت ما تحبّ. في **ركن العايلة** تنجّموا تحضّروا جمل مع بعضكم وتحطّوها في المفضّلة.

</div>

[**Télécharger SAWTI 1.0 RC1 pour Android**](https://github.com/Omxr-Xg/SAWTI/raw/refs/heads/main/distribution/SAWTI-1.0.0-rc1.apk) · [Empreintes SHA-256](distribution/SHA256SUMS) · [Licence du code](LICENSE)

## Prise en main

1. Sur un téléphone **Android 8 ou plus récent, ARM64**, télécharger et ouvrir l’APK pilote. Si Android le demande, autoriser temporairement l’installation depuis le navigateur.
2. Toucher une phrase pour l’entendre. Les 120 phrases du catalogue et trois réponses rapides fonctionnent hors ligne, sans compte.
3. En mode complet, ouvrir **صوت أمّي · تسجيلات أصليّة** pour écouter six expressions enregistrées avec la voix originale.
4. Pour un message inédit, écrire le texte puis appuyer sur la commande de parole. Vérifier la voix sélectionnée avant de s’en servir au quotidien.

## Nouveautés de la version candidate 1.0

- **⚙ → تسهيل الاستعمال** permet de grossir le texte, agrandir les touches de phrases, renforcer les contours et simplifier l’accueil. Enregistrer avec **سجّل التغييرات**.
- **⚙ → التدريب** permet de [créer plusieurs profils vocaux sur le téléphone](VOIX-ANDROID.md), de passer de l’un à l’autre et de les supprimer. Chaque profil utilise un extrait de 1 à 8 secondes et sa transcription. Il guide le moteur sans réentraîner ses paramètres.

Cette version pilote utilise une signature de test. La [validation sur appareil physique](docs/RECETTE.md) et la signature de production restent nécessaires.

## Réduire la saisie

Écrire le début de plusieurs mots suffit pour retrouver une phrase du catalogue, par exemple **نح نش ما** pour **نحب نشرب شوية ماء**. Les résultats se lisent en entier avant la sélection. Un appui court les prononce. Un appui long place la phrase dans le champ en silence.

### Suggestions selon les habitudes

Dans **⚙ → تسهيل الاستعمال → اقتراحات حسب عاداتي**, choisir **فعّل**. Cette option est désactivée à l’installation. Sur l’accueil complet, **يمكن تحبّ تقول** affiche jusqu’à deux propositions. Les raccourcis existants restent en place.

SAWTI compte les sélections explicites des phrases du catalogue et des phrases personnelles enregistrées. Le classement combine quatre plages horaires locales (5 h, 12 h, 17 h et 22 h marquent les changements) et les suites de deux phrases sélectionnées à moins de cinq minutes d’intervalle. Une suite observée au moins deux fois passe avant une habitude horaire observée au moins deux fois. Par exemple, après plusieurs demandes de café suivies de « زيدني سكّر بالله », la seconde phrase peut être proposée dès le choix de la première, si elle figure dans la bibliothèque personnelle.

Le téléphone conserve des compteurs associés aux phrases, potentiellement sensibles. Il ne conserve aucun journal daté pour cette fonctionnalité. Les brouillons, le microphone et la localisation ne servent pas à ces prédictions. **وقّف وامسح** désactive la fonction et efface ses compteurs. Le classement par fréquence du catalogue dans le menu des voix reste indépendant.

### Préparer des phrases avec un proche

Sur le même téléphone, ouvrir **⚙ → تسهيل الاستعمال → ركن العايلة → زيد جمل**. Écrire une phrase par ligne, jusqu’à 30 par lot, choisir le thème et éventuellement les favoris. Relire ensemble avant de confirmer. Les doublons sont ignorés. Toucher une phrase personnelle dans cet espace permet de la modifier, la déplacer ou la supprimer. Changer le texte détache l’ancien audio et efface les habitudes associées. Cet espace ne donne aucun accès à distance.

## Quelle voix entend-on ?

| Contenu | Lecture |
| --- | --- |
| Enregistrement personnel associé sur le téléphone | Prioritaire pour la phrase correspondante |
| 123 phrases et réponses intégrées | Synthèse préparée à l’avance, disponible hors ligne |
| Six expressions originales | Extraits audio intégrés, sans génération |
| Texte libre | Voix Android, [synthèse locale expérimentale](VOIX-ANDROID.md) ou [liaison facultative avec un Mac](tools/voice/LIVE.md) |

Le moteur local bêta nécessite un téléchargement initial de 701 Mo. Il peut être lent, modifier des mots ou perdre l’accent tunisien. La ressemblance avec la voix originale varie. Les derniers segments générés restent temporairement en mémoire pour accélérer la répétition.

**Avant un usage quotidien**, vérifier les négations, les demandes de soins et les réponses rapides avec la personne concernée. Lors de l’export, 119 des 123 phrases synthétiques restaient à confirmer à l’écoute. Prévoir un moyen indépendant d’appeler à l’aide en cas d’urgence.

## Accessibilité et confidentialité

Le mode simplifié donne accès aux phrases essentielles et aux favoris. Le [balayage automatique bêta](BALAYAGE.md) propose une sélection sonore facultative qui utilise le microphone.

Les six expressions originales sont accessibles à toute personne qui télécharge l’APK ou le dépôt. Les conversations sources complètes restent privées. En mode Mac, le texte à prononcer est transmis au Mac associé. Pour contribuer, éviter de joindre des conversations, clés ou informations médicales aux tickets et aux demandes de fusion.

## Projet

- [Application Android native](app/) et [tests](app/src/test/)
- [Maquette Figma Make](prototype/) issue de la branche sigma
- [Outils vocaux](tools/voice/) et [outils mobiles](tools/mobile/)
- [Versions pilotes](distribution/)

## Licence

Le code original de SAWTI est sous [licence MIT](LICENSE). Les enregistrements, les droits sur la voix et les composants tiers ont des conditions distinctes. Le moteur OmniVoice est réservé aux usages non commerciaux sous CC BY-NC 4.0. Voir les [conditions par composant](LICENCES.md).

## Essai en mode avion

1. Activer le clavier arabe et installer une voix arabe hors ligne dans les paramètres de synthèse vocale du téléphone. Le moteur et le clavier sont des applications distinctes. Vérifier leurs réglages de confidentialité.
2. Choisir une des sept catégories puis une phrase. Un appui sur une phrase, un favori ou une suggestion déclenche immédiatement sa lecture. Toucher وقّف pour interrompre ou احكي pour répéter ou lire une saisie libre. La navigation et la frappe restent silencieuses. Les 120 formulations restent à valider avec les utilisateurs.
3. Taper نحب pour voir jusqu’à quatre propositions locales. Toucher ☆ pour mémoriser une phrase sur le téléphone et ★ pour la retirer. Vérifier après redémarrage.
4. Essayer تبسيط pour réduire le nombre de choix puis الكلّ pour revenir. Les boutons إي, لا et عاونّي lancent directement la lecture. ارجع restaure le brouillon après une réponse rapide. L’aide ne contacte personne. Garder un moyen de communication de secours.
5. Dans الأصوات والاقتراحات, ouvrir صوت أمّي · مراجعة التسجيلات. Le cercle indique un extrait à vérifier. L’écouter, confirmer avec صحيح ou désactiver avec عطّل التسجيل. Une croix indique une piste désactivée. Les choix sont conservés sur ce téléphone.
6. Le même menu permet d’importer un pack ZIP ou un fichier local pour la phrase écrite. Les nouveaux enregistrements validés sont copiés dans le stockage privé. Le retrait du dernier lien supprime cette copie. Les anciens liens dépendent toujours du fichier d’origine. Conserver les originaux en lieu sûr.

Sans enregistrement associé ni voix locale compatible, les phrases restent lisibles. Pour عاونّي بالله, un signal sonore local est tenté en dernier recours. Le volume multimédia, le Bluetooth et les réglages du téléphone influent sur son audibilité. Une voix arabe générique peut mal prononcer le tunisien. La synthèse personnalisée est expérimentale sur [Mac](tools/voice/LIVE.md). Le suivi du regard reste à développer.

## Développement

Java et vues Android natives. Ouvrir le projet avec Android Studio, SDK 34 et JDK 17. Depuis la racine, avec ANDROID_HOME configuré, lancer

    ./gradlew clean assemblePilot testPilotUnitTest lintPilot

Le wrapper télécharge Gradle 8.9 et vérifie son empreinte. Les premiers tests téléchargent aussi les dépendances Robolectric. L’APK pilote est produit dans app/build/outputs/apk/pilot. Sa signature utilise la clé de test locale. Une compilation faite sur une autre machine utilisera généralement une autre clé et ne pourra pas remplacer cette installation. Ne pas désinstaller une version contenant des données à conserver.

L’[audit 0.7](AUDIT-0.7.md) est historique. La version 0.9 introduit la permission réseau pour la synthèse facultative.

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
