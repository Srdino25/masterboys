package mx.ipn.upiit.masterboys.controller;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PaquetesController {

    private final JdbcTemplate jdbcTemplate;

    public PaquetesController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/paquetes")
    public String paquetes(Model model) {
        List<Map<String, Object>> ofertas = jdbcTemplate.queryForList(
                "SELECT id, nombre, tipo, precio_base, duracion_horas FROM ofertas WHERE activo=1 ORDER BY id"
        );
        model.addAttribute("ofertas", ofertas);
        return "paquetes";
    }
}
