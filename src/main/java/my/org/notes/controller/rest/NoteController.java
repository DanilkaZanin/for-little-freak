package my.org.notes.controller.rest;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import my.org.notes.dto.NoteDto;
import my.org.notes.dto.NoteRequest;
import my.org.notes.exception.NodeCreateException;
import my.org.notes.service.NoteService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Validated
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/api/v1/note")
public class NoteController {
    NoteService noteService;


    @PostMapping
    public void addNote(
            @RequestHeader Long userId,
            @RequestBody @Valid NoteRequest noteRequest
    ) {
        noteService.addNote(userId, noteRequest).orElseThrow(() -> new NodeCreateException("Ошибка создания ноды"));
    }

    @PutMapping("/{noteId}")
    public void updateNote(
            @RequestHeader Long userId,
            @PathVariable Long noteId,
            @RequestBody @Valid NoteRequest noteRequest
    ) {
        noteService.updateNote(userId, noteId, noteRequest);
    }

    @GetMapping("/{noteId}")
    public NoteDto getNote(
            @RequestHeader Long userId,
            @PathVariable Long noteId
    ) {
        return noteService.getNote(userId, noteId);
    }

    @GetMapping("/all")
    public List<NoteDto> getAllNotes(
            @RequestHeader Long userId,
            @RequestParam(defaultValue = "id") String sortBy
    ) {
        return noteService.getNotes(userId, sortBy);
    }

    @DeleteMapping("{noteId}")
    public void deleteNote(
            @RequestHeader Long userId,
            @PathVariable Long noteId
    ) {
        noteService.deleteNote(userId, noteId);
    }
}
