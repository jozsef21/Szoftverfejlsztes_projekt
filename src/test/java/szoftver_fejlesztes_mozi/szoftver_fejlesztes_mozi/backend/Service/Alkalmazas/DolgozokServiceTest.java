package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Alkalmazas;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Dolgozok;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.DolgozokRepository;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DolgozokServiceTest {

    @Mock
    private DolgozokRepository dolgozokRepository;

    @InjectMocks
    private DolgozokService dolgozokService;

    @Test
    void testGetAllDolgozok() {
        // Given (Adott): Előkészítjük a mock adatokat
        List<Dolgozok> mockList = Arrays.asList(
                new Dolgozok(),
                new Dolgozok()
        );
        when(dolgozokRepository.findAll()).thenReturn(mockList);

        // When (Amikor): Meghívjuk a tesztelt metódust
        List<Dolgozok> result = dolgozokService.getAllDolgozok();

        // Then (Akkor): Ellenőrizzük az eredményt és a hívások számát
        assertEquals(2, result.size());
        verify(dolgozokRepository, times(1)).findAll();
    }

    @Test
    void testSaveDolgozo() {
        // Given
        String nev = "Kovács Anna";
        String munkakor = "Pénztáros";

        // When
        dolgozokService.saveDolgozo(nev, munkakor);

        // Then: Ellenőrizzük, hogy a repository save metódusa a megfelelő adatokkal futott-e le
        ArgumentCaptor<Dolgozok> captor = ArgumentCaptor.forClass(Dolgozok.class);
        verify(dolgozokRepository, times(1)).save(captor.capture());

        Dolgozok savedDolgozo = captor.getValue();
        assertEquals(nev, savedDolgozo.getNev());
        assertEquals(munkakor, savedDolgozo.getMunkakor());
    }

    @Test
    void testDeleteDolgozo() {
        // Given
        Dolgozok dolgozo = new Dolgozok();

        // When
        dolgozokService.deleteDolgozo(dolgozo);

        // Then: Ellenőrizzük, hogy meghívódott-e a delete
        verify(dolgozokRepository, times(1)).delete(dolgozo);
    }
}