package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Felhasznalok;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.FelhasznalokRepository;

import java.util.Optional;
import static szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Util.JelszoUtil.shiftPassword;

@Service
public class LoginService {

    @Autowired
    private FelhasznalokRepository felhasznalokRepository;

    public Felhasznalok authenticate(String username, String rawPassword) {
        Optional<Felhasznalok> userOpt = felhasznalokRepository.findById(username);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (userOpt.isEmpty()) {
            return null;
        }
        Felhasznalok user = userOpt.get();
        String encryptedInput = shiftPassword(rawPassword);

        if (encryptedInput.equals(user.getJelszo())) {
            return user;
        }

        return null;
    }

}