# Publier une nouvelle version de l'APK (administrateur)

L'APK est construit et publié automatiquement par GitHub : il suffit de créer une « étiquette » de version. Le code de l'application est dans le dossier `android/`.

## Une seule fois : ajouter les 4 secrets de signature

L'application doit être signée avec la même clé que l'APK 1.0.0, sinon Android refuse la mise à jour par-dessus l'ancienne version.

1. Sur https://github.com/Surilkil/planning-android, ouvrez « Settings », puis « Secrets and variables », puis « Actions ».
2. Cliquez « New repository secret » et créez ces 4 secrets :
   - `ANDROID_KEYSTORE_BASE64` : le fichier de clé (`signing.keystore`) encodé en texte. Dans PowerShell : `[Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\chemin\signing.keystore")) | Set-Clipboard`, puis collez.
   - `ANDROID_KEYSTORE_PASSWORD` : mot de passe du fichier de clé.
   - `ANDROID_KEY_ALIAS` : alias de la clé.
   - `ANDROID_KEY_PASSWORD` : mot de passe de la clé.
3. Ces valeurs se trouvent dans `signing-key-info.txt`. Ne les déposez jamais dans le dépôt et ne les transmettez à personne.

## Publier une version

1. Ouvrez « Actions », puis « Construire et publier l'APK », puis « Run workflow ».
2. Tapez la version, par exemple `v1.1.0`, et lancez. (Un `git tag v1.1.0` poussé sur GitHub fait la même chose.)
3. Attendez environ 5 minutes. Le flux crée la Release, y joint `Planning.apk` et écrit son empreinte SHA-256 dans les notes.
4. Les téléphones équipés d'une version plus ancienne proposent la mise à jour à leur prochain lancement.

## Vérifier

- Ouvrez `https://github.com/Surilkil/planning-android/releases/latest/download/Planning.apk` : le téléchargement doit démarrer.
- Installez le fichier sur un téléphone, ouvrez l'application, puis ajoutez le widget « Ma semaine ».
