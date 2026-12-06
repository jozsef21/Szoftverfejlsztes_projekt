package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.*;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.JegyekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.KedvezmenyekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.VetitesekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Controller.Web.HelyfoglalasRequest;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JegyServiceTest {

    @Mock
    private VetitesekRepository vetitesekRepository;

    @Mock
    private KedvezmenyekRepository kedvezmenyekRepository;

    @Mock
    private JegyekRepository jegyekRepository;

    @InjectMocks
    private JegyService jegyService;

    @Test
    void testFindVetitesByIdFound() {
        Integer id = 1;
        Vetitesek vetites = new Vetitesek();
        when(vetitesekRepository.findById(id)).thenReturn(Optional.of(vetites));

        Vetitesek result = jegyService.findVetitesById(id);

        assertNotNull(result);
        verify(vetitesekRepository, times(1)).findById(id);
    }

    @Test
    void testFindVetitesByIdNotFound() {
        Integer id = 1;
        when(vetitesekRepository.findById(id)).thenReturn(Optional.empty());

        Vetitesek result = jegyService.findVetitesById(id);

        assertNull(result);
        verify(vetitesekRepository, times(1)).findById(id);
    }

    @Test
    void testGetFoglaltHelyekMap() {
        Vetitesek vetites = new Vetitesek();
        Jegyek jegy = Jegyek.builder().sorszam(2).oszlopszam(5).build();
        when(jegyekRepository.findByVetites(vetites)).thenReturn(List.of(jegy));

        List result = jegyService.getFoglaltHelyekMap(vetites);

        assertEquals(1, result.size());
        Map<String, Integer> hely = (Map<String, Integer>) result.get(0);
        assertEquals(2, hely.get("sor"));
        assertEquals(5, hely.get("oszlop"));
        verify(jegyekRepository, times(1)).findByVetites(vetites);
    }

    @Test
    void testGetKedvezmenySzazalekFound() {
        String tipus = "Diák";
        Kedvezmenyek kedv = Kedvezmenyek.builder().szazalek(20).build();
        when(kedvezmenyekRepository.findById(tipus)).thenReturn(Optional.of(kedv));

        int szazalek = jegyService.getKedvezmenySzazalek(tipus);

        assertEquals(20, szazalek);
    }

    @Test
    void testGetKedvezmenySzazalekNullSzazalek() {
        String tipus = "Nyugdíjas";
        Kedvezmenyek kedv = Kedvezmenyek.builder().szazalek(null).build();
        when(kedvezmenyekRepository.findById(tipus)).thenReturn(Optional.of(kedv));

        int szazalek = jegyService.getKedvezmenySzazalek(tipus);

        assertEquals(0, szazalek);
    }

    @Test
    void testGetKedvezmenySzazalekNotFound() {
        String tipus = "Ismeretlen";
        when(kedvezmenyekRepository.findById(tipus)).thenReturn(Optional.empty());

        int szazalek = jegyService.getKedvezmenySzazalek(tipus);

        assertEquals(0, szazalek);
    }

    @Test
    void testHelyfoglalasMenteseVetitesNotFound() {
        HelyfoglalasRequest request = new HelyfoglalasRequest();
        request.setVetitesId(99);
        when(vetitesekRepository.findById(99)).thenReturn(Optional.empty());

        boolean result = jegyService.helyfoglalasMentese(request, new Felhasznalok());

        assertFalse(result);
        verify(jegyekRepository, never()).saveAll(any());
    }

    @Test
    void testHelyfoglalasMenteseSuccessWithDiscounts() {
        Integer vetitesId = 1;
        Termek terem = Termek.builder().alapar(2000).build();
        Vetitesek vetites = Vetitesek.builder().terem_id(terem).build();

        when(vetitesekRepository.findById(vetitesId)).thenReturn(Optional.of(vetites));

        Kedvezmenyek diak = Kedvezmenyek.builder().szazalek(10).build();
        Kedvezmenyek nyugdijas = Kedvezmenyek.builder().szazalek(null).build();
        Kedvezmenyek gyerek = Kedvezmenyek.builder().szazalek(20).build();
        Kedvezmenyek nincs = Kedvezmenyek.builder().szazalek(0).build();

        when(kedvezmenyekRepository.findById("Diák")).thenReturn(Optional.of(diak));
        when(kedvezmenyekRepository.findById("Nyugdíjas")).thenReturn(Optional.of(nyugdijas));
        when(kedvezmenyekRepository.findById("Gyerek")).thenReturn(Optional.of(gyerek));
        when(kedvezmenyekRepository.findById("Nincs")).thenReturn(Optional.of(nincs));

        HelyfoglalasRequest.HelyDto hely1 = new HelyfoglalasRequest.HelyDto();
        hely1.setSor(1);
        hely1.setOszlop(1);

        HelyfoglalasRequest.HelyDto hely2 = new HelyfoglalasRequest.HelyDto();
        hely2.setSor(1);
        hely2.setOszlop(2);

        HelyfoglalasRequest.HelyDto hely3 = new HelyfoglalasRequest.HelyDto();
        hely3.setSor(1);
        hely3.setOszlop(3);

        HelyfoglalasRequest.HelyDto hely4 = new HelyfoglalasRequest.HelyDto();
        hely4.setSor(1);
        hely4.setOszlop(4);

        HelyfoglalasRequest request = new HelyfoglalasRequest();
        request.setVetitesId(vetitesId);
        request.setDiakDb(1);
        request.setNyugdijasDb(1);
        request.setGyerekDb(1);
        request.setHelyek(Arrays.asList(hely1, hely2, hely3, hely4));

        Felhasznalok felhasznalo = new Felhasznalok();

        boolean success = jegyService.helyfoglalasMentese(request, felhasznalo);

        assertTrue(success);

        ArgumentCaptor<List<Jegyek>> captor = ArgumentCaptor.forClass((Class) List.class);
        verify(jegyekRepository, times(1)).saveAll(captor.capture());

        List<Jegyek> savedJegyek = captor.getValue();
        assertEquals(4, savedJegyek.size());
        assertEquals(1800, savedJegyek.get(0).getVeglegesAr());
        assertEquals(2000, savedJegyek.get(1).getVeglegesAr());
        assertEquals(1600, savedJegyek.get(2).getVeglegesAr());
        assertEquals(2000, savedJegyek.get(3).getVeglegesAr());
    }
    @Test
    void testHelyfoglalasMenteseOnlyNyugdijasAndGyerek() {
        Integer vetitesId = 1;
        Termek terem = Termek.builder().alapar(3000).build();
        Vetitesek vetites = Vetitesek.builder().terem_id(terem).build();

        when(vetitesekRepository.findById(vetitesId)).thenReturn(Optional.of(vetites));

        Kedvezmenyek nyugdijas = Kedvezmenyek.builder().szazalek(30).build();
        Kedvezmenyek gyerek = Kedvezmenyek.builder().szazalek(50).build();

        // Mind a 4-et be kell stubbolni a szigorú mockito ellenőrzés miatt!
        when(kedvezmenyekRepository.findById("Diák")).thenReturn(Optional.empty());
        when(kedvezmenyekRepository.findById("Nyugdíjas")).thenReturn(Optional.of(nyugdijas));
        when(kedvezmenyekRepository.findById("Gyerek")).thenReturn(Optional.of(gyerek));
        when(kedvezmenyekRepository.findById("Nincs")).thenReturn(Optional.empty());

        HelyfoglalasRequest.HelyDto hely1 = new HelyfoglalasRequest.HelyDto();
        hely1.setSor(1);
        hely1.setOszlop(1);

        HelyfoglalasRequest.HelyDto hely2 = new HelyfoglalasRequest.HelyDto();
        hely2.setSor(1);
        hely2.setOszlop(2);

        HelyfoglalasRequest request = new HelyfoglalasRequest();
        request.setVetitesId(vetitesId);
        request.setNyugdijasDb(1);
        request.setGyerekDb(1);
        request.setHelyek(Arrays.asList(hely1, hely2));

        Felhasznalok felhasznalo = new Felhasznalok();

        boolean success = jegyService.helyfoglalasMentese(request, felhasznalo);

        assertTrue(success);

        ArgumentCaptor<List<Jegyek>> captor = ArgumentCaptor.forClass((Class) List.class);
        verify(jegyekRepository, times(1)).saveAll(captor.capture());

        List<Jegyek> savedJegyek = captor.getValue();
        assertEquals(2, savedJegyek.size());
        assertEquals(2100, savedJegyek.get(0).getVeglegesAr());
        assertEquals(1500, savedJegyek.get(1).getVeglegesAr());
    }

    @Test
    void testHelyfoglalasMenteseOnlyNincsKedvezmeny() {
        Integer vetitesId = 1;
        Termek terem = Termek.builder().alapar(2500).build();
        Vetitesek vetites = Vetitesek.builder().terem_id(terem).build();

        when(vetitesekRepository.findById(vetitesId)).thenReturn(Optional.of(vetites));

        Kedvezmenyek nincs = Kedvezmenyek.builder().szazalek(0).build();

        // Mind a 4-et be kell stubbolni itt is!
        when(kedvezmenyekRepository.findById("Diák")).thenReturn(Optional.empty());
        when(kedvezmenyekRepository.findById("Nyugdíjas")).thenReturn(Optional.empty());
        when(kedvezmenyekRepository.findById("Gyerek")).thenReturn(Optional.empty());
        when(kedvezmenyekRepository.findById("Nincs")).thenReturn(Optional.of(nincs));

        HelyfoglalasRequest.HelyDto hely1 = new HelyfoglalasRequest.HelyDto();
        hely1.setSor(2);
        hely1.setOszlop(3);

        HelyfoglalasRequest request = new HelyfoglalasRequest();
        request.setVetitesId(vetitesId);
        request.setHelyek(List.of(hely1));

        boolean success = jegyService.helyfoglalasMentese(request, new Felhasznalok());

        assertTrue(success);

        ArgumentCaptor<List<Jegyek>> captor = ArgumentCaptor.forClass((Class) List.class);
        verify(jegyekRepository, times(1)).saveAll(captor.capture());

        List<Jegyek> savedJegyek = captor.getValue();
        assertEquals(1, savedJegyek.size());
        assertEquals(2500, savedJegyek.get(0).getVeglegesAr());
    }
}
