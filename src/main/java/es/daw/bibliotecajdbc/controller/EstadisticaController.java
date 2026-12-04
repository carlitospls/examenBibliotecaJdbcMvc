package es.daw.bibliotecajdbc.controller;

import es.daw.bibliotecajdbc.service.EstadisticaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class EstadisticaController {

    private final EstadisticaService estadisticaService;

    @GetMapping("/estadisticas")
    public String listar(Model model) {
        model.addAttribute("estadisticas", estadisticaService.listar());
        return "estadisticas";
    }
}
