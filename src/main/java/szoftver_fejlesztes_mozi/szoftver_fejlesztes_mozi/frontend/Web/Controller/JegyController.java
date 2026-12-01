package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Web.Controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.*;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.JegyekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.KedvezmenyekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.VetitesekRepository;

import java.util.ArrayList;
import java.util.List;

@Controller
public class JegyController {

    private VetitesekRepository vetitesekRepository;
    private KedvezmenyekRepository kedvezmenyekRepository;
    private JegyekRepository jegyekRepository;

    @Autowired
    public JegyController(VetitesekRepository vetitesekRepository,
                          KedvezmenyekRepository kedvezmenyekRepository,
                          JegyekRepository jegyekRepository) {
        this.vetitesekRepository = vetitesekRepository;
        this.kedvezmenyekRepository = kedvezmenyekRepository;
        this.jegyekRepository = jegyekRepository;
    }

    @GetMapping("/jegy")
    public String jegyVásárlásOldal(@RequestParam("vetitesId") Integer vetitesId, Model model) {
        Vetitesek vetites = vetitesekRepository.findById(vetitesId).orElse(null);

        if (vetites == null) {
            return "redirect:/musor";
        }

        List<Jegyek> foglaltJegyekLista = jegyekRepository.findByVetites(vetites);

        List foglaltHelyek = new ArrayList<>();
        for (Jegyek jegy : foglaltJegyekLista) {
            foglaltHelyek.add(java.util.Map.of(
                    "sor", jegy.getSorszam(),
                    "oszlop", jegy.getOszlopszam()
            ));
        }
        // --- ITT A JAVÍTÁS: Kedvezmények lekérése az adatbázisból ---
        Kedvezmenyek kedvDiak = kedvezmenyekRepository.findById("Diák").orElse(null);
        Kedvezmenyek kedvNyugdijas = kedvezmenyekRepository.findById("Nyugdíjas").orElse(null);
        Kedvezmenyek kedvGyerek = kedvezmenyekRepository.findById("Gyerek").orElse(null);

        int diakSzazalek = (kedvDiak != null && kedvDiak.getSzazalek() != null) ? kedvDiak.getSzazalek() : 0;
        int nyugdijasSzazalek = (kedvNyugdijas != null && kedvNyugdijas.getSzazalek() != null) ? kedvNyugdijas.getSzazalek() : 0;
        int gyerekSzazalek = (kedvGyerek != null && kedvGyerek.getSzazalek() != null) ? kedvGyerek.getSzazalek() : 0;
        // -------------------------------------------------------------

        Filmek film = vetites.getFilmek_id();
        model.addAttribute("film", film);
        model.addAttribute("vetites", vetites);
        model.addAttribute("foglaltHelyek", foglaltHelyek);
        model.addAttribute("diakKedvezmenySzazalek",diakSzazalek);
        model.addAttribute("nyugdijasKedvezmenySzazalek", nyugdijasSzazalek);
        model.addAttribute("gyerekKedvezmenySzazalek", gyerekSzazalek);

        return "jegy";
    }

    @PostMapping("/api/foglalas")
    @ResponseBody
    public ResponseEntity<?> helyfoglalas(@RequestBody HelyfoglalasRequest request, HttpSession session) {
        Felhasznalok felhasznalo = (Felhasznalok) session.getAttribute("user");
        if (felhasznalo == null) {
            return ResponseEntity.status(401).body(java.util.Collections.singletonMap("error", "Helyfoglaláshoz bejelentkezés szükséges"));
        }

        Vetitesek vetites = vetitesekRepository.findById(request.getVetitesId()).orElse(null);
        if (vetites == null) {
            return ResponseEntity.badRequest().body(java.util.Collections.singletonMap("error", "A vetítés nem található."));
        }
        Kedvezmenyek kedvDiak = kedvezmenyekRepository.findById("Diák").orElse(null);
        Kedvezmenyek kedvNyugdijas = kedvezmenyekRepository.findById("Nyugdíjas").orElse(null);
        Kedvezmenyek kedvGyerek = kedvezmenyekRepository.findById("Gyerek").orElse(null);
        Kedvezmenyek kedvNincs = kedvezmenyekRepository.findById("Nincs").orElse(null);

        int alapAr = vetites.getAlapar();

        List<Jegyek> letrehozottJegyek = new ArrayList<>();

        int diakMarad = request.getDiakDb();
        int nyugdijasMarad = request.getNyugdijasDb();
        int gyerekMarad = request.getGyerekDb();

        for (HelyfoglalasRequest.HelyDto hely : request.getHelyek()) {
            Kedvezmenyek aktualisKedvezmeny;
            int ar = alapAr;

            if (diakMarad > 0) {
                aktualisKedvezmeny = kedvDiak;
                diakMarad--;
                if (kedvDiak != null && kedvDiak.getSzazalek() != null) {
                    ar = alapAr * (100 - kedvDiak.getSzazalek()) / 100;
                }
            } else if (nyugdijasMarad > 0) {
                aktualisKedvezmeny = kedvNyugdijas;
                nyugdijasMarad--;
                if (kedvNyugdijas != null && kedvNyugdijas.getSzazalek() != null) {
                    ar = alapAr * (100 - kedvNyugdijas.getSzazalek()) / 100;
                }
            } else if (gyerekMarad > 0) {
                aktualisKedvezmeny = kedvGyerek;
                gyerekMarad--;
                if (kedvGyerek != null && kedvGyerek.getSzazalek() != null) {
                    ar = alapAr * (100 - kedvGyerek.getSzazalek()) / 100;
                }
            } else {
                aktualisKedvezmeny = kedvNincs;
            }
            Jegyek jegy = Jegyek.builder()
                    .vetites(vetites)
                    .regisztraltNev(felhasznalo)
                    .kedvezmenyNev(aktualisKedvezmeny)
                    .sorszam(hely.getSor())
                    .oszlopszam(hely.getOszlop())
                    .veglegesAr(ar)
                    .build();

            letrehozottJegyek.add(jegy);
        }
        jegyekRepository.saveAll(letrehozottJegyek);

        return ResponseEntity.ok(java.util.Collections.singletonMap("message", "A helyfoglalás sikeresen megtörtént!"));
    }
}