package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Felhasznalok;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.FelhasznalokRepository;
import static szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Util.JelszoUtil.shiftPassword;

@Service
public class RegisztracioService {

    private final FelhasznalokRepository userRepository;

    @Autowired
    public RegisztracioService(FelhasznalokRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean registerUser(String username, String name, String password) {
        // Szándékos 1 másodperces késleltetés, hogy a regisztrációs overlay jól látszódjon
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (userRepository.existsByregisztraltnev(username)) {
            return false;
        }

        Felhasznalok newUser = Felhasznalok.builder()
                .regisztraltnev(username)
                .nev(name)
                .jelszo(shiftPassword(password))
                .build();

        userRepository.save(newUser);
        return true;
    }
}