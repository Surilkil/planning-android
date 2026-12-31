# Planning équipe : application Android

Cette page permet d'installer l'application Android du **Planning équipe** sur un téléphone ou une tablette Android.

L'application affiche le planning en ligne (https://planningleger.web.app) : vos données restent sur le serveur, pas sur le téléphone.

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

## Mettre à jour

Téléchargez la nouvelle version de la même façon et installez-la par-dessus l'ancienne : il n'y a rien à désinstaller. Le contenu du planning se met à jour tout seul ; une nouvelle version de l'application n'est nécessaire qu'occasionnellement.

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
| Type | Application web installable (Trusted Web Activity) |

Pour toute question, contactez votre responsable de site.
