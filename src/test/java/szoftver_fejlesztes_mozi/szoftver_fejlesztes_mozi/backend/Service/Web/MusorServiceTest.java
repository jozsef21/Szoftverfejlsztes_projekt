package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Filmek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Jegyek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Vetitesek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.JegyekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.VetitesekRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MusorServiceTest {

    @Mock
    private VetitesekRepository vetitesekRepository;

    @Mock
    private JegyekRepository jegyekRepository;

    @InjectMocks
    private MusorService musorService;

    @Test
    void testGetVetitesekByDatum() {
        LocalDate targetDate = LocalDate.of(2026, 6, 10);
        LocalDateTime dt1 = targetDate.atTime(18, 0);
        LocalDateTime dt2 = LocalDate.of(2026, 6, 11).atTime(20, 0);

        Vetitesek v1 = new Vetitesek();
        v1.setKezdes_idopont(dt1);

        Vetitesek v2 = new Vetitesek();
        v2.setKezdes_idopont(dt2);

        when(vetitesekRepository.findAll()).thenReturn(Arrays.asList(v1, v2));

        List<Vetitesek> result = musorService.getVetitesekByDatum(targetDate);

        assertEquals(1, result.size());
        assertEquals(v1, result.get(0));
        verify(vetitesekRepository, times(1)).findAll();
    }

    @Test
    void testCsoportositFilmenkent() {
        Filmek film1 = Filmek.builder().cim("Film 1").build();
        Filmek film2 = Filmek.builder().cim("Film 2").build();

        Vetitesek v1 = new Vetitesek();
        v1.setFilmek_id(film1);

        Vetitesek v2 = new Vetitesek();
        v2.setFilmek_id(film1);

        Vetitesek v3 = new Vetitesek();
        v3.setFilmek_id(film2);

        Map<Filmek, List<Vetitesek>> grouped = musorService.csoportositFilmenkent(Arrays.asList(v1, v2, v3));

        assertEquals(2, grouped.size());
        assertTrue(grouped.containsKey(film1));
        assertTrue(grouped.containsKey(film2));
        assertEquals(2, grouped.get(film1).size());
        assertEquals(1, grouped.get(film2).size());
    }

    @Test
    void testGetNapokListaWithTodayActive() {
        LocalDate today = LocalDate.now();
        List<MusorService.NapElem> napok = musorService.getNapokLista(today);

        assertEquals(7, napok.size());
        assertEquals("Ma", napok.get(0).nev());
        assertEquals(today.toString(), napok.get(0).datum());
        assertEquals("aktiv", napok.get(0).aktiv());

        for (int i = 1; i < napok.size(); i++) {
            assertEquals("", napok.get(i).aktiv());
        }
    }

    @Test
    void testGetNapokListaWithFutureActive() {
        LocalDate today = LocalDate.now();
        LocalDate targetDate = today.plusDays(2);
        List<MusorService.NapElem> napok = musorService.getNapokLista(targetDate);

        assertEquals(7, napok.size());
        assertEquals("Ma", napok.get(0).nev());
        assertEquals("", napok.get(0).aktiv());

        assertEquals("aktiv", napok.get(2).aktiv());
        assertEquals(targetDate.toString(), napok.get(2).datum());
    }

    @Test
    void testGetVetitesekByDatumTodayFiltering() {
        LocalDate today = LocalDate.now();
        LocalDateTime pastToday = today.atTime(0, 1);
        LocalDateTime futureToday = today.atTime(23, 59);
        Vetitesek vPast = new Vetitesek();
        vPast.setKezdes_idopont(pastToday);
        Vetitesek vFuture = new Vetitesek();
        vFuture.setKezdes_idopont(futureToday);
        Vetitesek vNull = new Vetitesek();
        vNull.setKezdes_idopont(null);
        when(vetitesekRepository.findAll()).thenReturn(Arrays.asList(vPast, vFuture, vNull));
        List<Vetitesek> result = musorService.getVetitesekByDatum(today);
        assertEquals(1, result.size());
        assertEquals(vFuture, result.get(0));
    }

    @Test
    void testGetNapokListaDayNameVariations() {
        LocalDate futureDate = LocalDate.now().plusDays(3);
        List<MusorService.NapElem> napok = musorService.getNapokLista(futureDate);
        assertEquals(7, napok.size());
        for (MusorService.NapElem elem : napok) {
            assertNotNull(elem.nev());
            assertNotNull(elem.datum());
        }
    }

    @Test
    void testDeleteTicketsForExpiredScreenings() {
        Vetitesek expiredScreening = new Vetitesek();
        expiredScreening.setId(10);
        expiredScreening.setKezdes_idopont(LocalDateTime.now().minusHours(2));

        Vetitesek upcomingScreening = new Vetitesek();
        upcomingScreening.setId(20);
        upcomingScreening.setKezdes_idopont(LocalDateTime.now().plusHours(2));

        Jegyek expiredTicket = Jegyek.builder().vetites(expiredScreening).build();
        Jegyek upcomingTicket = Jegyek.builder().vetites(upcomingScreening).build();

        when(vetitesekRepository.findAll()).thenReturn(Arrays.asList(expiredScreening, upcomingScreening));
        when(jegyekRepository.findAll()).thenReturn(Arrays.asList(expiredTicket, upcomingTicket));

        musorService.getVetitesekByDatum(LocalDate.now());

        verify(jegyekRepository, times(1)).deleteAll(List.of(expiredTicket));
    }
}