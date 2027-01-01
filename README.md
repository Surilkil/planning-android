# Planning équipe : application Android

Cette page permet d'installer l'application Android du **Planning équipe** sur un téléphone ou une tablette Android.

L'application affiche le planning en ligne (https://planningleger.web.app) : vos données restent sur le serveur, pas sur le téléphone. Elle propose aussi un **widget « Ma semaine »** pour l'écran d'accueil.

Cette application demande Android 10 ou plus récent.

## Télécharger

**[⬇️ Télécharger la dernière version (Planning.apk)](https://github.com/Surilkil/planning-android/releases/latest/download/Planning.apk)**

Toutes les versions et leurs notes : [page des versions](https://github.com/Surilkil/planning-android/releases).

## Installer (Android)

1. Touchez le lien de téléchargement ci-dessus depuis votre téléphone. Le fichier `Planning.apk` se télécharge.
2. Ouvrez le fichier téléchargé (notification de téléchargement, ou application « Fichiers » puis « Téléchargements »).
3. Si Android indique que l'installation est bloquée : touchez « Paramètres » puis activez « Autoriser depuis cette source » pour l'application que vous utilisez (navigateur ou Fichiers). Chemin habituel : Paramètres > Applications > Accès spécial > Installer des applications inconnues.
4. Revenez en arrière et touchez « Installer ». Si Google Play Protect affiche un avertissement parce que l'application ne vient pas du Play Store, touchez « Plus de détails » puis « Installer quand même ».
5. Ouvrez « Planning » et connectez-vous.
6. Une fois l'installation terminée, vous pouvez retirer l'autorisation donnée à l'étape 3.

### Première connexion

- Touchez « Créer mon compte » avec **l'adresse e-mail que votre responsable a saisie pour vous**, puis choisissez un mot de passe (6 caractères minimum).
- Un e-mail de validation vous est envoyé : ouvrez le lien qu'il contient (regardez aussi les courriers indésirables).
- Revenez dans l'application : votre planning s'affiche.

## Ajouter le widget « Ma semaine »

1. Restez appuyé sur un espace vide de l'écran d'accueil, puis touchez « Widgets ».
2. Cherchez « Planning » et déposez « Ma semaine » sur l'écran. Étirez-le en largeur pour qu'il occupe toute la ligne.
3. Ouvrez l'application une fois : le widget affiche alors votre semaine.

Le widget tient sur une seule ligne : un bandeau « Planning : semaine du … au … » surmonte sept blocs, du lundi au dimanche. Les journées travaillées sont en couleur plus soutenue, avec le type de journée en bas du bloc (Présent, Courte, Longue) ; les autres jours (congés, repos, jour férié…) gardent leur couleur pâle. Le jour d'aujourd'hui est entouré, et ☎ signale une astreinte. Un appui sur le widget ouvre l'application.

Le widget se met à jour à chaque ouverture de l'application. Si vous n'avez pas ouvert l'application de la semaine, il vous invite à le faire.

## Ajouter mon planning à l'agenda du téléphone

Sous le planning, touchez le bandeau « Ajouter mon planning à mon calendrier », puis confirmez. Autorisez l'accès au calendrier la première fois. Vos journées travaillées, congés et astreintes de la semaine affichée sont ajoutés dans un calendrier « Planning » de votre agenda. Relancer l'ajout remplace les événements de cette semaine au lieu de les dupliquer.

Les couleurs des événements (Présent, Journée courte, Journée longue, Congés et absences, Astreinte) se choisissent dans Réglages › Mon compte › Couleurs dans le calendrier.

## Mode nuit

Dans Réglages › Mon compte › Apparence, choisissez « Automatique » (suit le téléphone), « Clair » ou « Nuit ».

## Mettre à jour

**Passage à la version 1.3.0 :** l'application change d'identifiant (exigence de l'enregistrement Google) et s'installe donc à côté de l'ancienne. Téléchargez-la, ouvrez-la, reconnectez-vous et ajoutez de nouveau le widget, puis désinstallez l'ancienne application « Planning ». Vos données sont en ligne : rien n'est perdu.

L'application vous prévient elle-même quand une nouvelle version est publiée, par une fenêtre à l'ouverture et par une notification (autorisez les notifications la première fois). Vous pouvez aussi lancer la recherche à la main dans Réglages › Mon compte › Application Android › « Rechercher une mise à jour ». Touchez « Télécharger », puis ouvrez le fichier téléchargé et touchez « Installer ». Vous pouvez aussi télécharger la dernière version avec le lien ci-dessus. Il n'y a rien à désinstaller : vos réglages et votre connexion sont conservés.

## iPhone et iPad

Il n'existe pas d'APK pour iPhone ou iPad. Ouvrez https://planningleger.web.app dans Safari, touchez « Partager » puis « Sur l'écran d'accueil ».

## Vérifier le fichier (facultatif)

Chaque version publie son empreinte SHA-256 dans ses notes. Pour la comparer avec celle de votre fichier :

- Windows (PowerShell) : `Get-FileHash .\Planning.apk -Algorithm SHA256`
- Linux : `sha256sum Planning.apk`

## Problèmes fréquents

| Situation | Que faire |
|---|---|
| « Installation bloquée » | Étape 3 : autoriser l'installation depuis la source utilisée. |
| « Application non installée » | Désinstallez l'ancienne version de « Planning » puis réinstallez. Vos données sont en ligne, pas sur le téléphone. |
| Avertissement Play Protect | Étape 4 : « Plus de détails » puis « Installer quand même ». |
| Page vide ou erreur à l'ouverture | Vérifiez la connexion Internet : l'application en a besoin. |
| Impossible de se connecter | Utilisez « Mot de passe oublié », ou demandez à votre responsable de vérifier votre adresse e-mail. |

## Informations techniques

| | |
|---|---|
| Identifiant de l'application | `app.web.planningleger.twa` |
| Site | https://planningleger.web.app |
| Type | Application Android qui affiche le site, avec widget et export de fichiers |

Pour toute question, contactez votre responsable de site.
