## User

POST /api/v1/user/create — создать пользователя

POST /api/v1/user/login — логин пользователя

## Note

POST /api/v1/note — создать заметку

PUT /api/v1/note/{noteId} — обновить заметку

GET /api/v1/note/{noteId} — получить заметку

GET /api/v1/note/all — получить все заметки пользователя

DELETE /api/v1/note/{noteId} — удалить заметку




# ViewState
Пользователь открывает форму создания заметки (GET /create)

Сервер создаёт ViewState:

CreateNoteViewState state = new CreateNoteViewState();
state.setDraft(new NoteRequest("", ""));


ViewState хранится на сервере в HttpSession

Сервер отдаёт браузеру JSESSIONID в куке, чтобы помнить эту сессию

Пользователь вводит заголовок и текст и нажимает «Далее» (POST /create/preview)

Браузер отправляет JSESSIONID в куке

Сервер находит нужную сессию

Берёт ViewState из Session, обновляет его новым draft из формы

Показывает страницу подтверждения с данными из ViewState

Пользователь подтверждает заметку (POST /create/commit)

Сервер снова берёт ViewState из Session

Сохраняет данные в базу (noteService.addNote)

Очищает ViewState из Session

