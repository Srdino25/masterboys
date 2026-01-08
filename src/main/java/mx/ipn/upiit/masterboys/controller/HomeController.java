package mx.ipn.upiit.masterboys.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/nosotros")
public String nosotros() {
    return "nosotros";
}

@GetMapping("/contacto")
public String contacto() {
    return "contacto";
}

@GetMapping("/audio")
public String audio() { return "audio"; }

@GetMapping("/iluminacion")
public String iluminacion() { return "iluminacion"; }

@GetMapping("/extras")
public String extras() { return "extras"; }

}
