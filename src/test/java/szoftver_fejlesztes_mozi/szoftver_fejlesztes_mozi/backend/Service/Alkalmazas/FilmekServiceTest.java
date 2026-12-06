package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Alkalmazas;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Filmek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.FilmekRepository;

import java.time.Year;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FilmekServiceTest {

    @Mock
    private FilmekRepository filmekRepository;

    @InjectMocks
    private FilmekService filmekService;

    @Test
    void testGetAllFilmek() {
        List<Filmek> mockFilmekList = Arrays.asList(new Filmek(), new Filmek());
        when(filmekRepository.findAll()).thenReturn(mockFilmekList);

        List<Filmek> result = filmekService.getAllFilmek();

        assertEquals(2, result.size());
        verify(filmekRepository, times(1)).findAll();
    }

    @Test
    void testExistsByCim() {
        String cim = "Eredet";
        when(filmekRepository.existsById(cim)).thenReturn(true);

        boolean exists = filmekService.existsByCim(cim);

        assertTrue(exists);
        verify(filmekRepository, times(1)).existsById(cim);
    }

    @Test
    void testIsYearValidValid() {
        int currentYear = Year.now().getValue();
        assertTrue(filmekService.isYearValid(1900));
        assertTrue(filmekService.isYearValid(currentYear));
        assertTrue(filmekService.isYearValid(2000));
    }

    @Test
    void testIsYearValidInvalid() {
        int currentYear = Year.now().getValue();
        assertFalse(filmekService.isYearValid(1899));
        assertFalse(filmekService.isYearValid(currentYear + 1));
    }

    @Test
    void testSaveFilm() {
        String cim = "A Gyuru Ur";
        String rendezo = "Peter Jackson";
        int kiadasEv = 2001;
        String mufaj = "Fantasy";

        filmekService.saveFilm(cim, rendezo, kiadasEv, mufaj);

        ArgumentCaptor<Filmek> captor = ArgumentCaptor.forClass(Filmek.class);
        verify(filmekRepository, times(1)).save(captor.capture());

        Filmek saved = captor.getValue();
        assertEquals(cim, saved.getCim());
        assertEquals(rendezo, saved.getRendezo());
        assertEquals(kiadasEv, saved.getKiadas_ev());
        assertEquals(mufaj, saved.getMufaj());
        assertEquals("/images/plakat/A_Gyuru_Ur.jpg", saved.getPlakat());
    }

    @Test
    void testDeleteFilm() {
        Filmek film = new Filmek();
        filmekService.deleteFilm(film);

        verify(filmekRepository, times(1)).delete(film);
    }

    @Test
    void testGetRandomFilmek() {
        List<Filmek> mockList = Arrays.asList(
                Filmek.builder().cim("Film 1").build(),
                Filmek.builder().cim("Film 2").build(),
                Filmek.builder().cim("Film 3").build()
        );
        when(filmekRepository.findAll()).thenReturn(mockList);

        List<Filmek> randomList = filmekService.getRandomFilmek(2);

        assertEquals(2, randomList.size());
        verify(filmekRepository, times(1)).findAll();
    }

    @Test
    void testUpdateFilm() {
        Filmek film = new Filmek();
        film.setCim("Régi Cím");
        film.setRendezo("Régi Rendező");
        film.setKiadas_ev(1995);
        film.setMufaj("Dráma");

        String ujCim = "Új Cím";
        String ujRendezo = "Új Rendező";
        int ujEv = 2023;
        String ujMufaj = "Sci-Fi";

        filmekService.updateFilm(film, ujCim, ujRendezo, ujEv, ujMufaj);
        assertEquals(ujCim, film.getCim());
        assertEquals(ujRendezo, film.getRendezo());
        assertEquals(ujEv, film.getKiadas_ev());
        assertEquals(ujMufaj, film.getMufaj());
        assertEquals("/images/plakat/Új_Cím.jpg", film.getPlakat());
        verify(filmekRepository, times(1)).save(film);
    }
}