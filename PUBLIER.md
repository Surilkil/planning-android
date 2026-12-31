# Publier une nouvelle version de l'APK (administrateur)

L'APK n'est jamais déposé dans le dépôt : il est ajouté à une « Release », ce qui donne un lien de téléchargement stable.

## Avant de publier

- Le fichier doit s'appeler exactement `Planning.apk`, avec le même nom à chaque version. Sinon le lien « dernière version » ne fonctionne plus.
- Il doit être signé avec la même clé que les versions précédentes, sinon Android refuse la mise à jour par-dessus l'ancienne.
- Ne déposez jamais ici `signing.keystore`, `signing-key-info.txt` ni un fichier `.aab`.
- Calculez l'empreinte du fichier pour la mettre dans les notes : `Get-FileHash .\Planning.apk -Algorithm SHA256` (Windows PowerShell) ou `sha256sum Planning.apk` (Linux).

## Publier

1. Sur https://github.com/Surilkil/planning-android, ouvrez « Releases » puis « Create a new release » (ou « Draft a new release »).
2. « Choose a tag » : tapez la version, par exemple `v1.0.0`, puis « Create new tag ».
3. Titre : par exemple « Version 1.0.0 ».
4. Description : date, ce qui change, et l'empreinte SHA-256 du fichier.
5. Glissez `Planning.apk` dans la zone « Attach binaries by dropping them here ».
6. Cochez « Set as the latest release », puis « Publish release ».

## Vérifier

- Ouvrez `https://github.com/Surilkil/planning-android/releases/latest/download/Planning.apk` : le téléchargement doit démarrer.
- Installez le fichier sur un téléphone.
