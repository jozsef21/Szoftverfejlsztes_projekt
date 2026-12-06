package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Controller.Alkalmazas;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import org.springframework.stereotype.Component;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Dolgozok;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Alkalmazas.DolgozokService;

import java.util.List;
import java.util.Optional;

@Component
public class DolgozokController {

    private final DolgozokService dolgozokService;

    @FXML private TableView<Dolgozok> tabla;
    @FXML private TableColumn<Dolgozok, String> nevOszlop;
    @FXML private TableColumn<Dolgozok, String> beosztasOszlop;

    private ObservableList<Dolgozok> dolgozokLista = FXCollections.observableArrayList();

    public DolgozokController(DolgozokService dolgozokService) {
        this.dolgozokService = dolgozokService;
    }

    @FXML
    private void initialize() {
        nevOszlop.setCellValueFactory(new PropertyValueFactory<>("nev"));
        beosztasOszlop.setCellValueFactory(new PropertyValueFactory<>("munkakor"));
        tabla.setItems(dolgozokLista);
        adatokBetolteseAdatbazisbol();
    }

    private void adatokBetolteseAdatbazisbol() {
        List<Dolgozok> adatok = dolgozokService.getAllDolgozok();
        dolgozokLista.setAll(adatok);
    }

    @FXML
    private void dolgozoHozzaadas() {
        TextField nev = new TextField();
        nev.setPromptText("Név");
        ComboBox<String> beosztasCombo = new ComboBox<>(FXCollections.observableArrayList("Pénztáros", "Jegykezelő", "Büfés","Vetítő"));
        beosztasCombo.setPromptText("Válassz munkakört");

        GridPane racs = new GridPane();
        racs.setHgap(10);
        racs.setVgap(10);
        racs.addRow(0, new Label("Név:"), nev);
        racs.addRow(1, new Label("Beosztás:"), beosztasCombo);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Dolgozó hozzáadása");
        dialog.getDialogPane().setContent(racs);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String dolgozoNev = nev.getText().trim();
            String kivasztottMunkakor = beosztasCombo.getValue();

            if (dolgozoNev.isEmpty() || kivasztottMunkakor == null || kivasztottMunkakor.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Add meg a nevet és válassz munkakört!").showAndWait();
                event.consume();
                return;
            }

            dolgozokService.saveDolgozo(dolgozoNev, kivasztottMunkakor);
        });

        Optional<ButtonType> eredmeny = dialog.showAndWait();
        if (eredmeny.isPresent() && eredmeny.get() == ButtonType.OK) {
            adatokBetolteseAdatbazisbol();
        }
    }

    @FXML
    private void dolgozoModositas() {
        Dolgozok kivalasztott = tabla.getSelectionModel().getSelectedItem();
        if (kivalasztott == null) {
            new Alert(Alert.AlertType.WARNING, "Válassz ki egy dolgozót a listából a módosításhoz!").showAndWait();
            return;
        }

        TextField nev = new TextField(kivalasztott.getNev());
        nev.setPromptText("Név");

        ComboBox<String> beosztasCombo = new ComboBox<>(FXCollections.observableArrayList("Pénztáros", "Jegykezelő", "Büfés","Vetítő"));
        beosztasCombo.setValue(kivalasztott.getMunkakor());

        GridPane racs = new GridPane();
        racs.setHgap(10);
        racs.setVgap(10);
        racs.addRow(0, new Label("Név:"), nev);
        racs.addRow(1, new Label("Beosztás:"), beosztasCombo);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Dolgozó módosítása");
        dialog.getDialogPane().setContent(racs);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String dolgozoNev = nev.getText().trim();
            String kivasztottMunkakor = beosztasCombo.getValue();

            if (dolgozoNev.isEmpty() || kivasztottMunkakor == null || kivasztottMunkakor.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Add meg a nevet és válassz munkakört!").showAndWait();
                event.consume();
                return;
            }

            dolgozokService.updateDolgozo(kivalasztott, dolgozoNev, kivasztottMunkakor);
        });

        Optional<ButtonType> eredmeny = dialog.showAndWait();
        if (eredmeny.isPresent() && eredmeny.get() == ButtonType.OK) {
            adatokBetolteseAdatbazisbol();
        }
    }

    @FXML
    private void dolgozoEltavolitas() {
        Dolgozok kivalasztott = tabla.getSelectionModel().getSelectedItem();
        if (kivalasztott == null) {
            new Alert(Alert.AlertType.WARNING, "Válassz ki egy dolgozót a listából!").showAndWait();
            return;
        }

        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Törlés megerősítése");
        confirmationAlert.setHeaderText("Biztosan törölni szeretnéd a dolgozót: " + kivalasztott.getNev() + "?");
        confirmationAlert.setContentText("Ez a művelet nem vonható vissza.");

        Optional<ButtonType> result = confirmationAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            dolgozokService.deleteDolgozo(kivalasztott);
            adatokBetolteseAdatbazisbol();
        }
    }

    @FXML
    private void vissza() {
        Navigator.goTo("Kezdolap.fxml", tabla);
    }

    @FXML
    private void kijelentkezes() {
        Navigator.goTo("Bejelentkezes.fxml", tabla);
    }
}