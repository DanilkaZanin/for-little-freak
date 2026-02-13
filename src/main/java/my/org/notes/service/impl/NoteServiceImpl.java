package my.org.notes.service.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import my.org.notes.dto.NoteDto;
import my.org.notes.dto.NoteRequest;
import my.org.notes.exception.NoSuchNoteException;
import my.org.notes.exception.UserNotFoundException;
import my.org.notes.exception.UserNotOwnerException;
import my.org.notes.model.Note;
import my.org.notes.repository.NoteJpaRepository;
import my.org.notes.repository.UserJpaRepository;
import my.org.notes.service.NoteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NoteServiceImpl implements NoteService {
    NoteJpaRepository noteJpaRepository;
    UserJpaRepository userJpaRepository;

    @Override
    @Transactional
    public Optional<Long> addNote(Long userId, NoteRequest noteRequest) {
        var user = userJpaRepository.findById(userId);

        if (user.isEmpty())
            return Optional.empty();

        Note note = new Note();
        note.setTitle(noteRequest.getTitle());
        note.setText(noteRequest.getText());
        note.setUser(user.get());
        noteJpaRepository.save(note);

        return Optional.of(note.getId());
    }

    @Override
    @Transactional
    public Optional<Long> updateNote(Long userId, Long noteId, NoteRequest noteRequest) {
        Optional<Note> noteOpt = noteJpaRepository.findById(noteId);

        if (noteOpt.isEmpty() || !noteOpt.get().getUser().getId().equals(userId))
            return Optional.empty();

        var note = noteOpt.get();

        note.setTitle(noteRequest.getTitle());
        note.setText(noteRequest.getText());

        return Optional.of(noteId);
    }

    @Override
    public NoteDto getNote(Long userId, Long noteId) {
        var note = noteJpaRepository.findById(noteId).orElseThrow(() -> new NoSuchNoteException("Нет заметки с id %s".formatted(noteId)));

        if (!note.getUser().getId().equals(userId))
            throw new UserNotOwnerException("user with id %s is not owner of note %s".formatted(userId, noteId));

        return new NoteDto(note.getId(), note.getText(), note.getText(), note.getCreatedAt());
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoteDto> getNotes(Long userId, String sortBy) {

        var user = userJpaRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "user with id %s not found".formatted(userId)
                        )
                );

        return user.getNotes().stream()
                .sorted(noteComparator(sortBy))
                .map(Note::toDto)
                .toList();
    }

    @Override
    public void deleteNote(Long userId, Long noteId) {
        var note = noteJpaRepository.findById(noteId).orElseThrow();

        if (!note.getUser().getId().equals(userId))
            throw new UserNotOwnerException("user with id %s is not owner of note %s".formatted(userId, noteId));

        noteJpaRepository.delete(note);
    }

    private Comparator<Note> noteComparator(String sortBy) {
        return switch (sortBy) {
            case "title" ->
                    Comparator.comparing(
                            Note::getTitle,
                            String.CASE_INSENSITIVE_ORDER
                    );
            case "createdAt" ->
                    Comparator.comparing(Note::getCreatedAt);
            default ->
                    Comparator.comparing(Note::getId);
        };
    }
}
