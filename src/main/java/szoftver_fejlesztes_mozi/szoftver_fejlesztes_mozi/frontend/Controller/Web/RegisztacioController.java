package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Controller.Web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Web.RegisztracioService;

@Controller
public class RegisztacioController {

    private final RegisztracioService regisztracioService;

    @Autowired
    public RegisztacioController(RegisztracioService regisztracioService) {
        this.regisztracioService = regisztracioService;
    }

    @GetMapping("/regisztracio")
    public String showRegistrationPage(HttpServletRequest request, HttpSession session) {
        String referer = request.getHeader("Referer");

        if (referer != null && !referer.contains("/login")) {
            session.setAttribute("prevPage", referer);
        } else if (session.getAttribute("prevPage") == null) {
            session.setAttribute("prevPage", "/");
        }

        return "regisztracio";
    }

    @PostMapping("/regisztracio")
    public String registerUser(@RequestParam("username") String username,
                               @RequestParam("name") String name,
                               @RequestParam("password") String password,
                               Model model) {

        boolean sikeres = regisztracioService.registerUser(username, name, password);

        if (!sikeres) {
            model.addAttribute("error", "Ez a felhasználónév már foglalt! Kérjük, válassz másikat.");
            return "regisztracio";
        }

        model.addAttribute("successMessage", "Sikeres regisztráció!");
        return "regisztracio";
    }
}