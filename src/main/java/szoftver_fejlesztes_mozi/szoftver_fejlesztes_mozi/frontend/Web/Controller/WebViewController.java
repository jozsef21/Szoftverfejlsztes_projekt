package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Web.Controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class WebViewController {
/*
    @GetMapping("/")
    public String kezdoOldal() {
        return "startlap";
    }

    @GetMapping("/musor")
    public String musorOldal() {
        return "musor";
    }

    @PostMapping("/jegy")
    public String jegyOldal() {
        return "jegy";
    }
*/
    @GetMapping("/termek")
    public String termekOldal() {
        return "termek";
    }

    @GetMapping("/bufe")
    public String bufeOldal() {
        return "bufe";
    }
/*
    @GetMapping("/login")
    public String loginOldal() {
        return "login";
    }

    @GetMapping("/regisztracio")
    public String regOldal() {
        return "regisztracio";
    }
*/
    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpSession session) {
        session.invalidate();

        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/");
    }
}