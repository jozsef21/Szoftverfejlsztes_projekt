package szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.frontend.Controller.Web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Model.Felhasznalok;
import szoftver_fejlesztes_mozi.szoftver_fejlesztes_mozi.backend.Service.Web.LoginService;

@Controller
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @GetMapping("/login")
    public String loginForm(HttpServletRequest request, HttpSession session) {
        String referer = request.getHeader("Referer");

        if (referer != null && !referer.contains("/regisztracio")) {
            session.setAttribute("prevPage", referer);
        } else if (session.getAttribute("prevPage") == null) {
            session.setAttribute("prevPage", "/");
        }

        return "login";
    }

    @PostMapping("/login")
    public String belepes(@RequestParam("username") String username,
                          @RequestParam("password") String password,
                          HttpSession session,
                          Model model)
    {
        Felhasznalok loggedInUser = loginService.authenticate(username, password);

        if (loggedInUser == null) {
            model.addAttribute("error", "Hibás felhasználónév vagy jelszó");
            model.addAttribute("loginFailed", true);
            model.addAttribute("username", username);
            return "login";
        }

        session.setAttribute("user", loggedInUser);
        String prevPage = (String) session.getAttribute("prevPage");
        session.removeAttribute("prevPage");

        return "redirect:" + (prevPage != null ? prevPage : "/");
    }
}