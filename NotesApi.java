import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * notes-service: простой API для заметок.
 * Заметки хранятся в памяти (после перезапуска контейнера список очищается).
 *
 * GET  /health  - проверка, что сервис работает
 * GET  /notes   - список всех заметок
 * POST /notes   - добавить заметку, тело: {"title":"...","text":"..."}
 */
public class NotesApi {

    // Одна заметка
    record Note(int id, String title, String text) {}

    private static final List<Note> NOTES = new ArrayList<>();
    private static int nextId = 1;

    public static void main(String[] args) throws IOException {
        int port = 8080;
        // слушаем на 0.0.0.0, чтобы к API можно было достучаться снаружи контейнера
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);

        server.createContext("/health", NotesApi::handleHealth);
        server.createContext("/notes", NotesApi::handleNotes);

        server.start();
        System.out.println("notes-service started on port " + port);
    }

    private static void handleHealth(HttpExchange ex) throws IOException {
        System.out.println(ex.getRequestMethod() + " /health");
        send(ex, 200, "{\"status\":\"ok\"}");
    }

    private static void handleNotes(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        System.out.println(method + " /notes");

        if (method.equals("GET")) {
            send(ex, 200, notesToJson());
        } else if (method.equals("POST")) {
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String title = readField(body, "title");
            String text = readField(body, "text");
            if (title == null || title.isBlank()) {
                send(ex, 400, "{\"error\":\"title is required\"}");
                return;
            }
            Note note;
            synchronized (NOTES) {
                note = new Note(nextId++, title, text == null ? "" : text);
                NOTES.add(note);
            }
            send(ex, 201, noteToJson(note));
        } else {
            send(ex, 405, "{\"error\":\"method not allowed\"}");
        }
    }

    // достаём значение поля из простого JSON вида {"title":"..."}
    private static String readField(String json, String field) {
        Matcher m = Pattern.compile("\"" + field + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        return m.find() ? m.group(1) : null;
    }

    private static String notesToJson() {
        StringBuilder sb = new StringBuilder("[");
        synchronized (NOTES) {
            for (int i = 0; i < NOTES.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(noteToJson(NOTES.get(i)));
            }
        }
        return sb.append("]").toString();
    }

    private static String noteToJson(Note n) {
        return "{\"id\":" + n.id() + ",\"title\":\"" + n.title() + "\",\"text\":\"" + n.text() + "\"}";
    }

    private static void send(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
