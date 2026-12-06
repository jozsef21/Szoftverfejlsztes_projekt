package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Alkalmazas;

import org.springframework.stereotype.Service;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Filmek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Termek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Vetitesek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.FilmekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.TermekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.VetitesekRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VetitesekService {

    private final VetitesekRepository vetitesekRepository;
    private final FilmekRepository filmekRepository;
    private final TermekRepository termekRepository;

    public VetitesekService(VetitesekRepository vetitesekRepository,
                            FilmekRepository filmekRepository,
                            TermekRepository termekRepository) {
        this.vetitesekRepository = vetitesekRepository;
        this.filmekRepository = filmekRepository;
        this.termekRepository = termekRepository;
    }

    public List<Vetitesek> getAllVetitesek() {
        return vetitesekRepository.findAll();
    }

    public List<String> getAllFilmCimek() {
        return filmekRepository.findAll().stream()
                .map(Filmek::getCim)
                .collect(Collectors.toList());
    }

    public List<Termek> getAllTermekek() {
        return termekRepository.findAll();
    }

    public Filmek findFilmByCim(String cim) {
        return filmekRepository.findById(cim).orElse(null);
    }

    public void saveVetites(String filmCim, Termek terem, LocalDate datum, String ido) {
        Filmek filmEntity = findFilmByCim(filmCim);
        if (filmEntity == null) {
            throw new IllegalArgumentException("Nem található ilyen film az adatbázisban!");
        }

        String teljesIdopontStr = datum.toString() + "T" + ido;
        LocalDateTime parsedDateTime = LocalDateTime.parse(teljesIdopontStr);

        Vetitesek uj = Vetitesek.builder()
                .filmek_id(filmEntity)
                .terem_id(terem)
                .Kezdes_idopont(parsedDateTime)
                .build();

        vetitesekRepository.save(uj);
    }

    public void updateVetites(Vetitesek vetites, String filmCim, Termek terem, LocalDate datum, String ido) {
        Filmek filmEntity = findFilmByCim(filmCim);
        if (filmEntity == null) {
            throw new IllegalArgumentException("Nem található ilyen film az adatbázisban!");
        }

        String teljesIdopontStr = datum.toString() + "T" + ido;
        LocalDateTime parsedDateTime = LocalDateTime.parse(teljesIdopontStr);

        vetites.setFilmek_id(filmEntity);
        vetites.setTerem_id(terem);
        vetites.setKezdes_idopont(parsedDateTime);

        vetitesekRepository.save(vetites);
    }

    public void deleteVetites(Vetitesek vetites) {
        vetitesekRepository.delete(vetites);
    }
}