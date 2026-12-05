package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Util;

public class JelszoUtil {

    public static String shiftPassword(String password) {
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