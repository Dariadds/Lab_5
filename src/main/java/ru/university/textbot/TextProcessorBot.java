package ru.university.textbot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.university.textbot.config.BotConfig;
import ru.university.textbot.processor.TextProcessor;
import okhttp3.OkHttpClient;
import java.util.concurrent.TimeUnit;

public class TextProcessorBot implements LongPollingSingleThreadUpdateConsumer {

    private static final Logger logger = LoggerFactory.getLogger(TextProcessorBot.class);
    private final TelegramClient telegramClient;

    public TextProcessorBot() {
        // Настройка прокси (оставьте как есть, если нужно)
        System.setProperty("socksProxyHost", "127.0.0.1");
        System.setProperty("socksProxyPort", "10808");

        // Создаем HTTP клиент с увеличенными таймаутами
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();

        // Инициализируем Telegram клиент
        this.telegramClient = new OkHttpTelegramClient(okHttpClient, BotConfig.BOT_TOKEN);

        logger.info("✅ Бот инициализирован (сортировка букв в алфавитном порядке)");
    }

    @Override
    public void consume(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String userMessage = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            String userName = update.getMessage().getFrom().getFirstName();

            logger.info("💬 Сообщение от {}: {}", userName, userMessage);

            String response;

            if (userMessage.equals("/start")) {
                response = "Привет, " + userName + "! 🤖\n\n" +
                        "Я бот, который сортирует буквы в алфавитном порядке!\n\n" +
                        "📌 Как я работаю:\n" +
                        "• Отправь мне любое текстовое сообщение\n" +
                        "• Я удалю все пробелы и знаки препинания\n" +
                        "• Отсортирую буквы в алфавитном порядке\n\n" +
                        "📝 Пример:\n" +
                        "\"программист\" → \"агммноррпист\"\n\n" +
                        "Просто напиши мне что-нибудь!";

            } else if (userMessage.equals("/help")) {
                response = "📖 Помощь:\n\n" +
                        "• Отправь текст для сортировки букв\n" +
                        "• Бот удалит пробелы и знаки препинания\n" +
                        "• Отсортирует буквы по алфавиту\n\n" +
                        "Примеры:\n" +
                        "\"привет мир\" → \"веимпррт\"\n" +
                        "\"hello world\" → \"dehllloorw\"\n" +
                        "\"программист\" → \"агммноррпист\"\n\n" +
                        "Команды:\n" +
                        "/start - начать работу\n" +
                        "/help - эта справка";

            } else {
                // Сортируем букв
                String sortedLetters = TextProcessor.sortLetters(userMessage);
                response = TextProcessor.formatResponse(userMessage, sortedLetters);
                logger.info("🔤 Сортировка: {} → {}", userMessage, sortedLetters);
            }

            SendMessage reply = SendMessage.builder()
                    .chatId(chatId)
                    .text(response)
                    .build();

            try {
                telegramClient.execute(reply);
                logger.info("✅ Ответ отправлен пользователю {}", chatId);
            } catch (TelegramApiException e) {
                logger.error("❌ Ошибка отправки сообщения: {}", e.getMessage(), e);
            }
        }
    }
}