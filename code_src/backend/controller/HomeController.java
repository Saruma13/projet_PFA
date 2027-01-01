package ma.ensias.livrables.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Redirige la racine du site vers la page de connexion.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String index() {
        return "redirect:/login.html";
    }
}
