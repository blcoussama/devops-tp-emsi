package ma.emsi.devops.search;

import java.io.IOException;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SearchController {

    /** FAILLE volontaire : XSS réfléchi (le terme recherché est écrit dans la page sans échappement). */
    @GetMapping("/search")
    public void search(@RequestParam String q, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write("<html><body><h1>Résultats pour " + q + "</h1><p>Aucun produit.</p></body></html>");
    }
}
