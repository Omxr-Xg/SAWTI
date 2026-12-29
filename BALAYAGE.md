# صوتي · Choisir une phrase par balayage

La version 0.6 ajoute une commande expérimentale par un son volontaire. Pour le premier essai, un proche peut tester seul, en mode avion, avec le volume multimédia audible et sans casque. Garder la méthode de communication habituelle disponible.

## D’abord sans micro

1. Toucher **تلقائي** en haut de l’accueil. La grande carte défile toutes les deux secondes. **بعدها** indique le choix suivant.
2. Toucher la carte quand elle affiche le choix voulu. Une catégorie ou les favoris ouvrent une liste. Une phrase est lue immédiatement. La dernière carte de chaque liste ramène aux catégories.
3. Le curseur règle l’intervalle de 1 à 5 secondes. Commencer à 3 ou 4 secondes si le défilement semble trop rapide. **وقفة** suspend le balayage et coupe le micro. **كمّل** reprend sans micro. **وقّف الصوت** interrompt la lecture. **ارجع** revient à l’accueil.
4. Les trois réponses directes restent accessibles au toucher. Le bouton d’aide ne contacte personne. La synthèse nécessite une voix arabe hors ligne ou un enregistrement associé.

## Essai sonore accompagné

1. Choisir une pièce calme et garder le téléphone à la distance habituelle. Toucher **فعّل الميكرو**, puis **ابدأ** et accorder la permission si souhaité. En cas de refus, utiliser **كمّل** pour revenir au balayage tactile.
2. Garder le silence pendant les deux premières secondes. Au message **توّا اعمل صوت مريح مرّة وحدة**, faire une seule voyelle confortable, par exemple « éé » ou « euh ». Il est inutile de forcer. Si la calibration échoue, rester en tactile ou réessayer plus tard.
3. Attendre la reprise du défilement. Refaire le même son au milieu du passage de la carte souhaitée. Un son suffit pour une catégorie. Pour une phrase, la carte devient orange. Marquer une pause silencieuse d’environ une seconde puis refaire le son dans les cinq secondes pour confirmer. En cas d’erreur, rester silencieux et la carte sera ignorée.
4. L’option **نأكّد بصوت ثاني قبل الكلام** active cette double validation. Elle est cochée à la première utilisation. La décocher permet de prononcer une phrase dès le premier signal sonore détecté. Laisser la confirmation active tant que le comportement n’a pas été vérifié.
5. **سكّر الميكرو** désactive le micro. Une sortie, une pause ou le passage en arrière-plan arrêtent l’écoute. La reprise nécessite une nouvelle activation. Une rotation peut ramener à l’accueil. Le réglage de vitesse et la préférence de confirmation restent mémorisés.

## Limites et recette sur appareil

Le détecteur utilise le niveau et la périodicité du signal sur des fenêtres de 20 ms. Il recherche huit fenêtres compatibles consécutives, puis exige une phase de repos et du silence. Le signal est ignoré pendant la lecture et brièvement après. L’application ne sauvegarde aucun son du micro et n’envoie rien sur le réseau. La calibration est temporaire.

Le système ne distingue ni les mots ni les personnes. Une autre voix, la télévision ou un son régulier peuvent déclencher une sélection. Le bruit continu peut suspendre le défilement. Les tests synthétiques ne prédisent pas la réussite sur un Galaxy S24.

Sur plusieurs séances courtes, relever la détection de 20 signaux volontaires et les sélections involontaires sur 20 bruits ordinaires. Objectif du cahier des charges de 18 détections ou plus et au plus une fausse activation. Compter aussi les erreurs de carte et toute phrase prononcée sans intention. Arrêter en cas de fatigue ou d’inconfort. En cas de lecture involontaire, couper le micro et conserver le tactile.

| Date | Distance et environnement | Intervalle | Détections / essais | Fausses activations / bruits | Erreurs de carte et confort |
|---|---|---|---|---|---|
| | | | | | |
