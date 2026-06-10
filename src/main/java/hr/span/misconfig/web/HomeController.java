package hr.span.misconfig.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // Tajna ucitana iz konfiguracije - namjerno je prikazujemo da pokazemo problem (#3).
    @Value("${app.api.secret-key}")
    private String apiSecret;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String home(Authentication auth, Model model) {
        model.addAttribute("username", auth.getName());
        model.addAttribute("apiSecret", apiSecret); // GRESKA: izlazemo tajnu u UI
        return "home";
    }

    /** Stranica koja namjerno baca iznimku da pokazemo izlozeni stack trace (#1). */
    @GetMapping("/trigger-error")
    public String triggerError() {
        throw new RuntimeException("Interna greska: veza na bazu jdbc:h2:mem:demo nije dostupna");
    }

    @GetMapping("/xml-demo")
    public String xmlDemo() {
        return "xml-demo";
    }
}
