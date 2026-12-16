package ma.emsi.devops.comments;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CommentController {

    private final JdbcTemplate jdbc;

    public CommentController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostMapping("/comments")
    public String add(@RequestParam String author, @RequestParam String content) {
        jdbc.update("INSERT INTO comments (author, content) VALUES (?, ?)", author, content);
        return "redirect:/comments";
    }

    @GetMapping("/comments")
    public String list(Model model) {
        model.addAttribute("comments", jdbc.queryForList("SELECT author, content FROM comments ORDER BY id"));
        return "comments";
    }
}
