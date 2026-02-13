package my.org.notes.repository;

import my.org.notes.model.Note;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteJpaRepository extends JpaRepository<Note, Long> {
}
