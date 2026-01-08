package mx.ipn.upiit.masterboys.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PanelsController {

    @GetMapping("/cliente/panel")
    public String panelCliente() {
        return "cliente-panel";
    }

    @GetMapping("/admin/panel")
    public String panelAdmin() {
        return "admin-panel";
    }
}
