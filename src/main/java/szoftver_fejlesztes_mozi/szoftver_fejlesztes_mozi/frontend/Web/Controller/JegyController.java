package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Web.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Filmek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Vetitesek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.VetitesekRepository;

@Controller
public class JegyController {

    private final VetitesekRepository vetitesekRepository;

    @Autowired
    public JegyController(VetitesekRepository vetitesekRepository) {
        this.vetitesekRepository = vetitesekRepository;
    }

    @PostMapping("/jegy")
    public String jegyVásárlásOldal(@RequestParam("vetitesId") Integer vetitesId, Model model) {
        Vetitesek vetites = vetitesekRepository.findById(vetitesId).orElse(null);

        if (vetites == null) {
            return "redirect:/musor";
        }

        Filmek film = vetites.getFilmek_id();
        model.addAttribute("film", film);
        model.addAttribute("vetites", vetites);

        return "jegy";
    }
}