# A02:2025 Security Misconfiguration — RANJIVA verzija

Spring Boot 4 / Java 25 / Thymeleaf demo (simulirana trgovina) koja **namjerno** sadrži
osam tipova pogrešne konfiguracije iz OWASP A02:2025. Služi isključivo za edukaciju.

Za razliku od A01 (logika koda), A02 živi prije svega u **konfiguraciji** —
zato najviše pažnje obrati na `application.properties` i `config/SecurityConfig.java`.

## Pokretanje

```bash
mvn spring-boot:run
```
- Aplikacija: <http://localhost:8080>
- Prijava: `admin / admin` (zadani račun!) ili `korisnik / korisnik123`

## Osam A02 pogrešnih konfiguracija i kako ih demonstrirati

### 1. Detaljne poruke o greškama / stack trace (CWE-209)
Otvori `/trigger-error`. Korisnik vidi puni stack trace, naziv baze i interne detalje
na prilagođenoj error stranici (`templates/error.html`).

> Napomena: zadana Spring Boot „Whitelabel" stranica NE prikazuje stack trace u pregledniku
> čak ni uz `include-stacktrace=always` — trace ide samo u JSON odgovor. Zato projekt ima
> vlastiti `ErrorController` + `error.html` koji namjerno ispiše trace, pa je curenje
> vidljivo i u pregledniku. Isti efekt kroz API: `curl -H "Accept: application/json" http://localhost:8080/trigger-error`.

### 2. Svi Actuator endpointi izloženi bez zaštite (CWE-489)
```
http://localhost:8080/actuator           → popis svih endpointa
http://localhost:8080/actuator/env       → varijable okoline i tajne
http://localhost:8080/actuator/heapdump  → preuzimanje heap dumpa (sadrži tajne!)
http://localhost:8080/actuator/beans     → interna struktura aplikacije
```
Po defaultu bi bio izložen samo `/health`; ovdje je `exposure.include=*`.

### 3. Tajne hardkodirane u konfiguraciji (CWE-260, CWE-13)
U `application.properties` stoje `app.api.secret-key`, `app.db.master-password`,
`app.jwt.signing-secret`. Vidljive su i na početnoj stranici i preko `/actuator/env`.

### 4. Debug i razvojne postavke u produkciji (CWE-489, CWE-11)
`debug=true`, isključen Thymeleaf cache, H2 konzola otvorena na `/h2-console`
(uz `web-allow-others=true`).

### 5. Nesigurni cookie atributi (CWE-1004, CWE-614)
Session cookie nema `HttpOnly` ni `Secure`. Provjeri u DevTools → Application → Cookies:
`JSESSIONID` je čitljiv iz JavaScripta (`document.cookie`) i ide preko običnog HTTP-a.

### 6. Permisivni CORS (CWE-942)
U `SecurityConfig` je `allowedOrigins("*")` — bilo koja vanjska stranica može slati
zahtjeve na API u ime korisnika.

### 7. Isključena sigurnosna HTTP zaglavlja (CWE-16)
`.headers(headers -> headers.disable())` — nema CSP, HSTS, X-Frame-Options, Referrer-Policy.
Provjeri response zaglavlja u DevTools → Network.

### 8. XXE — XML External Entity (CWE-611)
Otvori `/xml-demo`, zalijepi payload iz upute na stranici i pošalji — XML parser
pročita lokalnu datoteku (`file:///etc/hostname`) i vrati njen sadržaj.

## Gdje je koji problem u kodu

| # | Konfiguracija | Datoteka |
|---|---------------|----------|
| 1,2,3,4,5 | greške, actuator, tajne, debug, cookie | `application.properties` |
| 2,6,7,3 | actuator authz, CORS, zaglavlja, zadani admin | `config/SecurityConfig.java` |
| 8 | XML parser | `web/XmlController.java` |
| 1 | prikaz tracea u pregledniku | `web/CustomErrorController.java` + `templates/error.html` |

Rješenja: vidi `a02-misconfig-fixed` i `VJEZBE.md`.
