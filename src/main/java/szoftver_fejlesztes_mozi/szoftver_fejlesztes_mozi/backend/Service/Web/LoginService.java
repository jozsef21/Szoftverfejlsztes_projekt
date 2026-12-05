package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Felhasznalok;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.FelhasznalokRepository;

import java.util.Optional;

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

    private String shiftPassword(String password) {
        StringBuilder shifted = new StringBuilder();
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isLowerCase(c) ? 'a' : 'A';
                char shiftedChar = (char) ((c - base + 8) % 26 + base);
                shifted.append(shiftedChar);
            } else {
                shifted.append(c);
            }
        }
        return shifted.toString();
    }
}