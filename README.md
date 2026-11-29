# notes-service

Простое API для заметок на Java (без внешних библиотек, только стандартный JDK).
Заметки хранятся в памяти: после перезапуска контейнера список очищается.

## Endpoints

| Метод | Путь      | Описание                                         |
|-------|-----------|--------------------------------------------------|
| GET   | /health   | Проверка работоспособности                       |
| GET   | /notes    | Список всех заметок                              |
| POST  | /notes    | Добавить заметку: `{"title":"...","text":"..."}` |

## Запуск локально (без Docker)

Нужен JDK 17 или новее.

```
java NotesApi.java
```

Проверка: http://localhost:8080/health

## Сборка и запуск в Docker

```
docker build -t notes-service .
docker run -d --name notes-service -p 8080:8080 notes-service
```

## Проверка

Контейнер работает:
```
docker ps
```

Запросы к API (в Windows PowerShell используйте `curl.exe`):
```
curl http://localhost:8080/health
curl -X POST http://localhost:8080/notes -H "Content-Type: application/json" -d "{\"title\":\"Первая\",\"text\":\"Привет\"}"
curl http://localhost:8080/notes
```

Логи контейнера:
```
docker logs notes-service
```

## Остановка и удаление
```
docker stop notes-service
docker rm notes-service
```
