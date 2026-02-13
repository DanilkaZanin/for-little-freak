package my.org.notes.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NoteRequest{
        @NotBlank(message = "Заголовок обязателен")
        String title;

        @NotBlank(message = "Текст обязателен")
        String text;
}

