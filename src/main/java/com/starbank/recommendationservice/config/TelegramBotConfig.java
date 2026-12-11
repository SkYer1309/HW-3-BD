package com.starbank.recommendationservice.config;

import com.starbank.recommendationservice.bot.TelegramBot;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
/**
 * Конфигурация Telegram-бота.
 * Регистрирует бота в TelegramBotsApi.
 */
@Configuration
public class TelegramBotConfig {

    /**
     * Создаёт и регистрирует TelegramBotsApi с ботом.
     *
     * @param bot экземпляр TelegramBot
     * @return зарегистрированный TelegramBotsApi
     * @throws TelegramApiException если не удалось зарегистрировать бота
     */
    @Bean
    public TelegramBotsApi telegramBotsApi(TelegramBot bot) throws TelegramApiException {
        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        botsApi.registerBot(bot);
        return botsApi;
    }
}