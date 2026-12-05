package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Alkalmazas.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.springframework.stereotype.Component;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Alkalmazas.BejelentkezesService;


@Component
public class BejelentkezesController {

    private final BejelentkezesService azonService;

    @FXML private TextField felhasznaloMezo;
    @FXML private PasswordField jelszoMezo;
    @FXML private Label hibaCimke;

    public BejelentkezesController(BejelentkezesService authService) {
        this.azonService = authService;
    }

    @FXML
    private void belepes() {
        String megadottUser = felhasznaloMezo.getText();
        String megadottJelszo = jelszoMezo.getText();

        if (azonService.azonositas(megadottUser, megadottJelszo)) {
            Navigator.goTo("Kezdolap.fxml", felhasznaloMezo);
        } else {
            hibaCimke.setText("Hibás felhasználónév vagy jelszó!");
        }
    }
}