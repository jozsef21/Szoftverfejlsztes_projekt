package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Alkalmazas;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Filmek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Termek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Vetitesek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.FilmekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.TermekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.VetitesekRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VetitesekServiceTest {

    @Mock
    private VetitesekRepository vetitesekRepository;

    @Mock
    private FilmekRepository filmekRepository;

    @Mock
    private TermekRepository termekRepository;

    @InjectMocks
    private VetitesekService vetitesekService;

    @Test
    void testGetAllVetitesek() {
        List<Vetitesek> mockList = Arrays.asList(new Vetitesek(), new Vetitesek());
        when(vetitesekRepository.findAll()).thenReturn(mockList);

        List<Vetitesek> result = vetitesekService.getAllVetitesek();

        assertEquals(2, result.size());
        verify(vetitesekRepository, times(1)).findAll();
    }

    @Test
    void testGetAllFilmCimek() {
        List<Filmek> mockFilmek = Arrays.asList(
                Filmek.builder().cim("Avatar").build(),
                Filmek.builder().cim("Titanic").build()
        );
        when(filmekRepository.findAll()).thenReturn(mockFilmek);

        List<String> cimek = vetitesekService.getAllFilmCimek();

        assertEquals(2, cimek.size());
        assertTrue(cimek.contains("Avatar"));
        assertTrue(cimek.contains("Titanic"));
        verify(filmekRepository, times(1)).findAll();
    }

    @Test
    void testGetAllTermekek() {
        List<Termek> mockTermekek = Arrays.asList(new Termek(), new Termek());
        when(termekRepository.findAll()).thenReturn(mockTermekek);

        List<Termek> result = vetitesekService.getAllTermekek();

        assertEquals(2, result.size());
        verify(termekRepository, times(1)).findAll();
    }

    @Test
    void testFindFilmByCimFound() {
        String cim = "Eredet";
        Filmek mockFilm = Filmek.builder().cim(cim).build();
        when(filmekRepository.findById(cim)).thenReturn(Optional.of(mockFilm));

        Filmek result = vetitesekService.findFilmByCim(cim);

        assertNotNull(result);
        assertEquals(cim, result.getCim());
        verify(filmekRepository, times(1)).findById(cim);
    }

    @Test
    void testFindFilmByCimNotFound() {
        String cim = "NemLetezoFilm";
        when(filmekRepository.findById(cim)).thenReturn(Optional.empty());

        Filmek result = vetitesekService.findFilmByCim(cim);

        assertNull(result);
        verify(filmekRepository, times(1)).findById(cim);
    }

    @Test
    void testSaveVetitesSuccess() {
        String filmCim = "Matrix";
        Filmek mockFilm = Filmek.builder().cim(filmCim).build();
        Termek mockTermek = new Termek();
        LocalDate datum = LocalDate.of(2026, 6, 10);
        String ido = "18:30:00";

        when(filmekRepository.findById(filmCim)).thenReturn(Optional.of(mockFilm));

        vetitesekService.saveVetites(filmCim, mockTermek, datum, ido);

        ArgumentCaptor<Vetitesek> captor = ArgumentCaptor.forClass(Vetitesek.class);
        verify(vetitesekRepository, times(1)).save(captor.capture());

        Vetitesek saved = captor.getValue();
        assertEquals(mockFilm, saved.getFilmek_id());
        assertEquals(mockTermek, saved.getTerem_id());
        assertEquals(LocalDateTime.of(2026, 6, 10, 18, 30, 0), saved.getKezdes_idopont());
    }

    @Test
    void testSaveVetitesFilmNotFoundThrowsException() {
        String filmCim = "RosszFilm";
        Termek mockTermek = new Termek();
        LocalDate datum = LocalDate.of(2026, 6, 10);
        String ido = "18:30:00";

        when(filmekRepository.findById(filmCim)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            vetitesekService.saveVetites(filmCim, mockTermek, datum, ido);
        });

        assertEquals("Nem található ilyen film az adatbázisban!", exception.getMessage());

        // Itt a javított sor:
        verify(vetitesekRepository, never()).save(any());
    }

    @Test
    void testDeleteVetites() {
        Vetitesek vetites = new Vetitesek();
        vetitesekService.deleteVetites(vetites);

        verify(vetitesekRepository, times(1)).delete(vetites);
    }

    @Test
    void testSaveVetitesRoomConflictThrowsException() {
        String filmCim = "Matrix";
        Filmek mockFilm = Filmek.builder().cim(filmCim).build();
        Termek mockTermek = new Termek();
        mockTermek.setID(1);
        LocalDate datum = LocalDate.of(2026, 6, 10);
        String ido = "18:30:00";
        LocalDateTime parsedDateTime = LocalDateTime.of(2026, 6, 10, 18, 30, 0);
        when(filmekRepository.findById(filmCim)).thenReturn(Optional.of(mockFilm));
        Vetitesek existingVetites = Vetitesek.builder()
                .id(1)
                .terem_id(mockTermek)
                .Kezdes_idopont(parsedDateTime)
                .build();
        when(vetitesekRepository.findAll()).thenReturn(Arrays.asList(existingVetites));
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            vetitesekService.saveVetites(filmCim, mockTermek, datum, ido);
        });
        assertEquals("Ebben a teremben ebben az időpontban már van egy másik vetítés!", exception.getMessage());
        verify(vetitesekRepository, never()).save(any());
    }

    @Test
    void testUpdateVetitesSuccess() {
        Vetitesek existingVetites = Vetitesek.builder()
                .id(1)
                .build();
        String filmCim = "Avatar";
        Filmek mockFilm = Filmek.builder().cim(filmCim).build();
        Termek mockTermek = new Termek();
        mockTermek.setID(2);
        LocalDate datum = LocalDate.of(2026, 7, 15);
        String ido = "20:00:00";
        when(filmekRepository.findById(filmCim)).thenReturn(Optional.of(mockFilm));
        when(vetitesekRepository.findAll()).thenReturn(List.of()); // Nincs ütközés
        vetitesekService.updateVetites(existingVetites, filmCim, mockTermek, datum, ido);
        assertEquals(mockFilm, existingVetites.getFilmek_id());
        assertEquals(mockTermek, existingVetites.getTerem_id());
        assertEquals(LocalDateTime.of(2026, 7, 15, 20, 0, 0), existingVetites.getKezdes_idopont());
        verify(vetitesekRepository, times(1)).save(existingVetites);
    }

    @Test
    void testUpdateVetitesFilmNotFoundThrowsException() {
        Vetitesek existingVetites = Vetitesek.builder().id(1).build();
        String filmCim = "NemLetezoFilm";
        Termek mockTermek = new Termek();
        LocalDate datum = LocalDate.of(2026, 7, 15);
        String ido = "20:00:00";
        when(filmekRepository.findById(filmCim)).thenReturn(Optional.empty());
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            vetitesekService.updateVetites(existingVetites, filmCim, mockTermek, datum, ido);
        });
        assertEquals("Nem található ilyen film az adatbázisban!", exception.getMessage());
        verify(vetitesekRepository, never()).save(any());
    }

    @Test
    void testUpdateVetitesRoomConflictThrowsException() {
        Vetitesek existingVetites = Vetitesek.builder()
                .id(1)
                .build();
        String filmCim = "Matrix";
        Filmek mockFilm = Filmek.builder().cim(filmCim).build();
        Termek mockTermek = new Termek();
        mockTermek.setID(1);
        LocalDate datum = LocalDate.of(2026, 6, 10);
        String ido = "18:30:00";
        LocalDateTime parsedDateTime = LocalDateTime.of(2026, 6, 10, 18, 30, 0);

        when(filmekRepository.findById(filmCim)).thenReturn(Optional.of(mockFilm));
        Vetitesek conflictingVetites = Vetitesek.builder()
                .id(2)
                .terem_id(mockTermek)
                .Kezdes_idopont(parsedDateTime)
                .build();
        when(vetitesekRepository.findAll()).thenReturn(Arrays.asList(conflictingVetites));
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            vetitesekService.updateVetites(existingVetites, filmCim, mockTermek, datum, ido);
        });
        assertEquals("Ebben a teremben ebben az időpontban már van egy másik vetítés!", exception.getMessage());
        verify(vetitesekRepository, never()).save(any());
    }
}