#!/bin/bash
# Build Picchat inside the official reproducible-builds Docker image,
# then upload the unsigned APK to a GitHub Release.
set -euo pipefail
cd /workspaces/Picchat

echo "=== [1/4] Construction de l'image Docker (JDK 21 + SDK + NDK) ==="
docker build -t picchat-build reproducible-builds/

echo "=== [2/4] Compilation de Picchat (assembleWebsiteProdRelease) ==="
mkdir -p out
docker run --rm \
  --user "$(id -u):$(id -g)" \
  -v "$PWD:/project" -w /project \
  -v "$PWD/.github/scripts:/scripts:ro" \
  -v "$PWD/out:/out" \
  -e BUILD_KIND=release -e TYPE=website -e INDEX=0 -e OUT=/out \
  picchat-build /scripts/build.sh

echo "=== [3/4] Contenu produit ==="
ls -la out/

APK=$(ls out/*.apk | head -1)
echo "APK: $APK"

echo "=== [4/4] Publication sur une GitHub Release ==="
TAG="picchat-v1.0-build$(date +%Y%m%d%H%M)"
BODY="APK Picchat (non signé) compilé automatiquement depuis main."
curl -s -X POST \
  -H "Authorization: Bearer ${GITHUB_TOKEN}" \
  -H "Accept: application/vnd.github+json" \
  "https://api.github.com/repos/voldigo-anos/Picchat/releases" \
  -d "{\"tag_name\":\"${TAG}\",\"target_commitish\":\"main\",\"name\":\"Picchat v1.0 — build automatique\",\"body\":\"${BODY}\",\"prerelease\":true}" > /tmp/release.json
UPLOAD_URL=$(python3 -c "import json;d=json.load(open('/tmp/release.json'));print(d.get('upload_url','').split('{')[0])" 2>/dev/null || true)
if [ -z "$UPLOAD_URL" ]; then
  echo "ERREUR création release:"; cat /tmp/release.json; exit 1
fi
curl -s -X POST \
  -H "Authorization: Bearer ${GITHUB_TOKEN}" \
  -H "Content-Type: application/vnd.android.package-archive" \
  --data-binary @"${APK}" \
  "${UPLOAD_URL}?name=Picchat-unsigned.apk" > /tmp/asset.json
echo "=== TERMINÉ ==="
python3 -c "import json;d=json.load(open('/tmp/asset.json'));print('Asset:', d.get('name'), d.get('size'), 'octets');print('URL:', d.get('browser_download_url'))"
