package ma.emsi.devops.tools;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ToolsController {

    private static final String DOCUMENTS = "documents/";

    /** FAILLE volontaire : injection de commande (l'hôte est passé à un shell). */
    @GetMapping("/ping")
    public String ping(@RequestParam String host) throws IOException {
        Process process = Runtime.getRuntime().exec(new String[] {"sh", "-c", "ping -c 1 " + host});
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        StringBuilder output = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            output.append(line).append('\n');
        }
        return output.toString();
    }

    /** FAILLE volontaire : traversée de répertoires (../) et flux jamais fermé. */
    @GetMapping("/files")
    public String read(@RequestParam String name) {
        try {
            FileInputStream in = new FileInputStream(new File(DOCUMENTS + name));
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }
}
