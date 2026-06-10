package hr.span.misconfig.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webmvc.error.ErrorAttributes;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.ServletWebRequest;

import java.util.Map;

/**
 * RANJIVI error kontroler (A02 - CWE-209).
 *
 * Namjerno trazi SVE atribute greske (ukljucujuci stack trace, poruku i naziv iznimke)
 * i prosljeduje ih u error.html, koji ih onda prikazuje korisniku.
 *
 * Time zaobilazimo ogranicenje zadane Whitelabel stranice (koja ne ispisuje ${trace}),
 * pa se curenje informacija jasno vidi i u pregledniku.
 */
@Controller
public class CustomErrorController implements ErrorController {

    private final ErrorAttributes errorAttributes;

    public CustomErrorController(ErrorAttributes errorAttributes) {
        this.errorAttributes = errorAttributes;
    }

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        ServletWebRequest webRequest = new ServletWebRequest(request);

        // GRESKA: dohvacamo apsolutno sve - poruku, iznimku, stack trace, binding greske.
        ErrorAttributeOptions options = ErrorAttributeOptions.of(
                ErrorAttributeOptions.Include.MESSAGE,
                ErrorAttributeOptions.Include.EXCEPTION,
                ErrorAttributeOptions.Include.STACK_TRACE,
                ErrorAttributeOptions.Include.BINDING_ERRORS,
                ErrorAttributeOptions.Include.PATH);

        Map<String, Object> attrs = errorAttributes.getErrorAttributes(webRequest, options);

        model.addAttribute("status", attrs.get("status"));
        model.addAttribute("error", attrs.get("error"));
        model.addAttribute("message", attrs.get("message"));
        model.addAttribute("exception", attrs.get("exception"));
        model.addAttribute("trace", attrs.get("trace"));   // <-- stack trace izlozen korisniku
        model.addAttribute("path", attrs.get("path"));
        model.addAttribute("timestamp", attrs.get("timestamp"));
        return "error";
    }
}
