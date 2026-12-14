#!/usr/bin/env bash
# Run only in a trusted, owner-controlled terminal. Do not commit the backup.
set -euo pipefail
umask 077
REPO=madmetaverse-netizen/Faravani
for cmd in gh keytool openssl base64; do command -v "$cmd" >/dev/null || { echo "Missing command: $cmd"; exit 1; }; done
gh auth status
existing="$(gh secret list --repo "$REPO")"
if grep -Eq '^FARAVANI_KEYSTORE_(B64|PASSWORD)[[:space:]]' <<< "$existing"; then
  echo "Signing secrets already exist. Refusing to overwrite an existing signing identity."
  exit 1
fi
BACKUP="$(mktemp -d "$HOME/faravani-signing-backup.XXXXXXXX")"
export KS_PASS="$(openssl rand -hex 32)"
printf '%s\n' "$KS_PASS" > "$BACKUP/password.txt"
keytool -genkeypair -keystore "$BACKUP/faravani.p12" -storetype PKCS12 -storepass:env KS_PASS -keypass:env KS_PASS -alias faravani -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=MADMAN, OU=Faravani'
echo "Private backup created at $BACKUP. Keep an encrypted offline copy before closing this environment."
base64 < "$BACKUP/faravani.p12" | tr -d '\n' | gh secret set FARAVANI_KEYSTORE_B64 --repo "$REPO"
printf '%s' "$KS_PASS" | gh secret set FARAVANI_KEYSTORE_PASSWORD --repo "$REPO"
unset KS_PASS
echo "Signing secrets configured. Run the signed build manually from GitHub Actions on release/v0.3."
