package my.org.notes.controller.form;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import my.org.notes.dto.CreateNoteViewState;
import my.org.notes.dto.NoteDto;
import my.org.notes.dto.NoteRequest;
import my.org.notes.service.NoteService;
import my.org.notes.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/notes")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NoteFormController {

    NoteService noteService;
    UserService userService;

    @GetMapping("/{userId}")
    public String userNotes(
            @PathVariable Long userId,
            @RequestParam(required = false) String sortBy,
            HttpSession session,
            Model model
    ) {
        if (sortBy != null) {
            session.setAttribute("notesSortBy", sortBy);
        }
        String actualSortBy = (String) session.getAttribute("notesSortBy");
        if (actualSortBy == null) {
            actualSortBy = "id"; // дефолт
        }
        var userDto = userService.getUser(userId);
        List<NoteDto> notes = noteService.getNotes(userId, actualSortBy);
        model.addAttribute("user", userDto);
        model.addAttribute("notes", notes);
        model.addAttribute("sortBy", actualSortBy);
        return "notes";
    }

    @GetMapping("/{userId}/create")
    public String showCreateForm(
            @PathVariable Long userId,
            HttpSession session,
            Model model
    ) {
        // Проверяем, нет ли уже сохраненного состояния
        CreateNoteViewState existingState =
                (CreateNoteViewState) session.getAttribute("CREATE_NOTE_STATE");

        if (existingState != null && existingState.getUserId().equals(userId)) {
            // Используем существующее состояние
            existingState.setConfirmationStep(false);
            model.addAttribute("state", existingState);
        } else {
            // Создаем новое состояние
            CreateNoteViewState state = new CreateNoteViewState();
            state.setUserId(userId);
            state.setDraft(new NoteRequest("", ""));
            state.setConfirmationStep(false);

            session.setAttribute("CREATE_NOTE_STATE", state);
            model.addAttribute("state", state);
        }

        return "note-create";
    }

    @PostMapping("/create/preview")
    public String previewNote(
            @ModelAttribute("state") @Valid CreateNoteViewState state,
            BindingResult result,
            HttpSession session,
            Model model
    ) {
        if (result.hasErrors()) {
            state.setConfirmationStep(false);
            model.addAttribute("state", state);
            return "note-create";
        }

        // Сохраняем в сессию
        state.setConfirmationStep(true);
        session.setAttribute("CREATE_NOTE_STATE", state);

        // Также передаем в модель для hidden полей
        model.addAttribute("state", state);

        return "note-confirm";
    }

    @PostMapping("/create/commit")
    public String commitNote(
            @ModelAttribute("state") CreateNoteViewState state,
            BindingResult result,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        // Проверяем валидность данных из формы
        if (result.hasErrors()) {
            return "note-confirm";
        }

        // Дополнительная проверка с данными из сессии
        CreateNoteViewState sessionState =
                (CreateNoteViewState) session.getAttribute("CREATE_NOTE_STATE");

        if (sessionState == null ||
                !sessionState.getUserId().equals(state.getUserId())) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Сессия истекла или данные повреждены"
            );
            return "redirect:/";
        }

        // Создаем заметку с данными из формы
        noteService.addNote(state.getUserId(), state.getDraft());

        // Очищаем состояние
        session.removeAttribute("CREATE_NOTE_STATE");

        redirectAttributes.addFlashAttribute(
                "successMessage", "Заметка успешно создана"
        );

        return "redirect:/notes/" + state.getUserId();
    }

    @PostMapping("/create/cancel")
    public String cancelCreate(HttpSession session) {
        CreateNoteViewState view = (CreateNoteViewState) session.getAttribute("CREATE_NOTE_STATE");
        session.removeAttribute("CREATE_NOTE_STATE");

        return "redirect:/notes/" + view.getUserId();
    }

    @GetMapping("/{userId}/edit/{noteId}")
    public String editNoteForm(@PathVariable Long userId, @PathVariable Long noteId, Model model) {
        var note = noteService.getNote(userId, noteId);
        model.addAttribute("note", note);
        model.addAttribute("userId", userId);
        return "edit-note";
    }

    @PostMapping("/{userId}/edit/{noteId}")
    public String updateNote(
            @PathVariable Long userId,
            @PathVariable Long noteId,
            @ModelAttribute("noteRequest") @Valid NoteRequest noteRequest,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "edit-note";
        }
        var resp = noteService.updateNote(userId, noteId, noteRequest);
        if (resp.isEmpty())
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при обновлении заметки");
        else
            redirectAttributes.addFlashAttribute("successMessage", "Заметка обновлена!");
        return "redirect:/notes/" + userId;
    }

    @PostMapping("/{userId}/delete/{noteId}")
    public String deleteNote(@PathVariable Long userId, @PathVariable Long noteId) {
        noteService.deleteNote(userId, noteId);
        return "redirect:/notes/" + userId;
    }

}
