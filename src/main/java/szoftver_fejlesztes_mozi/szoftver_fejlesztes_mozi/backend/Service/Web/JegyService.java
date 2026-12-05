package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Web;

import org.springframework.stereotype.Service;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.*;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.JegyekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.KedvezmenyekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.VetitesekRepository;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Controller.Web.HelyfoglalasRequest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class JegyService {

    private final VetitesekRepository vetitesekRepository;
    private final KedvezmenyekRepository kedvezmenyekRepository;
    private final JegyekRepository jegyekRepository;

    public JegyService(VetitesekRepository vetitesekRepository,
                       KedvezmenyekRepository kedvezmenyekRepository,
                       JegyekRepository jegyekRepository) {
        this.vetitesekRepository = vetitesekRepository;
        this.kedvezmenyekRepository = kedvezmenyekRepository;
        this.jegyekRepository = jegyekRepository;
    }

    public Vetitesek findVetitesById(Integer vetitesId) {
        return vetitesekRepository.findById(vetitesId).orElse(null);
    }

    public List getFoglaltHelyekMap(Vetitesek vetites) {
        List<Jegyek> foglaltJegyekLista = jegyekRepository.findByVetites(vetites);
        var foglaltHelyek = new ArrayList<>();
        for (Jegyek jegy : foglaltJegyekLista) {
            Map<String, Integer> hely = new HashMap<>();
            hely.put("sor", jegy.getSorszam());
            hely.put("oszlop", jegy.getOszlopszam());
            foglaltHelyek.add(hely);
        }
        return foglaltHelyek;
    }

    public int getKedvezmenySzazalek(String tipus) {
        Kedvezmenyek kedv = kedvezmenyekRepository.findById(tipus).orElse(null);
        return (kedv != null && kedv.getSzazalek() != null) ? kedv.getSzazalek() : 0;
    }

    public boolean helyfoglalasMentese(HelyfoglalasRequest request, Felhasznalok felhasznalo) {
        Vetitesek vetites = findVetitesById(request.getVetitesId());
        if (vetites == null) {
            return false;
        }

        Kedvezmenyek kedvDiak = kedvezmenyekRepository.findById("Diák").orElse(null);
        Kedvezmenyek kedvNyugdijas = kedvezmenyekRepository.findById("Nyugdíjas").orElse(null);
        Kedvezmenyek kedvGyerek = kedvezmenyekRepository.findById("Gyerek").orElse(null);
        Kedvezmenyek kedvNincs = kedvezmenyekRepository.findById("Nincs").orElse(null);

        // ITT A JAVÍTÁS: az alapárat most már a teremtől kérjük le!
        int alapAr = vetites.getTerem_id().getAlapar();
        List<Jegyek> letrehozottJegyek = new ArrayList<>();

        int diakMarad = request.getDiakDb();
        int nyugdijasMarad = request.getNyugdijasDb();
        int gyerekMarad = request.getGyerekDb();

        for (HelyfoglalasRequest.HelyDto hely : request.getHelyek()) {
            Kedvezmenyek aktualisKedvezmeny;
            int ar = alapAr;

            if (diakMarad > 0) {
                aktualisKedvezmeny = kedvDiak;
                diakMarad--;
                if (kedvDiak != null && kedvDiak.getSzazalek() != null) {
                    ar = alapAr * (100 - kedvDiak.getSzazalek()) / 100;
                }
            } else if (nyugdijasMarad > 0) {
                aktualisKedvezmeny = kedvNyugdijas;
                nyugdijasMarad--;
                if (kedvNyugdijas != null && kedvNyugdijas.getSzazalek() != null) {
                    ar = alapAr * (100 - kedvNyugdijas.getSzazalek()) / 100;
                }
            } else if (gyerekMarad > 0) {
                aktualisKedvezmeny = kedvGyerek;
                gyerekMarad--;
                if (kedvGyerek != null && kedvGyerek.getSzazalek() != null) {
                    ar = alapAr * (100 - kedvGyerek.getSzazalek()) / 100;
                }
            } else {
                aktualisKedvezmeny = kedvNincs;
            }

            Jegyek jegy = Jegyek.builder()
                    .vetites(vetites)
                    .regisztraltNev(felhasznalo)
                    .kedvezmenyNev(aktualisKedvezmeny)
                    .sorszam(hely.getSor())
                    .oszlopszam(hely.getOszlop())
                    .veglegesAr(ar)
                    .build();

            letrehozottJegyek.add(jegy);
        }

        jegyekRepository.saveAll(letrehozottJegyek);
        return true;
    }
}