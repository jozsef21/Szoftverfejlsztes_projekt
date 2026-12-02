package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Web.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Filmek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Vetitesek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.VetitesekRepository;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class MusorController {

    private final VetitesekRepository vetitesekRepository;

    @Autowired
    public MusorController(VetitesekRepository vetitesekRepository) {
        this.vetitesekRepository = vetitesekRepository;
    }

    public record NapElem(String nev, String datum, String aktiv) {}

    @GetMapping("/musor")
    public String musorMegjelenitese(@RequestParam(value = "nap", required = false) String napSzures, Model model) {
        List<Vetitesek> osszesVetites = vetitesekRepository.findAll();

        LocalDate ma = LocalDate.now();
        LocalDate celDatum = (napSzures != null && !napSzures.isEmpty()) ? LocalDate.parse(napSzures) : ma;

        List<Vetitesek> szurtVetitesek = osszesVetites.stream()
                .filter(v -> v.getKezdes_idopont().toLocalDate().equals(celDatum))
                .collect(Collectors.toList());

        Map<Filmek, List<Vetitesek>> filmenkentCsoportositva = szurtVetitesek.stream()
                .collect(Collectors.groupingBy(Vetitesek::getFilmek_id));

        List<NapElem> napokLista = new ArrayList<>();
        Locale magyarLocale = new Locale("hu", "HU");

        LocalDate aktualisDatum = ma;
        int generaltDb = 0;

        while (generaltDb < 7) {
            String datumStr = aktualisDatum.toString();

            String megjelenitettNev;
            if (aktualisDatum.equals(ma)) {
                megjelenitettNev = "Ma";
            } else {
                int endIndex = aktualisDatum.getDayOfWeek().getValue();
                if (endIndex % 6 == 0 || endIndex == 4)
                {
                    endIndex = 3;
                } else endIndex = 2;
                String nev = aktualisDatum.getDayOfWeek().getDisplayName(TextStyle.FULL, magyarLocale);
                megjelenitettNev = nev.substring(0, 1).toUpperCase() + nev.substring(1,endIndex);
            }

            String aktivStatusz = datumStr.equals(celDatum.toString()) ? "aktiv" : "";

            napokLista.add(new NapElem(megjelenitettNev, datumStr, aktivStatusz));
            generaltDb++;

            aktualisDatum = aktualisDatum.plusDays(1);
        }

        model.addAttribute("napokLista", napokLista);
        model.addAttribute("musorLista", filmenkentCsoportositva);
        return "musor";
    }
}