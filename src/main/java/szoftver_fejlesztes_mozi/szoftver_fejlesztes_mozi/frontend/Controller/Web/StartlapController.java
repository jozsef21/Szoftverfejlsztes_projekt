package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Controller.Web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Filmek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Alkalmazas.FilmekService;

import java.util.List;

@Controller
public class StartlapController {

    private final FilmekService filmekService;

    public StartlapController(FilmekService filmekService) {
        this.filmekService = filmekService;
    }

    @GetMapping("/")
    public String startlap(Model model) {

        List<Filmek> randomFilmek = filmekService.getRandomFilmek(8);

        model.addAttribute("randomFilmek", randomFilmek);
        return "startlap";
    }
}
