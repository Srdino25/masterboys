package mx.ipn.upiit.masterboys;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestDbController {

    private final JdbcTemplate jdbcTemplate;

    public TestDbController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/test/ofertas")
    public List<Map<String, Object>> ofertas() {
        return jdbcTemplate.queryForList(
                "SELECT id, nombre, precio_base, duracion_horas FROM ofertas ORDER BY id"
        );
    }
}
