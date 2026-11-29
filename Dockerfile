# ---------- Этап 1: сборка (компилируем Java-код) ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /src
COPY NotesApi.java .
RUN javac -d /out NotesApi.java

# ---------- Этап 2: запуск (лёгкий образ только с JRE) ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /out .
EXPOSE 8080
CMD ["java", "-cp", "/app", "NotesApi"]
