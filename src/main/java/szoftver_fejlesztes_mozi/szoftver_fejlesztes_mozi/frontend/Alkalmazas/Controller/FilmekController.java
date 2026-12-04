package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Alkalmazas.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import org.springframework.stereotype.Component;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Filmek;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.FilmekRepository;

import java.util.List;
import java.util.Optional;

@Component
public class FilmekController {

    private final FilmekRepository filmekRepository;

    @FXML private TableView<Filmek> tabla;
    @FXML private TableColumn<Filmek, String> cimOszlop;
    @FXML private TableColumn<Filmek, String> rendezoOszlop;
    @FXML private TableColumn<Filmek, Integer> evOszlop;
    @FXML private TableColumn<Filmek, String> mufajOszlop;

    private ObservableList<Filmek> filmekLista = FXCollections.observableArrayList();

    public FilmekController(FilmekRepository filmekRepository) {
        this.filmekRepository = filmekRepository;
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
        List<Filmek> adatok = filmekRepository.findAll();
        filmekLista.setAll(adatok);
    }

    @FXML
    private void filmHozzaadas() {
        TextField cim = new TextField();
        cim.setPromptText("Cím");
        TextField rendezo = new TextField();
        rendezo.setPromptText("Rendező(k)");
        TextField ev = new TextField();
        ev.setPromptText("Kiadás éve");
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

        Optional<ButtonType> eredmeny = dialog.showAndWait();
        if (eredmeny.isPresent() && eredmeny.get() == ButtonType.OK) {
            String filmCim = cim.getText().trim();

            if (filmCim.isEmpty() || rendezo.getText().trim().isEmpty()
                    || ev.getText().trim().isEmpty() || mufaj.getText().trim().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Töltsd ki az összes mezőt!").showAndWait();
                return;
            }
            int evSzam;
            try {
                evSzam = Integer.parseInt(ev.getText().trim());
            } catch (NumberFormatException e) {
                new Alert(Alert.AlertType.WARNING, "A kiadás éve szám legyen!").showAndWait();
                return;
            }
            if (filmekRepository.existsById(filmCim)) {
                new Alert(Alert.AlertType.WARNING, "Ilyen című film már létezik!").showAndWait();
                return;
            }

            String formatumCim = filmCim.replace(" ", "_");
            String generatedPlakatPath = "/images/plakat/" + formatumCim + ".jpg";

            Filmek uj = Filmek.builder()
                    .cim(filmCim)
                    .rendezo(rendezo.getText().trim())
                    .kiadas_ev(evSzam)
                    .mufaj(mufaj.getText().trim())
                    .plakat(generatedPlakatPath)
                    .build();

            filmekRepository.save(uj);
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
        try {
            filmekRepository.delete(kivalasztott);
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR,
                    "A film nem törölhető, mert tartozik hozzá vetítés!").showAndWait();
        }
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