package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Controller.Alkalmazas;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.springframework.stereotype.Component;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Termek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Vetitesek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Alkalmazas.VetitesekService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class VetitesekController {

    private final VetitesekService vetitesekService;

    @FXML private TableView<Vetitesek> tabla;
    @FXML private TableColumn<Vetitesek, String> filmOszlop;
    @FXML private TableColumn<Vetitesek, String> teremOszlop;
    @FXML private TableColumn<Vetitesek, String> datumOszlop;
    @FXML private TableColumn<Vetitesek, String> idoOszlop;

    private ObservableList<Vetitesek> vetitesekLista = FXCollections.observableArrayList();

    public VetitesekController(VetitesekService vetitesekService) {
        this.vetitesekService = vetitesekService;
    }

    @FXML
    private void initialize() {
        filmOszlop.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFilmek_id() != null ? cellData.getValue().getFilmek_id().getCim() : "")
        );
        teremOszlop.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTerem_id() != null ? cellData.getValue().getTerem_id().getNev() : "")
        );
        datumOszlop.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getKezdes_idopont() != null ? cellData.getValue().getKezdes_idopont().toLocalDate().toString() : "")
        );
        idoOszlop.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getKezdes_idopont() != null ? cellData.getValue().getKezdes_idopont().toLocalTime().toString() : "")
        );

        tabla.setItems(vetitesekLista);
        adatokBetolteseAdatbazisbol();
    }

    private void adatokBetolteseAdatbazisbol() {
        List<Vetitesek> adatok = vetitesekService.getAllVetitesek();
        vetitesekLista.setAll(adatok);
    }

    @FXML
    private void vetitesHozzaadas() {
        List<String> filmCimek = vetitesekService.getAllFilmCimek();

        TextField filmField = new TextField();
        filmField.setPromptText("Film címe");

        ContextMenu suggestionsMenu = new ContextMenu();

        filmField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.trim().isEmpty()) {
                suggestionsMenu.hide();
                return;
            }

            String kereses = newVal.toLowerCase();
            List<String> szurt = filmCimek.stream()
                    .filter(c -> c.toLowerCase().startsWith(kereses))
                    .collect(Collectors.toList());

            if (szurt.isEmpty()) {
                suggestionsMenu.hide();
            } else {
                suggestionsMenu.getItems().clear();
                for (String cim : szurt) {
                    MenuItem item = new MenuItem(cim);
                    item.setOnAction(e -> {
                        filmField.setText(cim);
                        suggestionsMenu.hide();
                    });
                    suggestionsMenu.getItems().add(item);
                }
                if (!suggestionsMenu.isShowing()) {
                    suggestionsMenu.show(filmField, javafx.geometry.Side.BOTTOM, 0, 0);
                }
            }
        });

        List<Termek> termekLista = vetitesekService.getAllTermekek();
        ComboBox<Termek> teremCombo = new ComboBox<>(FXCollections.observableArrayList(termekLista));
        teremCombo.setPromptText("Válassz termet");

        teremCombo.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Termek item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNev());
            }
        });
        teremCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Termek item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNev());
            }
        });

        DatePicker datumPicker = new DatePicker();
        datumPicker.setPromptText("ÉÉÉÉ-HH-NN");
        datumPicker.setEditable(false);

        // Múltbeli dátumok letiltása
        datumPicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #e0e0e0;");
                }
            }
        });

        ComboBox<String> idoCombo = new ComboBox<>(FXCollections.observableArrayList(
                "10:00", "13:00", "16:00", "19:00", "21:30"
        ));
        idoCombo.setPromptText("Válassz időpontot");

        GridPane racs = new GridPane();
        racs.setHgap(10);
        racs.setVgap(10);
        racs.addRow(0, new Label("Film:"), filmField);
        racs.addRow(1, new Label("Terem:"), teremCombo);
        racs.addRow(2, new Label("Dátum:"), datumPicker);
        racs.addRow(3, new Label("Időpont:"), idoCombo);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Vetítés hozzáadása");
        dialog.getDialogPane().setContent(racs);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String kivalasztottFilmCim = filmField.getText().trim();
            Termek kivalasztottTerem = teremCombo.getValue();
            String kivalasztottIdo = idoCombo.getValue();

            if (kivalasztottFilmCim.isEmpty() || kivalasztottTerem == null
                    || datumPicker.getValue() == null || kivalasztottIdo == null || kivalasztottIdo.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Töltsd ki az összes mezőt!").showAndWait();
                event.consume();
                return;
            }

            try {
                if (vetitesekService.findFilmByCim(kivalasztottFilmCim) == null) {
                    new Alert(Alert.AlertType.WARNING, "Nem található ilyen film az adatbázisban!").showAndWait();
                    event.consume();
                    return;
                }

                vetitesekService.saveVetites(kivalasztottFilmCim, kivalasztottTerem, datumPicker.getValue(), kivalasztottIdo);

            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, e.getMessage() != null ? e.getMessage() : "Hiba történt a mentés során!").showAndWait();
                event.consume();
            }
        });

        Optional<ButtonType> eredmeny = dialog.showAndWait();
        if (eredmeny.isPresent() && eredmeny.get() == ButtonType.OK) {
            adatokBetolteseAdatbazisbol();
        }
    }

    @FXML
    private void vetitesModositas() {
        Vetitesek kivalasztott = tabla.getSelectionModel().getSelectedItem();
        if (kivalasztott == null) {
            new Alert(Alert.AlertType.WARNING, "Válassz ki egy vetítést a listából a módosításhoz!").showAndWait();
            return;
        }

        List<String> filmCimek = vetitesekService.getAllFilmCimek();

        TextField filmField = new TextField(kivalasztott.getFilmek_id() != null ? kivalasztott.getFilmek_id().getCim() : "");
        filmField.setPromptText("Film címe");

        ContextMenu suggestionsMenu = new ContextMenu();

        filmField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.trim().isEmpty()) {
                suggestionsMenu.hide();
                return;
            }

            String kereses = newVal.toLowerCase();
            List<String> szurt = filmCimek.stream()
                    .filter(c -> c.toLowerCase().startsWith(kereses))
                    .collect(Collectors.toList());

            if (szurt.isEmpty()) {
                suggestionsMenu.hide();
            } else {
                suggestionsMenu.getItems().clear();
                for (String cim : szurt) {
                    MenuItem item = new MenuItem(cim);
                    item.setOnAction(e -> {
                        filmField.setText(cim);
                        suggestionsMenu.hide();
                    });
                    suggestionsMenu.getItems().add(item);
                }
                if (!suggestionsMenu.isShowing()) {
                    suggestionsMenu.show(filmField, javafx.geometry.Side.BOTTOM, 0, 0);
                }
            }
        });

        List<Termek> termekLista = vetitesekService.getAllTermekek();
        ComboBox<Termek> teremCombo = new ComboBox<>(FXCollections.observableArrayList(termekLista));
        teremCombo.setPromptText("Válassz termet");
        teremCombo.setValue(kivalasztott.getTerem_id());

        teremCombo.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Termek item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNev());
            }
        });
        teremCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Termek item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNev());
            }
        });

        DatePicker datumPicker = new DatePicker();
        datumPicker.setPromptText("ÉÉÉÉ-HH-NN");
        datumPicker.setEditable(false);

        datumPicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #e0e0e0;");
                }
            }
        });

        if (kivalasztott.getKezdes_idopont() != null) {
            datumPicker.setValue(kivalasztott.getKezdes_idopont().toLocalDate());
        }

        ComboBox<String> idoCombo = new ComboBox<>(FXCollections.observableArrayList(
                "10:00", "13:00", "16:00", "19:00", "21:30"
        ));
        idoCombo.setPromptText("Válassz időpontot");
        if (kivalasztott.getKezdes_idopont() != null) {
            idoCombo.setValue(kivalasztott.getKezdes_idopont().toLocalTime().toString());
        }

        GridPane racs = new GridPane();
        racs.setHgap(10);
        racs.setVgap(10);
        racs.addRow(0, new Label("Film:"), filmField);
        racs.addRow(1, new Label("Terem:"), teremCombo);
        racs.addRow(2, new Label("Dátum:"), datumPicker);
        racs.addRow(3, new Label("Időpont:"), idoCombo);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Vetítés módosítása");
        dialog.getDialogPane().setContent(racs);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String kivalasztottFilmCim = filmField.getText().trim();
            Termek kivalasztottTerem = teremCombo.getValue();
            String kivalasztottIdo = idoCombo.getValue();

            if (kivalasztottFilmCim.isEmpty() || kivalasztottTerem == null
                    || datumPicker.getValue() == null || kivalasztottIdo == null || kivalasztottIdo.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Töltsd ki az összes mezőt!").showAndWait();
                event.consume();
                return;
            }

            try {
                if (vetitesekService.findFilmByCim(kivalasztottFilmCim) == null) {
                    new Alert(Alert.AlertType.WARNING, "Nem található ilyen film az adatbázisban!").showAndWait();
                    event.consume();
                    return;
                }

                vetitesekService.updateVetites(kivalasztott, kivalasztottFilmCim, kivalasztottTerem, datumPicker.getValue(), kivalasztottIdo);

            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, e.getMessage() != null ? e.getMessage() : "Hiba történt a mentés során!").showAndWait();
                event.consume();
            }
        });

        Optional<ButtonType> eredmeny = dialog.showAndWait();
        if (eredmeny.isPresent() && eredmeny.get() == ButtonType.OK) {
            adatokBetolteseAdatbazisbol();
        }
    }

    @FXML
    private void vetitesEltavolitas() {
        Vetitesek kivalasztott = tabla.getSelectionModel().getSelectedItem();
        if (kivalasztott == null) {
            new Alert(Alert.AlertType.WARNING, "Válassz ki egy vetítést a listából!").showAndWait();
            return;
        }
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Törlés megerősítése");
        confirmationAlert.setHeaderText("Biztosan törölni szeretnéd a kiválasztott vetítést?");
        confirmationAlert.setContentText("Ez a művelet nem vonható vissza.");

        Optional<ButtonType> result = confirmationAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            vetitesekService.deleteVetites(kivalasztott);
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