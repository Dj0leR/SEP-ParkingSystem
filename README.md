# Payout lab: gateway, load balancing, rate limit, mTLS, dual write i outbox

Mali sistem za vežbe. Dve prodavnice (`shop-a` i `shop-b`) traže isplate preko payout servisa,
a servis ih šalje eksternoj banci. Svi scenariji se testiraju kroz web interfejs (http://localhost:8090).

Servisi `payout` i `bank` su Spring Boot 4 aplikacije (Java 25, Spring Data JPA).

## Pokretanje

Potrebno: Docker sa Compose pluginom i `openssl` (macOS LibreSSL je dovoljan; na Windows-u kroz Git Bash ili WSL).

```bash
./certs/gen-certs.sh                 # lab CA i sertifikati za gateway, banku i payout servis
docker compose up -d --build         # prvi build preuzima Maven zavisnosti
```

Početni podaci (`data.sql`): dve prodavnice i 4 isplaćena transfera
(2 za `shop-a`, 2 za `shop-b`) sa odgovarajućim isplatama u banci (4 isplate).

**Browser i lab sertifikat.** UI iz browser-a direktno poziva gateway na `https://localhost:8443`. Gateway ima
sertifikat potpisan lab CA-om, pa browser mora da veruje tom CA (za demo instalirati CA.crt u trusted root certificates). 

---

## 1. Gateway i load balancing

Unesi API ključ (`key-shop-a` ili `key-shop-b`) i klikni **Test transfers**. Browser šalje
`GET https://localhost:8443/api/transfers` nginx-u, nginx ga prosleđuje na `payout-1` ili `payout-2`, a ispod dugmeta
piše koja instanca je odgovorila (zaglavlje `X-Instance`). Zahtevi se smenjuju između instanci.

Nginx iz API ključa određuje tenant i prosleđuje ga u zaglavlju `X-Tenant-Id` (zaglavlje koje pošalje klijent
se prepisuje), pa svaka prodavnica dobija samo svoje transfere. Nepoznat ključ → **401** od nginx-a.

### Demo
```bash
docker compose stop payout-1    # Test transfers: sve ide na payout-2
docker compose start payout-1
```

## 2. Rate limiting po tenantu

```nginx
limit_req_zone $tenant_id zone=per_tenant:10m rate=5r/s;   # ključ je tenant, 10 MB deljene memorije za brojače
limit_req zone=per_tenant burst=10 nodelay;                # do 10 zahteva iznad limita odmah, ostali → 429
```
### Demo
Unesi API ključ i broj zahteva (npr. 20) i klikni **Pošalji zahteve**. Zahtevi idu jedan po jedan dok nginx ne
vrati **429**: prolazi ih oko 11 (5 r/s + `burst=10`). Odmah zatim pošalji sa ključem druge prodavnice: njoj
zahtevi i dalje prolaze. Posle par sekundi limit se ponovo puni (5 zahteva u sekundi).

## 3. mTLS ka banci

Banka (`server.ssl.client-auth=need`) u TLS handshake-u traži klijentski sertifikat i proverava da je potpisan
CA-om iz svog truststore-a (`ca.crt`), da važi, i da klijent ima privatni ključ za njega. Tek tada prihvata zahtev.

### Demo

- **Test payments sa sertifikatom:** payout zove banku preko `RestTemplate`-a sa SSL bundle-om `bank-client`
  (klijentski sertifikat + CA) → lista isplata.
- **Test payments bez sertifikata:** isti poziv sa bundle-om `bank-trust` (samo CA, bez klijentskog sertifikata)
  → banka prekida handshake (`certificate_required`), payout vraća **502** sa razlogom.

## 4. Dual write bez outbox-a

`TransferService.createDirect()` je jedna `@Transactional` metoda: upiše transfer (`PENDING`), preko
`BankPaymentsService.pay()` pozove banku, pa ažurira status (`SENT`). Transakcija baze obuhvata samo upise u
payout bazu; poziv banke je spoljni sistem i rollback ga ne poništava.

### Demo

Ugasi banku (`docker compose stop bank`) i pošalji transfer: poziv banke pada, klijent dobija **502**, a
transakcija se poništava, pa transfer ne ostaje u bazi. Uporedi sa outbox-om (sekcija 5), gde se transfer
prihvata i isplaćuje kad se banka vrati (`docker compose start bank`).

Zatim ugasi payout dok čeka banku: banka posle isplate čeka 10 s pre odgovora, pa u tom roku
`docker compose kill payout-1` (instanca iz `X-Instance`). Transakcija u payout bazi se poništava (nema transfera),
a banka je već isplatila: u tabeli banke postoji `transfer-{id}` kome u payout-u ne odgovara nijedan red.


## 5. Transactional outbox

Ista stranica, ali zahtev ide na `POST /api/transfers/outbox`. Transfer se prvo upiše kao `QUEUED` i to se
commit-uje. Status `QUEUED` ovde ima
ulogu outbox-a, pa posebna outbox tabela nije potrebna (ona ima smisla kada poruka nije isto što i poslovni red,
npr. webhook ka prodavnici). Odmah posle commit-a `OutboxSender` šalje transfer banci (u svojoj transakciji,
`FOR UPDATE SKIP LOCKED`) i menja status u `SENT`. Ako banka nije dostupna, transfer ostaje `QUEUED`, a
`OutboxScheduler` (u obe instance, na svaka 2 minuta) ga šalje ponovo. API vraća **202** sa trenutnim statusom.

### Demo

1. **Normalan tok:** pošalji transfer → posle ~10 s (pauza u banci) `SENT` i isplata u banci.
2. **Banka nedostupna:** `docker compose stop bank`, pošalji nekoliko transfera → svi ostaju `QUEUED`.
   `docker compose start bank` → scheduler ih isporučuje u sledećem prolazu (najviše 2 minuta), svi postaju `SENT`.
   Ništa nije izgubljeno.
3. **Payout pada dok čeka banku:** banka posle isplate čeka 10 s pre odgovora (`lab.pay-delay`, `PAY_DELAY=0s` je
   isključuje). U tom roku `docker compose kill payout-1` (ili instanca iz `X-Instance`): banka je isplatila, a transfer
   je ostao `QUEUED`. Scheduler ga šalje ponovo, banka prepoznaje referencu `transfer-{id}` i vraća postojeću
   isplatu (HTTP 200, u logu banke "PONOVLJEN ZAHTEV") → transfer postaje `SENT`, a u banci je **jedna** isplata.


