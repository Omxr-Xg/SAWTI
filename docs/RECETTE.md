# SAWTI 1.0 RC1 · Vérifications sur téléphone

Cette liste décrit les essais à réaliser avant de proposer l’application au public. Les tests automatisés ne valident ni l’intelligibilité ni la fidélité d’une voix.

| Essai | Résultat attendu |
| --- | --- |
| Mise à jour depuis 0.11 avec un favori personnel | Favori et enregistrement toujours disponibles. Conserver l’installation si Android refuse la signature. |
| Mode avion, démarrage à froid | Les phrases intégrées restent utilisables immédiatement. Vérifier les réponses « إي », « لا » et « عاونّي بالله » une par une. |
| Petit écran, grandes polices Android et TalkBack | Les libellés sont lisibles, les commandes restent atteignables et l’arrêt reste accessible. Tester aussi le mode simplifié. |
| Espace famille | Préparer deux expressions et un doublon. Annuler et vérifier que rien ne change. Confirmer ensuite et retrouver les deux nouvelles phrases en favoris. |
| Habitudes | Après activation, choisir deux fois le même enchaînement de phrases à moins de cinq minutes d’intervalle. Le premier choix doit ensuite suggérer le second sans le prononcer automatiquement. Désactiver et vérifier l’effacement. |
| Deux profils | Importer deux M4A avec consentement. Comparer la lecture des extraits et l’essai généré. Alterner les profils pour la même phrase inédite. Vérifier la suppression et le retour à la référence intégrée. |
| Interruption et incident | Reprendre un téléchargement interrompu. Tester un fichier silencieux, une fin de fichier trop proche, le passage en arrière-plan et l’arrêt pendant la génération. Vérifier qu’aucun son ne démarre ensuite de façon imprévue. |
| Qualité de parole | Faire écouter avec la personne concernée les demandes de soin, négations, noms et nombres. Désactiver les clips incorrects. Tester séparément les phrases nouvelles et le mélange de langues. |

Avant publication, prévoir une clé de production durable, un plan de migration depuis les pilotes signés avec la clé de test, une politique de confidentialité et une vérification des licences, des exigences Android et du canal de distribution retenu. La version candidate cible l’API 34 et ARM64. Vérifier les contraintes de niveau d’API et de pages mémoire de 16 Ko pour une publication Google Play.
