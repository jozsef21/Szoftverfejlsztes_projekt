package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend;

import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.*;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.*;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class CsvExportListener {

    private final DolgozokRepository dolgRepo;
    private final FelhasznalokRepository felhRepo;
    private final KedvezmenyekRepository kedvRepo;
    private final FilmekRepository filmRepo;
    private final TermekRepository teremRepo;
    private final VetitesekRepository vetitesRepo;
    private final JegyekRepository jegyRepo;

    // Modern konstruktoros injektálás (@Autowired nem szükséges egynél több konstruktornál)
    public CsvExportListener(DolgozokRepository dolgRepo,
                             FelhasznalokRepository felhRepo,
                             KedvezmenyekRepository kedvRepo,
                             FilmekRepository filmRepo,
                             TermekRepository teremRepo,
                             VetitesekRepository vetitesRepo,
                             JegyekRepository jegyRepo) {
        this.dolgRepo = dolgRepo;
        this.felhRepo = felhRepo;
        this.kedvRepo = kedvRepo;
        this.filmRepo = filmRepo;
        this.teremRepo = teremRepo;
        this.vetitesRepo = vetitesRepo;
        this.jegyRepo = jegyRepo;
    }

    @PreDestroy
    public void saveAllToCsvOnShutdown() {
        System.out.println("Alkalmazás leállása: Összes adat mentése CSV fájlokba...");
        String basePath = "src/main/resources/CSV/";

        // 1. Dolgozók mentése (vessző elválasztás)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(basePath + "Dolgozok.csv", StandardCharsets.UTF_8))) {
            writer.write("nev,munkakor");
            writer.newLine();
            for (Dolgozok d : dolgRepo.findAll()) {
                writer.write(d.getNev() + "," + d.getMunkakor());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Hiba Dolgozók mentésekor: " + e.getMessage());
        }

        // 2. Felhasználók mentése (pontosvessző elválasztás)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(basePath + "Felhasznalok.csv", StandardCharsets.UTF_8))) {
            writer.write("regisztraltnev;nev;jelszo");
            writer.newLine();
            for (Felhasznalok f : felhRepo.findAll()) {
                writer.write(f.getRegisztraltnev() + ";" + f.getNev() + ";" + f.getJelszo());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Hiba Felhasználók mentésekor: " + e.getMessage());
        }

        // 3. Kedvezmények mentése (vessző elválasztás)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(basePath + "Kedvezmenyek.csv", StandardCharsets.UTF_8))) {
            writer.write("elnevezes,szazalek");
            writer.newLine();
            for (Kedvezmenyek k : kedvRepo.findAll()) {
                writer.write(k.getElnevezes() + "," + k.getSzazalek());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Hiba Kedvezmények mentésekor: " + e.getMessage());
        }

        // 4. Filmek mentése (pontosvessző elválasztás)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(basePath + "Filmek.csv", StandardCharsets.UTF_8))) {
            writer.write("cim;rendezo;kiadas_ev;mufaj;plakat");
            writer.newLine();
            for (Filmek film : filmRepo.findAll()) {
                writer.write(film.getCim() + ";" + film.getRendezo() + ";" + film.getKiadas_ev() + ";" + film.getMufaj() + ";" + film.getPlakat());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Hiba Filmek mentésekor: " + e.getMessage());
        }

        // 5. Termek mentése (vessző elválasztás - bekerült az alapar)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(basePath + "Termek.csv", StandardCharsets.UTF_8))) {
            writer.write("nev,sorok_szama,oszlopk_szama,alapar");
            writer.newLine();
            for (Termek t : teremRepo.findAll()) {
                writer.write(t.getNev() + "," + t.getSorok_szama() + "," + t.getOszlopk_szama() + "," + t.getAlapar());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Hiba Termek mentésekor: " + e.getMessage());
        }

        // 6. Vetítések mentése (pontosvessző elválasztás - kikerült az alapar)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(basePath + "Vetitesek.csv", StandardCharsets.UTF_8))) {
            writer.write("film_cim;terem_id;kezdes_idopont");
            writer.newLine();
            for (Vetitesek v : vetitesRepo.findAll()) {
                String filmCim = v.getFilmek_id() != null ? v.getFilmek_id().getCim() : "";
                Integer teremId = v.getTerem_id() != null ? v.getTerem_id().getID() : null;
                writer.write(filmCim + ";" + teremId + ";" + v.getKezdes_idopont());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Hiba Vetítések mentésekor: " + e.getMessage());
        }

        // 7. Jegyek mentése (pontosvessző elválasztás)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(basePath + "Jegyek.csv", StandardCharsets.UTF_8))) {
            writer.write("vetites_id;regisztralt_nev;kedvezmeny_elnevezes;sorszam;oszlopszam;vegleges_ar");
            writer.newLine();
            for (Jegyek j : jegyRepo.findAll()) {
                Integer vetitesId = j.getVetites() != null ? j.getVetites().getId() : null;
                String regNev = j.getRegisztraltNev() != null ? j.getRegisztraltNev().getRegisztraltnev() : "";
                String kedvNev = j.getKedvezmenyNev() != null ? j.getKedvezmenyNev().getElnevezes() : "";

                writer.write(vetitesId + ";" + regNev + ";" + kedvNev + ";" + j.getSorszam() + ";" + j.getOszlopszam() + ";" + j.getVeglegesAr());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Hiba Jegyek mentésekor: " + e.getMessage());
        }

        System.out.println("Minden adat sikeresen elmentve a CSV fájlokba!");
    }
}