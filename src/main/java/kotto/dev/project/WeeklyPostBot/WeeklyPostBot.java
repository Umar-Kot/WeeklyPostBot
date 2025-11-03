package kotto.dev.project.WeeklyPostBot;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.chat.Chat;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.Set;


@Slf4j
@RequiredArgsConstructor
@Component
public class WeeklyPostBot implements LongPollingSingleThreadUpdateConsumer, SpringLongPollingBot {

    @Value("${bot.token}")
    private String botToken;

    @Value("${bot.username}")
    private String botUsername;

    private final String MESSAGE = "Test";

    private final ChatConfig chatConfig;

    private OkHttpTelegramClient telegramClient;

    @Override
    public String getBotToken() {
        return botToken;
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return this;
    }
    @PostConstruct
    public void initClient() {
        this.telegramClient = new OkHttpTelegramClient(botToken);
        log.info("Telegram client инициализирован для бота {}", botUsername);
    }

    @Override
    public void consume(Update update) {
        if (update == null || !update.hasMessage() || update.getMessage().getChat() == null) return;
        Chat chat = update.getMessage().getChat();
        String chatId = chat.getId().toString();
        String text = update.getMessage().getText();

        String chatType = chat.getType().toLowerCase();
        if (("group".equals(chatType) || "supergroup".equals(chatType)) && !chatConfig.getAllChats().contains(chatId)) {
            chatConfig.addChat(chatId);
            try {
                sendMessage(chatId, "Бот добавлен в группу! Объявления будут приходить еженедельно.");
            } catch (TelegramApiException e) {
                throw new RuntimeException(e);
            }
        }
        if ("/start".equalsIgnoreCase(text)) {
            try {
                sendMessage(chatId, "Бот готов! Добавьте меня в группу для автоматической регистрации.");
            } catch (TelegramApiException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void sendMessage(String chatId, String message) throws TelegramApiException {
        SendMessage sendMessage = SendMessage.builder()
                .chatId(chatId)
                .text(message)
                .build();
        telegramClient.execute(sendMessage);
        log.info("Сообщение успешно отправлено в {}", chatId);
    }

    @Scheduled(fixedRate = 10000)
    public void sendWeeklyAd() throws TelegramApiException {
        Set<String> chats = chatConfig.getAllChats();
        if (chats.isEmpty()) {
            log.info("Нет групп для отправки еженедельного объявления");
            return;
        }
        for (String chatId : chats) {
            sendMessage(chatId, MESSAGE);
        }
        log.info("Еженедельное объявление отправлено в {} групп(ы)", chats.size());
    }
}
