package my.org.notes.service;

import my.org.notes.dto.NoteDto;
import my.org.notes.dto.NoteRequest;

import java.util.List;
import java.util.Optional;

public interface NoteService {
    Optional<Long> addNote(Long userId, NoteRequest noteRequest);
    Optional<Long> updateNote(Long userId, Long noteId, NoteRequest noteRequest);
    NoteDto getNote(Long userId, Long noteId);
    List<NoteDto> getNotes(Long userId, String  sortBy);
    void deleteNote(Long userId, Long noteId);
}
