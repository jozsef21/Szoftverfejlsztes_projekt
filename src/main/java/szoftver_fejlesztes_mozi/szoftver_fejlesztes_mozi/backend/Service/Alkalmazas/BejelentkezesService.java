package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Alkalmazas;

import org.springframework.stereotype.Service;

@Service
public class BejelentkezesService {
    private static final String FELHASZNALO = "manager";
    private static final String JELSZO = "jelszo";

    public boolean azonositas(String username, String password) {
        return FELHASZNALO.equals(username) && JELSZO.equals(password);
    }
}
