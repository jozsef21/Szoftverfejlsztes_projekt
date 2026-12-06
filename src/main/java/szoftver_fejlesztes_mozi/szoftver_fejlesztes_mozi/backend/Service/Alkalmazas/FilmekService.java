package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Alkalmazas;

import org.springframework.stereotype.Service;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Filmek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.FilmekRepository;

import java.time.Year;
import java.util.List;

@Service
public class FilmekService {

    private final FilmekRepository filmekRepository;

    public FilmekService(FilmekRepository filmekRepository) {
        this.filmekRepository = filmekRepository;
    }

    public List<Filmek> getAllFilmek() {
        return filmekRepository.findAll();
    }

    public boolean existsByCim(String cim) {
        return filmekRepository.existsById(cim);
    }

    public boolean isYearValid(int year) {
        int currentYear = Year.now().getValue();
        return year >= 1900 && year <= currentYear;
    }

    public void saveFilm(String cim, String rendezo, int kiadasEv, String mufaj) {
        String formatumCim = cim.replace(" ", "_");
        String generatedPlakatPath = "/images/plakat/" + formatumCim + ".jpg";

        Filmek uj = Filmek.builder()
                .cim(cim)
                .rendezo(rendezo)
                .kiadas_ev(kiadasEv)
                .mufaj(mufaj)
                .plakat(generatedPlakatPath)
                .build();

        filmekRepository.save(uj);
    }

    public void updateFilm(Filmek film, String cim, String rendezo, int kiadasEv, String mufaj) {
        String formatumCim = cim.replace(" ", "_");
        String generatedPlakatPath = "/images/plakat/" + formatumCim + ".jpg";

        film.setCim(cim);
        film.setRendezo(rendezo);
        film.setKiadas_ev(kiadasEv);
        film.setMufaj(mufaj);
        film.setPlakat(generatedPlakatPath);

        filmekRepository.save(film);
    }

    public void deleteFilm(Filmek film) {
        filmekRepository.delete(film);
    }

    public List<Filmek> getRandomFilmek(int limit) {
        List<Filmek> filmek = filmekRepository.findAll();
        java.util.Collections.shuffle(filmek);
        return filmek.stream().limit(limit).collect(java.util.stream.Collectors.toList());
    }
}