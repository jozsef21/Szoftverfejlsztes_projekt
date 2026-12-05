package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Controller.Web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Filmek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Vetitesek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Web.MusorService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
public class MusorController {

    private final MusorService musorService;

    public MusorController(MusorService musorService) {
        this.musorService = musorService;
    }

    @GetMapping("/musor")
    public String musorMegjelenitese(@RequestParam(value = "nap", required = false) String napSzures, Model model) {
        LocalDate ma = LocalDate.now();
        LocalDate celDatum = (napSzures != null && !napSzures.isEmpty()) ? LocalDate.parse(napSzures) : ma;

        List<Vetitesek> szurtVetitesek = musorService.getVetitesekByDatum(celDatum);
        Map<Filmek, List<Vetitesek>> filmenkentCsoportositva = musorService.csoportositFilmenkent(szurtVetitesek);
        List<MusorService.NapElem> napokLista = musorService.getNapokLista(celDatum);

        model.addAttribute("napokLista", napokLista);
        model.addAttribute("musorLista", filmenkentCsoportositva);
        return "musor";
    }
}