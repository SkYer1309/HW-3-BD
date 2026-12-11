package com.starbank.recommendationservice.bot;

import com.starbank.recommendationservice.dto.RecommendationDto;
import com.starbank.recommendationservice.dto.UserRecommendationResponse;
import com.starbank.recommendationservice.repository.RecommendationRepository;
import com.starbank.recommendationservice.repository.UserInfo;
import com.starbank.recommendationservice.service.RecommendationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;
/**
 * Telegram-бот для получения рекомендаций.
 * Обрабатывает команды /start и /recommend.
 */
@Component
public class TelegramBot extends TelegramLongPollingBot {

    private final RecommendationService recommendationService;
    private final RecommendationRepository recommendationRepository;

    @Value("${telegram.bot.username}")
    private String botUsername;

    public TelegramBot(
            @Value("${telegram.bot.token}") String botToken,
            RecommendationService recommendationService,
            RecommendationRepository recommendationRepository) {
        super(botToken);
        this.recommendationService = recommendationService;
        this.recommendationRepository = recommendationRepository;
    }
    /**
     * Возвращает username бота.
     *
     * @return username бота из конфигурации
     */
    public String getBotUsername() { return botUsername; }
    /**
     * Обрабатывает входящие обновления от Telegram.
     *
     * @param update объект обновления от Telegram API
     */
    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();

            if (messageText.equals("/start")) {
                sendStartMessage(chatId);
            } else if (messageText.startsWith("/recommend ")) {
                String username = messageText.substring("/recommend ".length()).trim();
                handleRecommendCommand(chatId, username);
            } else {
                sendMessage(chatId, "Неизвестная команда. Используйте /start для справки.");
            }
        }
    }

    private void sendStartMessage(long chatId) {
        String helpText = "Здравствуйте! Я бот рекомендаций Star Bank.\n\n" +
                "Доступные команды:\n" +
                "/start - Показать эту справку\n" +
                "/recommend username - Получить рекомендации для пользователя\n\n" +
                "Пример: /recommend Иванов";
        sendMessage(chatId, helpText);
    }

    private void handleRecommendCommand(long chatId, String username) {
        try {
            List<UserInfo> users = recommendationRepository.findUsersByNameOrUsername(username);

            if (users.size() != 1) {
                sendMessage(chatId, "Пользователь не найден");
                return;
            }

            UserInfo user = users.get(0);
            UserRecommendationResponse response = recommendationService.getRecommendations(user.userId());

            StringBuilder sb = new StringBuilder();
            sb.append("Здравствуйте ").append(user.firstName()).append(" ").append(user.lastName()).append("\n");
            sb.append("Новые продукты для вас:\n");

            List<RecommendationDto> recommendations = response.getRecommendations();
            if (recommendations.isEmpty()) {
                sb.append("  • Пока нет новых рекомендаций\n");
            } else {
                for (RecommendationDto rec : recommendations) {
                    sb.append("  • ").append(rec.getName()).append("\n");
                }
            }

            sendMessage(chatId, sb.toString());

        } catch (Exception e) {
            sendMessage(chatId, "Произошла ошибка при обработке запроса");
        }
    }

    private void sendMessage(long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(text);
        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}