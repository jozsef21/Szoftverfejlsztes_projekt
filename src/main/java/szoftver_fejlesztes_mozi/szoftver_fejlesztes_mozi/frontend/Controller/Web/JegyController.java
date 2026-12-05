package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Controller.Web;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Felhasznalok;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Filmek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Vetitesek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Web.JegyService;

import java.util.Collections;

@Controller
public class JegyController {

    private final JegyService jegyService;

    public JegyController(JegyService jegyService) {
        this.jegyService = jegyService;
    }

    @GetMapping("/jegy")
    public String jegyVásárlásOldal(@RequestParam("vetitesId") Integer vetitesId, Model model) {
        Vetitesek vetites = jegyService.findVetitesById(vetitesId);

        if (vetites == null) {
            return "redirect:/musor";
        }

        var foglaltHelyek = jegyService.getFoglaltHelyekMap(vetites);

        int diakSzazalek = jegyService.getKedvezmenySzazalek("Diák");
        int nyugdijasSzazalek = jegyService.getKedvezmenySzazalek("Nyugdíjas");
        int gyerekSzazalek = jegyService.getKedvezmenySzazalek("Gyerek");

        Filmek film = vetites.getFilmek_id();
        model.addAttribute("film", film);
        model.addAttribute("vetites", vetites);
        model.addAttribute("foglaltHelyek", foglaltHelyek);
        model.addAttribute("diakKedvezmenySzazalek", diakSzazalek);
        model.addAttribute("nyugdijasKedvezmenySzazalek", nyugdijasSzazalek);
        model.addAttribute("gyerekKedvezmenySzazalek", gyerekSzazalek);

        return "jegy";
    }

    @PostMapping("/api/foglalas")
    @ResponseBody
    public ResponseEntity<?> helyfoglalas(@RequestBody HelyfoglalasRequest request, HttpSession session) {
        Felhasznalok felhasznalo = (Felhasznalok) session.getAttribute("user");
        if (felhasznalo == null) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "Helyfoglaláshoz bejelentkezés szükséges"));
        }

        boolean sikeres = jegyService.helyfoglalasMentese(request, felhasznalo);
        if (!sikeres) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "A vetítés nem található vagy hiba történt a foglalás során."));
        }

        return ResponseEntity.ok(Collections.singletonMap("message", "A helyfoglalás sikeresen megtörtént!"));
    }
}