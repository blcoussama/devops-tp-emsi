package ma.emsi.devops.users;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** FAILLE volontaire : injection SQL (la valeur est concaténée dans la requête). */
    public List<Map<String, Object>> findByName(String name) {
        String sql = "SELECT id, username, role FROM users WHERE username = '" + name + "'";
        return jdbc.queryForList(sql);
    }

    /** FAILLE volontaire : contournement d'authentification par injection SQL. */
    public boolean authenticate(String username, String passwordHash) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = '" + username
                + "' AND password_md5 = '" + passwordHash + "'";
        Integer count = jdbc.queryForObject(sql, Integer.class);
        return count != null && count > 0;
    }
}
