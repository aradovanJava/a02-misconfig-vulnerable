package hr.span.misconfig;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * OWASP A02:2025 - Security Misconfiguration: RANJIVA verzija.
 *
 * Aplikacija namjerno sadrzi sedam tipova pogresne konfiguracije.
 * Vecina ih je u application.properties i sigurnosnoj konfiguraciji, a ne u logici koda.
 *
 * Prijava: admin/admin (zadani racun!), korisnik/korisnik123
 * H2 konzola: http://localhost:8080/h2-console
 */
@SpringBootApplication
public class MisconfigVulnerableApplication {
    public static void main(String[] args) {
        SpringApplication.run(MisconfigVulnerableApplication.class, args);
    }
}
