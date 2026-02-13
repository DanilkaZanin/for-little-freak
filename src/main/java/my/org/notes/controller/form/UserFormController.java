package my.org.notes.controller.form;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import my.org.notes.dto.UserRequest;
import my.org.notes.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserFormController {
    UserService userService;

    // Показать страницу с регистрацией и входом
    @GetMapping("/auth")
    public String showAuthPage(Model model) {
        model.addAttribute("userRequest", new UserRequest("", ""));
        model.addAttribute("loginRequest", new UserRequest("", ""));
        return "register";
    }

    // Обработка регистрации
    @PostMapping("/register")
    public String registerUser(
            @ModelAttribute("userRequest") @Valid UserRequest userRequest,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        var userIdOpt = userService.saveUser(userRequest);

        if (userIdOpt.isEmpty()) {
            model.addAttribute("errorMessage", "Пользователь с таким логином уже существует");
            return "register";
        }

        return "redirect:/notes/" + userIdOpt.get();
    }

    // Обработка входа через DTO
    @PostMapping("/login")
    public String loginUser(
            @ModelAttribute("loginRequest") @Valid UserRequest loginRequest,
            BindingResult bindingResult,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Заполните все поля для входа");
            return "redirect:/auth";
        }

        // Получаем пользователя из базы
        var userId = userService.authenticateUser(loginRequest);

        if (userId.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Неверный логин или пароль");
            return "redirect:/auth";
        }

        session.setAttribute("loggedUser", loginRequest.username());
        return "redirect:/notes/" + userId.get();

    }

    // Выход из системы
    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("successMessage", "Вы вышли из системы");
        return "redirect:/auth";
    }


}
