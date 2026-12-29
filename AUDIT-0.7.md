# SAWTI 0.7 · Audit du pilote Android

**Avis** — essai accompagné sur téléphone. Conserver un autre moyen de communiquer, en particulier pour les demandes d’aide. Le bouton عاونّي ne prévient personne à distance.

## Constats sur la 0.6 et corrections vérifiées

| Priorité | Constat | Résultat et limites |
|---|---|---|
| Critique | Le moteur arabe peut être absent ou déformer la derja. | Douze extraits féminins fictifs embarqués dans l’APK, activables séparément après lecture complète. Les autres messages utilisent le moteur disponible ou restent affichés. Accent de Monastir à valider, notamment بدّللي قعدتي. |
| Haute | Un fichier lié pouvait disparaître après déplacement. | Copie privée pour les nouveaux imports. Test de réouverture, partage entre deux phrases et suppression au dernier retrait. Les anciens liens restent à réimporter si nécessaire. |
| Haute | La lecture immédiate compliquait la préparation silencieuse. | Appui long silencieux sur une phrase, appui simple pour parler. À vérifier avec la durée d’appui naturelle de l’utilisatrice. |
| Haute | La recherche manquait certaines graphies et omissions. | Catalogue passé de 72 à 120 phrases. Sur les dix entrées fixes de DerjaTest, sans favoris ni apprentissage, la cible figure parmi les quatre suggestions pour 5/10 en 0.6 et 10/10 en 0.7. Le vocabulaire et le classement ont changé ensemble. Petit jeu utilisé pour le développement, aucune estimation de performance en usage libre. |
| Haute | Les habitudes ne modifiaient pas le classement. | Compteurs facultatifs sur les choix du catalogue uniquement. Leur suppression à la désactivation est testée. Ce classement local ne comprend pas le contexte médical. |

## Contrôles réalisés

- Compilation pilote, 48 tests JVM et Robolectric réussis avec pack, aucun ignoré. Tests autonomes WordsTest et LibraryTest réussis. Android Lint indique zéro erreur et deux avertissements concernant la version du plugin Android et un texte à externaliser.
- APK signé v2 avec le même certificat de test que la 0.6. Android 8 minimum. Seule permission demandée par le manifeste, RECORD_AUDIO pour le balayage sonore. Clavier et synthèse système ont leurs propres réglages.
- Sur Linux, conversion d’un Opus fictif en 8 secondes mono 24 kHz et export ZIP de 12 paires texte et audio identiques octet par octet au contenu du pack fourni. Lecture du pack vérifiée dans les tests Android. Résolution simulée des dépendances Python 3.12 pour macOS arm64. Aucune génération MLX sur Mac ni évaluation de ressemblance réalisée.
- Aucune donnée vocale familiale utilisée. Le pack fictif est fourni séparément du dépôt public. Un ZIP vocal personnel contient des données lisibles. Conserver les originaux hors du téléphone car la désinstallation peut effacer les copies.

## Recette bloquante avant usage autonome

1. Mettre à jour la 0.6 sans désinstallation. Contrôler favoris, phrases personnelles et anciens liens. En cas de refus de signature, interrompre la mise à jour.
2. Sur le Galaxy S24, régler le volume multimédia, déconnecter le Bluetooth et passer en mode avion. Faire écouter les extraits à une personne de Monastir sans lui montrer le texte. Écarter toute phrase mal comprise. Vérifier séparément إي, لا et عاونّي بالله.
3. Redémarrer, vérifier une phrase validée, une saisie libre et une phrase sans enregistrement. Vérifier arrêt, répétition, deux appuis rapprochés et retour après interruption. Confirmer que le son sort bien du haut-parleur.
4. Avec son accord, observer une courte séance tenue à une main. Vérifier lisibilité, fatigue et erreurs de sélection. Essayer des formulations spontanées dont des négations. Ne rien conserver de personnel pour ces mesures.
5. Tester le balayage sonore séparément avec silence, télévision et voix des proches. En cas de faux déclenchement, conserver le tactile. Le signal de secours peut rester inaudible.

Avant publication, valider sur appareils réels, préparer une clé de diffusion, revoir le SDK cible et organiser la sauvegarde et la restauration des données. Le suivi du regard reste à développer.
