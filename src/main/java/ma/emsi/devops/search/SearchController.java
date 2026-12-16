package ma.emsi.devops.search;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SearchController {

    /** FAILLE volontaire : XSS réfléchi (le terme recherché est renvoyé sans échappement). */
    @GetMapping(value = "/search", produces = MediaType.TEXT_HTML_VALUE)
    public String search(@RequestParam String q) {
        return "<html><body><h1>Résultats pour " + q + "</h1><p>Aucun produit.</p></body></html>";
    }
}
