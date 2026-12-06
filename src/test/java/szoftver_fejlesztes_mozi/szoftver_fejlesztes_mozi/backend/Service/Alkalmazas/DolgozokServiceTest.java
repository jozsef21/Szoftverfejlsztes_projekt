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
        List<Dolgozok> mockList = Arrays.asList(
                new Dolgozok(),
                new Dolgozok()
        );
        when(dolgozokRepository.findAll()).thenReturn(mockList);
        List<Dolgozok> result = dolgozokService.getAllDolgozok();
        assertEquals(2, result.size());
        verify(dolgozokRepository, times(1)).findAll();
    }

    @Test
    void testSaveDolgozo() {
        String nev = "Kovács Anna";
        String munkakor = "Pénztáros";

        dolgozokService.saveDolgozo(nev, munkakor);

        ArgumentCaptor<Dolgozok> captor = ArgumentCaptor.forClass(Dolgozok.class);
        verify(dolgozokRepository, times(1)).save(captor.capture());

        Dolgozok savedDolgozo = captor.getValue();
        assertEquals(nev, savedDolgozo.getNev());
        assertEquals(munkakor, savedDolgozo.getMunkakor());
    }

    @Test
    void testDeleteDolgozo() {
        Dolgozok dolgozo = new Dolgozok();

        dolgozokService.deleteDolgozo(dolgozo);

        verify(dolgozokRepository, times(1)).delete(dolgozo);
    }
    @Test
    void testUpdateDolgozo() {
        Dolgozok dolgozo = new Dolgozok();
        dolgozo.setNev("Régi Név");
        dolgozo.setMunkakor("Régi Munkakör");

        String ujNev = "Nagy Béla";
        String ujMunkakor = "Gépházkezelő";

        dolgozokService.updateDolgozo(dolgozo, ujNev, ujMunkakor);

        assertEquals(ujNev, dolgozo.getNev());
        assertEquals(ujMunkakor, dolgozo.getMunkakor());
        verify(dolgozokRepository, times(1)).save(dolgozo);
    }
}