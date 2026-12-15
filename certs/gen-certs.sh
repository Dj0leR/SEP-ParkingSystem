#!/usr/bin/env bash
# Generiše lab CA i sertifikate. Pokretanje:  ./certs/gen-certs.sh
# Radi i sa macOS LibreSSL i sa OpenSSL 3. Ključevi su u PKCS#8 formatu (Java/Spring to zahteva).
set -euo pipefail
cd "$(dirname "$0")"
DAYS=825

key() {  # nov RSA ključ u PKCS#8 formatu
  openssl genrsa -out "$1.tmp" 2048 2>/dev/null
  openssl pkcs8 -topk8 -nocrypt -in "$1.tmp" -out "$1"
  rm -f "$1.tmp"
}

make_ca() {  # make_ca <ime> <CN>
  key "$1.key"
  openssl req -new -key "$1.key" -out "$1.csr" -subj "/CN=$2"
  printf '%s\n' "basicConstraints=critical,CA:TRUE" "keyUsage=critical,keyCertSign,cRLSign" \
    "subjectKeyIdentifier=hash" > "$1.ext"
  openssl x509 -req -in "$1.csr" -signkey "$1.key" -days "$DAYS" -out "$1.crt" -extfile "$1.ext" 2>/dev/null
  rm -f "$1.csr" "$1.ext"
}

sign() {  # sign <ime> <CN> <extendedKeyUsage> <SAN ili "">
  local name=$1 cn=$2 eku=$3 san=$4 ca=ca
  key "$name.key"
  openssl req -new -key "$name.key" -out "$name.csr" -subj "/CN=$cn"
  {
    echo "basicConstraints=CA:FALSE"
    echo "keyUsage=critical,digitalSignature,keyEncipherment"
    echo "extendedKeyUsage=$eku"
    echo "subjectKeyIdentifier=hash"
    echo "authorityKeyIdentifier=keyid,issuer"
    [ -n "$san" ] && echo "subjectAltName=$san"
  } > "$name.ext"
  openssl x509 -req -in "$name.csr" -CA "$ca.crt" -CAkey "$ca.key" -CAcreateserial \
    -days "$DAYS" -out "$name.crt" -extfile "$name.ext" 2>/dev/null
  rm -f "$name.csr" "$name.ext"
}

# Lab CA: njemu veruju lab alat (gateway), banka (klijenti) i payout servis (banka)
make_ca ca "Payout Lab CA"

# Serverski sertifikati
sign gateway "gateway" serverAuth "DNS:gateway,DNS:localhost,IP:127.0.0.1"
sign bank    "bank"    serverAuth "DNS:bank,DNS:localhost,IP:127.0.0.1"
sign psp     "psp"     serverAuth "DNS:psp,DNS:localhost,IP:127.0.0.1"
sign parking "parking" serverAuth "DNS:parking,DNS:localhost,IP:127.0.0.1"

# Klijentski sertifikat PSP servisa (mTLS ka banci)
sign psp-client "psp-service" clientAuth ""

rm -f ./*.srl
chmod 644 ./*.crt ./*.key   # lab: kontejneri čitaju ključeve kao ne-root korisnici
echo "Sertifikati generisani u $(pwd)"
