package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Config;

import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.*;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.*;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class CsvExportListener {

    private final DolgozokRepository dolgRepo;
    private final FelhasznalokRepository felhRepo;
    private final FilmekRepository filmRepo;
    private final VetitesekRepository vetitesRepo;
    private final JegyekRepository jegyRepo;

    public CsvExportListener(DolgozokRepository dolgRepo,
                             FelhasznalokRepository felhRepo,
                             FilmekRepository filmRepo,
                             VetitesekRepository vetitesRepo,
                             JegyekRepository jegyRepo) {
        this.dolgRepo = dolgRepo;
        this.felhRepo = felhRepo;
        this.filmRepo = filmRepo;
        this.vetitesRepo = vetitesRepo;
        this.jegyRepo = jegyRepo;
    }

    @PreDestroy
    public void saveAllToCsvOnShutdown() {
        System.out.println("Alkalmazás leállása: Adatok mentése CSV fájlokba (biztonsági ellenőrzéssel)...");
        String basePath = "src/main/resources/CSV/";

        // 1. Dolgozók mentése
        List<Dolgozok> dolgozok = dolgRepo.findAll();
        if (!dolgozok.isEmpty()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(basePath + "Dolgozok.csv", StandardCharsets.UTF_8))) {
                writer.write("nev,munkakor");
                writer.newLine();
                for (Dolgozok d : dolgozok) {
                    writer.write(d.getNev() + "," + d.getMunkakor());
                    writer.newLine();
                }
            } catch (IOException e) {
                System.out.println("Hiba Dolgozók mentésekor: " + e.getMessage());
            }
        } else {
            System.out.println("Dolgozók lista üres, a fájl mentése kihagyva.");
        }

        // 2. Felhasználók mentése
        List<Felhasznalok> felhasznalok = felhRepo.findAll();
        if (!felhasznalok.isEmpty()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(basePath + "Felhasznalok.csv", StandardCharsets.UTF_8))) {
                writer.write("regisztraltnev;nev;jelszo");
                writer.newLine();
                for (Felhasznalok f : felhasznalok) {
                    writer.write(f.getRegisztraltnev() + ";" + f.getNev() + ";" + f.getJelszo());
                    writer.newLine();
                }
            } catch (IOException e) {
                System.out.println("Hiba Felhasználók mentésekor: " + e.getMessage());
            }
        } else {
            System.out.println("Felhasználók lista üres, a fájl mentése kihagyva.");
        }

        // 3. Filmek mentése
        List<Filmek> filmek = filmRepo.findAll();
        if (!filmek.isEmpty()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(basePath + "Filmek.csv", StandardCharsets.UTF_8))) {
                writer.write("cim;rendezo;kiadas_ev;mufaj;plakat");
                writer.newLine();
                for (Filmek film : filmek) {
                    writer.write(film.getCim() + ";" + film.getRendezo() + ";" + film.getKiadas_ev() + ";" + film.getMufaj() + ";" + film.getPlakat());
                    writer.newLine();
                }
            } catch (IOException e) {
                System.out.println("Hiba Filmek mentésekor: " + e.getMessage());
            }
        } else {
            System.out.println("Filmek lista üres, a fájl mentése kihagyva.");
        }

        // 4. Vetítések mentése
        List<Vetitesek> vetitesek = vetitesRepo.findAll();
        if (!vetitesek.isEmpty()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(basePath + "Vetitesek.csv", StandardCharsets.UTF_8))) {
                writer.write("film_cim;terem_id;kezdes_idopont");
                writer.newLine();
                for (Vetitesek v : vetitesek) {
                    String filmCim = v.getFilmek_id() != null ? v.getFilmek_id().getCim() : "";
                    Integer teremId = v.getTerem_id() != null ? v.getTerem_id().getID() : null;
                    writer.write(filmCim + ";" + teremId + ";" + v.getKezdes_idopont());
                    writer.newLine();
                }
            } catch (IOException e) {
                System.out.println("Hiba Vetítések mentésekor: " + e.getMessage());
            }
        } else {
            System.out.println("Vetítések lista üres, a fájl mentése kihagyva.");
        }

        // 5. Jegyek mentése
        List<Jegyek> jegyek = jegyRepo.findAll();
        if (!jegyek.isEmpty()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(basePath + "Jegyek.csv", StandardCharsets.UTF_8))) {
                writer.write("vetites_id;regisztralt_nev;kedvezmeny_elnevezes;sorszam;oszlopszam;vegleges_ar");
                writer.newLine();
                for (Jegyek j : jegyek) {
                    Integer vetitesId = j.getVetites() != null ? j.getVetites().getId() : null;
                    String regNev = j.getRegisztraltNev() != null ? j.getRegisztraltNev().getRegisztraltnev() : "";
                    String kedvNev = j.getKedvezmenyNev() != null ? j.getKedvezmenyNev().getElnevezes() : "";

                    writer.write(vetitesId + ";" + regNev + ";" + kedvNev + ";" + j.getSorszam() + ";" + j.getOszlopszam() + ";" + j.getVeglegesAr());
                    writer.newLine();
                }
            } catch (IOException e) {
                System.out.println("Hiba Jegyek mentésekor: " + e.getMessage());
            }
        } else {
            System.out.println("Jegyek lista üres, a fájl mentése kihagyva.");
        }

        System.out.println("CSV mentési folyamat befejezve.");
    }
}