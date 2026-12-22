package ca.uc.evenuc.controller;

import ca.uc.evenuc.dto.CategorieDto;
import ca.uc.evenuc.service.EvenementService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CategorieController {

    private final EvenementService evenementService;

    public CategorieController(EvenementService evenementService) {
        this.evenementService = evenementService;
    }

    @GetMapping("/api/categories")
    public List<CategorieDto> categories() {
        return evenementService.categories();
    }
}
