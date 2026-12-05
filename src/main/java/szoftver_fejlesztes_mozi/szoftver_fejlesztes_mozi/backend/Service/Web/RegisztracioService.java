package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Felhasznalok;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Repository.FelhasznalokRepository;

@Service
public class RegisztracioService {

    private final FelhasznalokRepository userRepository;

    @Autowired
    public RegisztracioService(FelhasznalokRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean registerUser(String username, String name, String password) {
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