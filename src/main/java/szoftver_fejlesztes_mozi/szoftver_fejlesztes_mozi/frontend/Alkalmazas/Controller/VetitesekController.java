package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Alkalmazas.Controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import org.springframework.stereotype.Component;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Filmek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Termek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Vetitesek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.FilmekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.TermekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.VetitesekRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class VetitesekController {

    private final VetitesekRepository vetitesekRepository;
    private final FilmekRepository filmekRepository;
    private final TermekRepository termekRepository;
    @FXML private TableView<Vetitesek> tabla;
    @FXML private TableColumn<Vetitesek, String> filmOszlop;
    @FXML private TableColumn<Vetitesek, String> teremOszlop;
    @FXML private TableColumn<Vetitesek, String> datumOszlop;
    @FXML private TableColumn<Vetitesek, String> idoOszlop;

    private ObservableList<Vetitesek> vetitesekLista = FXCollections.observableArrayList();


    public VetitesekController(VetitesekRepository vetitesekRepository, FilmekRepository filmekRepository, TermekRepository termekRepository) {
        this.vetitesekRepository = vetitesekRepository;
        this.filmekRepository = filmekRepository;
        this.termekRepository = termekRepository;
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
        List<Vetitesek> adatok = vetitesekRepository.findAll();
        vetitesekLista.setAll(adatok);
    }
    @FXML
    private void vetitesHozzaadas() {
        // 1. Filmek listája az ajánlóhoz (startsWith szűréssel)
        List<String> filmCimek = filmekRepository.findAll().stream()
                .map(Filmek::getCim)
                .collect(Collectors.toList());

        TextField filmField = new TextField();
        filmField.setPromptText("Film címe (kezdd el írni...)");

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

        // 2. Terem ComboBox az adatbázisból betöltött termekkel
        List<Termek> termekLista = termekRepository.findAll();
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

        // 3. Dátum mező
        DatePicker datumPicker = new DatePicker();
        datumPicker.setPromptText("ÉÉÉÉ-HH-NN");

        // 4. Időpont ComboBox fix lehetőségekkel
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

        Optional<ButtonType> eredmeny = dialog.showAndWait();
        if (eredmeny.isPresent() && eredmeny.get() == ButtonType.OK) {
            String kivalasztottFilmCim = filmField.getText().trim();
            Termek kivalasztottTerem = teremCombo.getValue();
            String kivalasztottIdo = idoCombo.getValue();

            if (kivalasztottFilmCim.isEmpty() || kivalasztottTerem == null
                    || datumPicker.getValue() == null || kivalasztottIdo == null || kivalasztottIdo.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Töltsd ki az összes mezőt!").showAndWait();
                return;
            }

            try {
                Filmek filmEntity = filmekRepository.findById(kivalasztottFilmCim).orElse(null);
                if (filmEntity == null) {
                    new Alert(Alert.AlertType.WARNING, "Nem található ilyen film az adatbázisban!").showAndWait();
                    return;
                }

                // Dátum és idő összefűzése a 'T' betűvel
                String teljesIdopontStr = datumPicker.getValue().toString() + "T" + kivalasztottIdo;
                LocalDateTime parsedDateTime = LocalDateTime.parse(teljesIdopontStr);

                // Alapár meghatározása: VIP terem esetén 5000, egyébként 3000
                int alapAr = (kivalasztottTerem.getNev() != null && kivalasztottTerem.getNev().toLowerCase().contains("vip")) ? 5000 : 3000;

                Vetitesek uj = Vetitesek.builder()
                        .filmek_id(filmEntity)
                        .terem_id(kivalasztottTerem)
                        .Kezdes_idopont(parsedDateTime)
                        .alapar(alapAr)
                        .build();

                vetitesekRepository.save(uj);
                adatokBetolteseAdatbazisbol();

            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Hibás dátum vagy idő formátum!").showAndWait();
            }
        }
    }

    @FXML
    private void vetitesEltavolitas() {
        Vetitesek kivalasztott = tabla.getSelectionModel().getSelectedItem();
        if (kivalasztott == null) {
            new Alert(Alert.AlertType.WARNING, "Válassz ki egy vetítést a listából!").showAndWait();
            return;
        }
        vetitesekRepository.delete(kivalasztott);
        adatokBetolteseAdatbazisbol();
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