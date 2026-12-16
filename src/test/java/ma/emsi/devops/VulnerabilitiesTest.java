package ma.emsi.devops;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ma.emsi.devops.security.CryptoUtils;
import ma.emsi.devops.xml.XmlImportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** Les tests prouvent que les failles sont réelles (ils réussissent tant qu'elles sont là). */
@SpringBootTest
@AutoConfigureMockMvc
class VulnerabilitiesTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private XmlImportService xml;

    @Test
    void normalSearchReturnsOneUser() throws Exception {
        mvc.perform(get("/users").param("name", "alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void sqlInjectionReturnsEveryUser() throws Exception {
        mvc.perform(get("/users").param("name", "' OR '1'='1"))
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void sqlInjectionBypassesLogin() throws Exception {
        mvc.perform(post("/login").param("username", "admin' --").param("password", "faux"))
                .andExpect(status().isOk());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/login").param("username", "admin").param("password", "faux"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void reflectedXssKeepsTheScript() throws Exception {
        mvc.perform(get("/search").param("q", "<script>alert(1)</script>"))
                .andExpect(content().string(containsString("<script>alert(1)</script>")));
    }

    @Test
    void storedXssKeepsTheScript() throws Exception {
        mvc.perform(post("/comments").param("author", "eve").param("content", "<img src=x onerror=alert(2)>"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/comments"))
                .andExpect(content().string(containsString("<img src=x onerror=alert(2)>")));
    }

    @Test
    void cryptoHelpersAreUsable() {
        assertThat(CryptoUtils.md5("admin123")).isEqualTo("0192023a7bbd73250516f069df18b500");
        assertThat(CryptoUtils.sessionToken()).isNotBlank();
        assertThat(CryptoUtils.encrypt("abc")).isNotEmpty();
    }

    @Test
    void xmlImportCountsProducts() {
        assertThat(xml.countProducts("<c><product/><product/></c>")).isEqualTo(2);
    }
}
