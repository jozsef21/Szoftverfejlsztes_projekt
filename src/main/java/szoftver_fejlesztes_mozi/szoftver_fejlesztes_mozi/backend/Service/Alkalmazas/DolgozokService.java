package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Alkalmazas;

import org.springframework.stereotype.Service;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Dolgozok;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.DolgozokRepository;

import java.util.List;

@Service
public class DolgozokService {

    private final DolgozokRepository dolgozokRepository;

    public DolgozokService(DolgozokRepository dolgozokRepository) {
        this.dolgozokRepository = dolgozokRepository;
    }

    public List<Dolgozok> getAllDolgozok() {
        return dolgozokRepository.findAll();
    }

    public void saveDolgozo(String nev, String munkakor) {
        Dolgozok uj = Dolgozok.builder()
                .nev(nev)
                .munkakor(munkakor)
                .build();
        dolgozokRepository.save(uj);
    }

    public void updateDolgozo(Dolgozok dolgozo, String ujNev, String ujMunkakor) {
        dolgozo.setNev(ujNev);
        dolgozo.setMunkakor(ujMunkakor);
        dolgozokRepository.save(dolgozo);
    }

    public void deleteDolgozo(Dolgozok dolgozo) {
        dolgozokRepository.delete(dolgozo);
    }
}