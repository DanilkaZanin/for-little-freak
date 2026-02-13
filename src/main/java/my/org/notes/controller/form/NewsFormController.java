package my.org.notes.controller.form;

import lombok.NoArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/news")
@NoArgsConstructor
public class NewsFormController {

    // Заглушка для новостей
    private List<String> newsList = List.of(
            "Новость 1: Важное событие произошло сегодня",
            "Новость 2: Новый функционал на сайте",
            "Новость 3: Обновление безопасности",
            "Новость 4: Планируются новые проекты"
    );

    @GetMapping
    public String news(Model model) {
        model.addAttribute("news", newsList);
        return "news"; // имя view (news.html)
    }
}
