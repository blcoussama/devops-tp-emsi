package ma.emsi.devops.users;

import java.util.List;
import java.util.Map;

import ma.emsi.devops.security.CryptoUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    private final UserRepository users;

    public UserController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/users")
    public List<Map<String, Object>> search(@RequestParam String name) {
        return users.findByName(name);
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam String username, @RequestParam String password) {
        // FAILLE volontaire : le mot de passe est écrit dans les journaux
        System.out.println("Connexion de " + username + " avec le mot de passe " + password);
        if (users.authenticate(username, CryptoUtils.md5(password))) {
            // FAILLE volontaire : cookie de session sans HttpOnly ni Secure
            ResponseCookie session = ResponseCookie.from("SESSION", CryptoUtils.sessionToken())
                    .httpOnly(false).secure(false).build();
            return ResponseEntity.ok().header("Set-Cookie", session.toString()).body("OK");
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Echec");
    }
}
