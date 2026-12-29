# SAWTI · Audit de la 0.2 et vérification de la 0.3 pilote

**Décision — essai accompagné uniquement.** La communication tactile peut être essayée en gardant le support papier habituel. La disponibilité de la parole hors connexion, l’intelligibilité du tunisien et le confort moteur doivent être vérifiés sur le téléphone. Le bouton d’aide attire l’attention sur place. Il ne passe aucun appel.

## Périmètre et méthode

Revue du code de la branche backend-local, commit a9d2de39, puis comparaison avec la 0.3. Les essais utilisent des textes fictifs. Aucun vocal personnel, enregistrement de caméra ou de micro. Aucun essai avec un utilisateur, un moteur vocal Samsung ou un téléphone physique. Il s’agit d’un audit interne de fonctionnement, d’ergonomie et de fiabilité.

Quatre scénarios Robolectric sur le code applicatif 0.2, avec configuration de test ajoutée, ont donné deux échecs et deux succès. Environnement simulé Android 14, langue système française, écran logique 360 × 780 dp. Les deux succès concernent le sens RTL avec sélection d’une suggestion et la réouverture des préférences.

| Priorité et constat | Correction 0.3 | Preuve et limite |
|---|---|---|
| Haute · écrire نحب نحكي, répondre إي puis لا, recréer l’écran et revenir laissait لا affiché | Restauration du brouillon précédent avec espaces, du curseur actif et de la page. Retour peut aussi annuler un effacement. | Échec reproduit en 0.2, test réussi en 0.3. Une seule annulation, sans historique persistant. |
| Haute · audio lié absent ou illisible, aucune deuxième tentative en 0.2 | Essai de la synthèse locale, puis signal uniquement pour la phrase d’aide. Délai de démarrage de 3 s par tentative audio ou synthèse. | Transitions testées en Java. Aucun niveau sonore ni délai réel garanti. Deux attentes successives peuvent prendre environ 6 s. |
| Haute · un retour tardif du lecteur pouvait interrompre la phrase suivante | Chaque tentative possède un identifiant. Arrêt sur remplacement, modification du texte ou sortie de l’écran. | Tests d’annulation et d’erreur tardive. Vérifier les interruptions en écoute réelle. |
| Haute · volume multimédia coupé sans alerte | L’écran conserve le texte et indique que le son est coupé. Aucune hausse automatique du volume. | Test Android simulé à volume zéro. Un casque connecté peut détourner le son même à volume positif. |
| Haute · résultat de sélection audio incomplet ou liaison involontaire | Annulation nettoyée, résultat vide rejeté, confirmation avant association. | Trois tests de sélection. Le contenu parlé du fichier reste à contrôler à l’oreille. |
| Moyenne · la catégorie 3 revenait à l’accueil après recréation | Restauration de la catégorie et de la position de défilement. | Régression de catégorie reproduite puis corrigée. Position exacte à contrôler sur téléphone. |
| Moyenne · une petite fenêtre pouvait réduire la liste à zéro | Zone de composition et liste défilent ensemble. Les réponses rapides restent en haut. | Mesure simulée à 360 × 280 dp. Les grandes polices et le clavier Samsung restent à tester. |
| Moyenne · normalisation répétée à chaque frappe | Index local en mémoire, invalidé après modification. Déduplication des variantes graphiques. | Recherche sans correspondance sur 1 000 favoris fictifs, 10 échauffements puis 100 essais JVM. Médiane indicative de 14,36 à 0,081 ms. Hors construction initiale et dessin des boutons. |

## Écarts au cahier des charges

- **F01, F02, F04** · sélection tactile et confirmation par احكي. Les raccourcis oui, non et aide sont immédiats. Les phrases personnelles sont modifiables. Les 54 phrases fournies restent fixes. Pas encore de profil aidant distinct.
- **F03, F07** · partiels. Aucun des 54 fichiers vocaux validés n’est fourni. Sans voix arabe installée et sans enregistrement personnel, l’application affiche le texte. Le signal de secours ne remplace pas une phrase audible.
- **F05, F06** · détection sonore et balayage automatique absents. Le MVP défini dans le cahier des charges reste incomplet.
- **F08 à F13** · suggestions déterministes locales et saisie libre disponibles. Ni clonage vocal, ni suivi du regard, ni génération conversationnelle, ni import/export de bibliothèque. Le dernier brouillon peut survivre à une recréation d’écran par Android. Fermer définitivement l’application peut le perdre.
- **Données** · les favoris, les textes personnels et les URI sont conservés dans les préférences privées Android. Les fichiers originaux restent sous le contrôle du fournisseur de documents. Supprimer un lien ne supprime pas la source. Les exclusions de sauvegarde et transfert ne protègent pas les copies externes. Le clavier et la synthèse système ont leurs propres réglages. Aucune mesure des flux de ces services n’a été faite.

## Recette proposée sur Galaxy S24

Faire les contrôles techniques avec un proche avant de solliciter la personne utilisatrice. Prévoir un moyen papier. Arrêter la séance à sa demande ou dès les premiers signes de fatigue.

1. Si la 0.2 est installée, vérifier un favori, une phrase personnelle et un lien audio. Installer la 0.3 par-dessus, sans désinstallation. Comparer après redémarrage. En cas de refus de signature, conserver l’installation existante.
2. En mode avion, Bluetooth coupé, vérifier le volume multimédia. Essayer Oui, Non et Aide puis une phrase par catégorie. Pour valider T01, tester ensuite 50 phrases essentielles avec leurs sons. Compter les échecs et chronométrer le départ audio, objectif T05 inférieur à 1 s pour les sons préchargés.
3. Utiliser un fichier de test jetable. Annuler son choix, confirmer ensuite le bon fichier, le rendre indisponible et vérifier la lecture de secours. Essayer aussi volume zéro, interruption pendant le chargement et changement rapide de phrase. Refuser la version si une phrase obsolète est prononcée.
4. Ouvrir le clavier arabe, agrandir le texte, pivoter, effacer puis revenir. Vérifier les boutons avec TalkBack. Répartir les essais tactiles sur des séances courtes. Objectif T02 de 19 sélections correctes sur 20. Noter séparément la fatigue et les gestes inutiles.
5. Consigner version, modèle, moteur vocal, mode réseau, résultat et temps mesuré sans inclure les messages privés. Les tests T03 et T04 sont différés jusqu’à la disponibilité des commandes sonores et oculaires.

## Contrôles de livraison

Compilation Gradle 8.9, JDK 17, SDK 34 avec la variante pilot. Le wrapper Gradle fourni correspond à l’empreinte publiée pour la version 8.9. Les commandes de reproduction figurent dans le README.

- 17 tests JUnit réussis, aucun ignoré. Dix utilisent Robolectric, trois vérifient les transitions audio et quatre couvrent le lexique, les préférences simulées et l’index.
- Android Lint pilot termine avec zéro erreur. Un avertissement indique que le plugin Android Gradle 8.7.3 pourrait être mis à jour. La montée de version majeure reste à tester séparément.
- Le paquet tn.sawti porte le code 3. Signature APK vérifiée avec apksigner, certificat de test identique à la 0.2 et alignement vérifié. La variante pilote désactive le débogage et ne demande aucune permission. Prévoir une clé de production durable et une migration des données avant diffusion publique.
- Les rapports XML JUnit et le relevé des vérifications du paquet sont joints séparément. Les tests ne certifient ni l’audibilité ni la qualité du dialecte.
