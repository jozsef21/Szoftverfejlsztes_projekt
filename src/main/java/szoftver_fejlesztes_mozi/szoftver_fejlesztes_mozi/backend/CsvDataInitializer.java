package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.*;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class CsvDataInitializer {

    @Bean
    CommandLineRunner loadAllCsvData(DolgozokRepository dolgRepo,
                                     JegyekRepository jegyRepo,
                                     FelhasznalokRepository felhRepo,
                                     KedvezmenyekRepository kedvRepo,
                                     FilmekRepository filmRepo,
                                     TermekRepository teremRepo,
                                     VetitesekRepository vetitesRepo) {
        return args -> {
            // 1. Dolgozók betöltése
            if (dolgRepo.count() == 0) {
                List<Dolgozok> dolgozo = new ArrayList<>();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                        new ClassPathResource("CSV/Dolgozok.csv").getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    boolean firstLine = true;
                    while ((line = reader.readLine()) != null) {
                        if (firstLine) { firstLine = false; continue; }
                        String[] p = line.split(",");
                        if (p.length >= 2) {
                            dolgozo.add(Dolgozok.builder()
                                    .nev(p[0].trim())
                                    .munkakor(p[1].trim())
                                    .build());
                        }
                    }
                    dolgRepo.saveAll(dolgozo);
                    System.out.println("Dolgozok sikeresen betöltve!");
                } catch (Exception e) {
                    System.out.println("Hiba Dolgozok olvasásakor: " + e.getMessage());
                }
            }

            // 2. Felhasználók betöltése
            if (felhRepo.count() == 0) {
                List<Felhasznalok> felhasznalo = new ArrayList<>();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                        new ClassPathResource("CSV/Felhasznalok.csv").getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    boolean firstLine = true;
                    while ((line = reader.readLine()) != null) {
                        if (firstLine) { firstLine = false; continue; }
                        String[] p = line.split(";");
                        if (p.length >= 3) {
                            felhasznalo.add(Felhasznalok.builder()
                                    .regisztraltnev(p[0].trim())
                                    .nev(p[1].trim())
                                    .jelszo(p[2].trim())
                                    .build());
                        }
                    }
                    felhRepo.saveAll(felhasznalo);
                    System.out.println("Felhasználok sikeresen betöltve!");
                } catch (Exception e) {
                    System.out.println("Hiba Felhasználok olvasásakor: " + e.getMessage());
                }
            }

            // 3. Kedvezmények betöltése
            if (kedvRepo.count() == 0) {
                List<Kedvezmenyek> kedvezmeny = new ArrayList<>();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                        new ClassPathResource("CSV/Kedvezmenyek.csv").getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    boolean firstLine = true;
                    while ((line = reader.readLine()) != null) {
                        if (firstLine) { firstLine = false; continue; }
                        String[] p = line.split(",");
                        if (p.length >= 2) {
                            kedvezmeny.add(Kedvezmenyek.builder()
                                    .elnevezes(p[0].trim())
                                    .szazalek(Integer.parseInt(p[1].trim()))
                                    .build());
                        }
                    }
                    kedvRepo.saveAll(kedvezmeny);
                    System.out.println("Kedvezmények sikeresen betöltve!");
                } catch (Exception e) {
                    System.out.println("Hiba Kedvezmények olvasásakor: " + e.getMessage());
                }
            }

            // 4. Vetítések, Filmek, Termek és Jegyek betöltése
            if (vetitesRepo.count() == 0) {
                if (filmRepo.count() == 0) {
                    List<Filmek> filmek = new ArrayList<>();
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                            new ClassPathResource("CSV/Filmek.csv").getInputStream(), StandardCharsets.UTF_8))) {
                        String line;
                        boolean firstLine = true;
                        while ((line = reader.readLine()) != null) {
                            if (firstLine) { firstLine = false; continue; }
                            String[] p = line.split(";");
                            if (p.length >= 5) {
                                filmek.add(Filmek.builder()
                                        .cim(p[0].trim())
                                        .rendezo(p[1].trim())
                                        .kiadas_ev(Integer.parseInt(p[2].trim()))
                                        .mufaj(p[3].trim())
                                        .plakat(p[4].trim())
                                        .build());
                            }
                        }
                        filmRepo.saveAll(filmek);
                        System.out.println("Filmek sikeresen betöltve!");
                    } catch (Exception e) {
                        System.out.println("Hiba filmek olvasásakor: " + e.getMessage());
                    }
                }

                if (teremRepo.count() == 0) {
                    List<Termek> termek = new ArrayList<>();
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                            new ClassPathResource("CSV/Termek.csv").getInputStream(), StandardCharsets.UTF_8))) {
                        String line;
                        boolean firstLine = true;
                        while ((line = reader.readLine()) != null) {
                            if (firstLine) { firstLine = false; continue; }
                            String[] p = line.split(",");
                            // Itt már az alapadatot is olvassuk (4. oszlop: alapar)
                            if (p.length >= 4) {
                                termek.add(Termek.builder()
                                        .nev(p[0].trim())
                                        .sorok_szama(Integer.parseInt(p[1].trim()))
                                        .oszlopk_szama(Integer.parseInt(p[2].trim()))
                                        .alapar(Integer.parseInt(p[3].trim()))
                                        .build());
                            }
                        }
                        teremRepo.saveAll(termek);
                        System.out.println("Termek sikeresen betöltve!");
                    } catch (Exception e) {
                        System.out.println("Hiba termek olvasásakor: " + e.getMessage());
                    }
                }

                List<Vetitesek> vetitesek = new ArrayList<>();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                        new ClassPathResource("CSV/Vetitesek.csv").getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    boolean firstLine = true;
                    while ((line = reader.readLine()) != null) {
                        if (firstLine) { firstLine = false; continue; }
                        String[] p = line.split(";");
                        // Itt már nincs szükség az árra, mert a teremben van
                        if (p.length >= 3) {
                            Filmek film = filmRepo.findById(p[0].trim()).orElse(null);
                            Termek terem = teremRepo.findById(Integer.parseInt(p[1].trim())).orElse(null);

                            if (film != null && terem != null) {
                                vetitesek.add(Vetitesek.builder()
                                        .filmek_id(film)
                                        .terem_id(terem)
                                        .Kezdes_idopont(LocalDateTime.parse(p[2].trim()))
                                        .build());
                            }
                        }
                    }
                    vetitesRepo.saveAll(vetitesek);
                    System.out.println("Vetítések sikeresen betöltve!");
                } catch (Exception e) {
                    System.out.println("Hiba vetítések olvasásakor: " + e.getMessage());
                }

                List<Jegyek> jegyek = new ArrayList<>();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                        new ClassPathResource("CSV/Jegyek.csv").getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    boolean firstLine = true;
                    while ((line = reader.readLine()) != null) {
                        if (firstLine) { firstLine = false; continue; }
                        String[] p = line.split(";");
                        if (p.length >= 6) {
                            Vetitesek vetites = vetitesRepo.findById(Integer.parseInt(p[0].trim())).orElse(null);
                            Felhasznalok felhasznalo = felhRepo.findById(p[1].trim()).orElse(null);
                            Kedvezmenyek kedvezmeny = kedvRepo.findById(p[2].trim()).orElse(null);

                            if (vetites != null && felhasznalo != null) {
                                jegyek.add(Jegyek.builder()
                                        .vetites(vetites)
                                        .regisztraltNev(felhasznalo)
                                        .kedvezmenyNev(kedvezmeny)
                                        .sorszam(Integer.parseInt(p[3].trim()))
                                        .oszlopszam(Integer.parseInt(p[4].trim()))
                                        .veglegesAr(Integer.parseInt(p[5].trim()))
                                        .build());
                            }
                        }
                    }
                    jegyRepo.saveAll(jegyek);
                    System.out.println("Jegyek sikeresen betöltve!");
                } catch (Exception e) {
                    System.out.println("Hiba jegyek olvasásakor: " + e.getMessage());
                }
            }
        };
    }
}