package my.org.notes.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CreateNoteViewState {

    private Long userId;

    // Данные формы
    private NoteRequest draft;

    // UI-флаги
    private boolean confirmationStep;

    // Сообщения
    private String errorMessage;
}
