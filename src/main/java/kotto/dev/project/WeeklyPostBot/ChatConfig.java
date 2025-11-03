package kotto.dev.project.WeeklyPostBot;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@Service
public class ChatConfig {
    @Value("${chat.storage.path:chats.json}")
    private String filePath;

    private final Set<String> chatIds = new HashSet<>();
    private final Gson gson = new Gson();

    @PostConstruct
    public void loadChats() {
        Path path = Paths.get(filePath);
        if (Files.exists(path)) {
            try (FileReader reader = new FileReader(path.toFile())) {
                Type type = new TypeToken<Set<String>>() {}.getType();
                Set<String> loaded = gson.fromJson(reader, type);
                if (loaded != null) {
                    chatIds.addAll(loaded);
                    log.info("Загружено {} чатов из файла {}", chatIds.size(), filePath);
                }
            } catch (IOException e) {
                log.error("Ошибка загрузки чатов: {}", e.getMessage(), e);
            }
        } else {
            log.info("Файл чатов не найден ({}), список пуст", filePath);
        }
    }

    public synchronized void addChat(String chatId) {
        if (chatIds.add(chatId)) {
            saveChats();
            log.info("Добавлен новый чат: {}", chatId);
        }
    }

    public Set<String> getAllChats() {
        return new HashSet<>(chatIds);
    }

    @PreDestroy
    public void saveChats() {
        try (FileWriter writer = new FileWriter(filePath)) {
            gson.toJson(chatIds, writer);
            log.info("Сохранено {} чатов в файл {}", chatIds.size(), filePath);
        } catch (IOException e) {
            log.error("Ошибка сохранения чатов: {}", e.getMessage(), e);
        }
    }
}
