package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Alkalmazas;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BejelentkezesServiceTest {

    private BejelentkezesService bejelentkezesService;

    @BeforeEach
    void setUp() {
        bejelentkezesService = new BejelentkezesService();
    }

    @Test
    void testAzonositasSikeres() {
        boolean eredmeny = bejelentkezesService.azonositas("manager", "jelszo");
        assertTrue(eredmeny, "A helyes adatokkal a belépésnek sikeresnek kell lennie!");
    }

    @Test
    void testAzonositasHibasFelhasznalo() {
        boolean eredmeny = bejelentkezesService.azonositas("rosszUser", "jelszo");
        assertFalse(eredmeny, "Hibás felhasználónévvel a belépésnek sikertelennek kell lennie!");
    }

    @Test
    void testAzonositasHibasJelszo() {
        boolean eredmeny = bejelentkezesService.azonositas("manager", "rosszJelszo");
        assertFalse(eredmeny, "Hibás jelszóval a belépésnek sikertelennek kell lennie!");
    }

    @Test
    void testAzonositasMindenHibas() {
        boolean eredmeny = bejelentkezesService.azonositas("rosszUser", "rosszJelszo");
        assertFalse(eredmeny, "Minden adat hibája esetén a belépésnek sikertelennek kell lennie!");
    }

    @Test
    void testAzonositasNullErtekekkel() {
        boolean eredmeny = bejelentkezesService.azonositas(null, null);
        assertFalse(eredmeny, "Null értékek esetén a belépésnek sikertelennek kell lennie!");
    }
}