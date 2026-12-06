package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Controller.Alkalmazas;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import org.springframework.stereotype.Component;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Filmek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Alkalmazas.FilmekService;

import java.util.List;
import java.util.Optional;

@Component
public class FilmekController {

    private final FilmekService filmekService;

    @FXML private TableView<Filmek> tabla;
    @FXML private TableColumn<Filmek, String> cimOszlop;
    @FXML private TableColumn<Filmek, String> rendezoOszlop;
    @FXML private TableColumn<Filmek, Integer> evOszlop;
    @FXML private TableColumn<Filmek, String> mufajOszlop;

    private ObservableList<Filmek> filmekLista = FXCollections.observableArrayList();

    public FilmekController(FilmekService filmekService) {
        this.filmekService = filmekService;
    }

    @FXML
    private void initialize() {
        cimOszlop.setCellValueFactory(new PropertyValueFactory<>("cim"));
        rendezoOszlop.setCellValueFactory(new PropertyValueFactory<>("rendezo"));
        evOszlop.setCellValueFactory(new PropertyValueFactory<>("kiadas_ev"));
        mufajOszlop.setCellValueFactory(new PropertyValueFactory<>("mufaj"));
        tabla.setItems(filmekLista);
        adatokBetolteseAdatbazisbol();
    }

    private void adatokBetolteseAdatbazisbol() {
        List<Filmek> adatok = filmekService.getAllFilmek();
        filmekLista.setAll(adatok);
    }

    @FXML
    private void filmHozzaadas() {
        TextField cim = new TextField();
        cim.setPromptText("Cím");
        TextField rendezo = new TextField();
        rendezo.setPromptText("Rendező(k)");
        TextField ev = new TextField();
        ev.setPromptText("Kiadás éve (pl. 2024)");
        ev.setTextFormatter(new TextFormatter<>(change -> {
            String ujszoveg = change.getControlNewText();
            if (ujszoveg.matches("\\d{0,4}")) {
                return change;
            }
            return null;
        }));
        TextField mufaj = new TextField();
        mufaj.setPromptText("Műfaj(ok)");

        GridPane racs = new GridPane();
        racs.setHgap(10);
        racs.setVgap(10);
        racs.addRow(0, new Label("Cím:"), cim);
        racs.addRow(1, new Label("Rendező:"), rendezo);
        racs.addRow(2, new Label("Kiadás éve:"), ev);
        racs.addRow(3, new Label("Műfaj:"), mufaj);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Film hozzáadása");
        dialog.getDialogPane().setContent(racs);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String filmCim = cim.getText().trim();
            String rendezoSzoveg = rendezo.getText().trim();
            String evSzoveg = ev.getText().trim();
            String mufajSzoveg = mufaj.getText().trim();

            if (filmCim.isEmpty() || rendezoSzoveg.isEmpty() || evSzoveg.isEmpty() || mufajSzoveg.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Töltsd ki az összes mezőt!").showAndWait();
                event.consume();
                return;
            }

            int evSzam;
            try {
                evSzam = Integer.parseInt(evSzoveg);
            } catch (NumberFormatException e) {
                new Alert(Alert.AlertType.WARNING, "A kiadás éve szám legyen!").showAndWait();
                event.consume();
                return;
            }

            if (!filmekService.isYearValid(evSzam)) {
                int maxYear = java.time.Year.now().getValue();
                new Alert(Alert.AlertType.WARNING, "Kérlek, adj meg egy valós évszámot 1900 és " + maxYear + " között!").showAndWait();
                event.consume();
                return;
            }

            if (filmekService.existsByCim(filmCim)) {
                new Alert(Alert.AlertType.WARNING, "Ilyen című film már létezik!").showAndWait();
                event.consume();
                return;
            }

            filmekService.saveFilm(filmCim, rendezoSzoveg, evSzam, mufajSzoveg);
        });

        Optional<ButtonType> eredmeny = dialog.showAndWait();
        if (eredmeny.isPresent() && eredmeny.get() == ButtonType.OK) {
            adatokBetolteseAdatbazisbol();
        }
    }

    @FXML
    private void filmModositas() {
        Filmek kivalasztott = tabla.getSelectionModel().getSelectedItem();
        if (kivalasztott == null) {
            new Alert(Alert.AlertType.WARNING, "Válassz ki egy filmet a listából a módosításhoz!").showAndWait();
            return;
        }

        TextField cim = new TextField(kivalasztott.getCim());
        cim.setPromptText("Cím");

        TextField rendezo = new TextField(kivalasztott.getRendezo());
        rendezo.setPromptText("Rendező(k)");

        TextField ev = new TextField(String.valueOf(kivalasztott.getKiadas_ev()));
        ev.setPromptText("Kiadás éve (pl. 2024)");
        ev.setTextFormatter(new TextFormatter<>(change -> {
            String ujszoveg = change.getControlNewText();
            if (ujszoveg.matches("\\d{0,4}")) {
                return change;
            }
            return null;
        }));

        TextField mufaj = new TextField(kivalasztott.getMufaj());
        mufaj.setPromptText("Műfaj(ok)");

        GridPane racs = new GridPane();
        racs.setHgap(10);
        racs.setVgap(10);
        racs.addRow(0, new Label("Cím:"), cim);
        racs.addRow(1, new Label("Rendező:"), rendezo);
        racs.addRow(2, new Label("Kiadás éve:"), ev);
        racs.addRow(3, new Label("Műfaj:"), mufaj);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Film módosítása");
        dialog.getDialogPane().setContent(racs);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String filmCim = cim.getText().trim();
            String rendezoSzoveg = rendezo.getText().trim();
            String evSzoveg = ev.getText().trim();
            String mufajSzoveg = mufaj.getText().trim();

            if (filmCim.isEmpty() || rendezoSzoveg.isEmpty() || evSzoveg.isEmpty() || mufajSzoveg.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Töltsd ki az összes mezőt!").showAndWait();
                event.consume();
                return;
            }

            int evSzam;
            try {
                evSzam = Integer.parseInt(evSzoveg);
            } catch (NumberFormatException e) {
                new Alert(Alert.AlertType.WARNING, "A kiadás éve szám legyen!").showAndWait();
                event.consume();
                return;
            }

            if (!filmekService.isYearValid(evSzam)) {
                int maxYear = java.time.Year.now().getValue();
                new Alert(Alert.AlertType.WARNING, "Kérlek, adj meg egy valós évszámot 1900 és " + maxYear + " között!").showAndWait();
                event.consume();
                return;
            }

            // Ha megváltoztatta a címet, ellenőrizzük, hogy az új cím létezik-e már máshol
            if (!filmCim.equals(kivalasztott.getCim()) && filmekService.existsByCim(filmCim)) {
                new Alert(Alert.AlertType.WARNING, "Ilyen című film már létezik!").showAndWait();
                event.consume();
                return;
            }

            filmekService.updateFilm(kivalasztott, filmCim, rendezoSzoveg, evSzam, mufajSzoveg);
        });

        Optional<ButtonType> eredmeny = dialog.showAndWait();
        if (eredmeny.isPresent() && eredmeny.get() == ButtonType.OK) {
            adatokBetolteseAdatbazisbol();
        }
    }
    @FXML
    private void filmEltavolitas() {
        Filmek kivalasztott = tabla.getSelectionModel().getSelectedItem();
        if (kivalasztott == null) {
            new Alert(Alert.AlertType.WARNING, "Válassz ki egy filmet a listából!").showAndWait();
            return;
        }

        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Törlés megerősítése");
        confirmationAlert.setHeaderText("Biztosan törölni szeretnéd a filmet: " + kivalasztott.getCim() + "?");
        confirmationAlert.setContentText("Ez a művelet nem vonható vissza.");

        Optional<ButtonType> result = confirmationAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                filmekService.deleteFilm(kivalasztott);
                adatokBetolteseAdatbazisbol();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR,
                        "A film nem törölhető, mert tartozik hozzá vetítés!").showAndWait();
            }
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