package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Controller.Alkalmazas;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import org.springframework.stereotype.Component;

@Component
public class KezdolapController {

    @FXML private Button dolgozokGomb;

    @FXML
    private void dolgozok() {
        Navigator.goTo("Dolgozok.fxml", dolgozokGomb);
    }

    @FXML
    private void vetitesek() {
        Navigator.goTo("Vetitesek.fxml", dolgozokGomb);
    }

    @FXML
    private void filmek() {
        Navigator.goTo("Filmek.fxml", dolgozokGomb);
    }

    @FXML
    private void kijelentkezes() {
        Navigator.goTo("Bejelentkezes.fxml", dolgozokGomb);
    }
}