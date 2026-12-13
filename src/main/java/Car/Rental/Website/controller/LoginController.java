
package Car.Rental.Website.controller;

import Car.Rental.Website.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {

    private final CustomerService customerService;

    public LoginController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String loginCustomer(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        boolean valid = customerService.loginCustomer(email, password);

        if (valid) {
            session.setAttribute("loggedInCustomer", email);
            return "redirect:/";
        }

        redirectAttributes.addFlashAttribute(
                "error", "Invalid email or password");

        return "redirect:/login";
    }
}
