package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Web;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Filmek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Jegyek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Vetitesek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.JegyekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.VetitesekRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MusorService {

    private final VetitesekRepository vetitesekRepository;
    private final JegyekRepository jegyekRepository;

    public MusorService(VetitesekRepository vetitesekRepository, JegyekRepository jegyekRepository) {
        this.vetitesekRepository = vetitesekRepository;
        this.jegyekRepository = jegyekRepository;
    }
    public record NapElem(String nev, String datum, String aktiv) {}

    @Transactional
    public List<Vetitesek> getVetitesekByDatum(LocalDate celDatum) {
        LocalDateTime now = LocalDateTime.now();
        List<Vetitesek> osszesVetites = vetitesekRepository.findAll();

        Set<Integer> torlendoVetitesIds = osszesVetites.stream()
                .filter(v -> v.getKezdes_idopont() != null && v.getKezdes_idopont().isBefore(now))
                .map(Vetitesek::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (!torlendoVetitesIds.isEmpty()) {
            List<Jegyek> torlendoJegyek = jegyekRepository.findAll().stream()
                    .filter(j -> j.getVetites() != null && torlendoVetitesIds.contains(j.getVetites().getId()))
                    .toList();

            if (!torlendoJegyek.isEmpty()) {
                jegyekRepository.deleteAll(torlendoJegyek);
            }
        }

        return osszesVetites.stream()
                .filter(v -> v.getKezdes_idopont() != null)
                .filter(v -> {
                    LocalDate vetitesNapja = v.getKezdes_idopont().toLocalDate();
                    if (!vetitesNapja.equals(celDatum)) {
                        return false;
                    }
                    if (celDatum.equals(LocalDate.now())) {
                        return v.getKezdes_idopont().isAfter(now);
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    public Map<Filmek, List<Vetitesek>> csoportositFilmenkent(List<Vetitesek> vetitesek) {
        Comparator<Vetitesek> idoSzerint = Comparator.comparing(
                Vetitesek::getKezdes_idopont,
                Comparator.nullsLast(Comparator.naturalOrder())
        );

        return vetitesek.stream()
                .sorted(idoSzerint)
                .collect(Collectors.groupingBy(
                        Vetitesek::getFilmek_id,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }

    public List<NapElem> getNapokLista(LocalDate celDatum) {
        List<NapElem> napokLista = new ArrayList<>();
        Locale magyarLocale = new Locale("hu", "HU");
        LocalDate ma = LocalDate.now();
        LocalDate aktualisDatum = ma;
        int generaltDb = 0;

        while (generaltDb < 7) {
            String datumStr = aktualisDatum.toString();
            String megjelenitettNev;

            if (aktualisDatum.equals(ma)) {
                megjelenitettNev = "Ma";
            } else {
                int endIndex = aktualisDatum.getDayOfWeek().getValue();
                if (endIndex % 6 == 0 || endIndex == 4) {
                    endIndex = 3;
                } else {
                    endIndex = 2;
                }
                String nev = aktualisDatum.getDayOfWeek().getDisplayName(TextStyle.FULL, magyarLocale);
                megjelenitettNev = nev.substring(0, 1).toUpperCase() + nev.substring(1, endIndex);
            }

            String aktivStatusz = datumStr.equals(celDatum.toString()) ? "aktiv" : "";
            napokLista.add(new NapElem(megjelenitettNev, datumStr, aktivStatusz));
            generaltDb++;
            aktualisDatum = aktualisDatum.plusDays(1);
        }

        return napokLista;
    }

}