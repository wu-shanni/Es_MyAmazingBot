package com.scuola.telegram.bot;

import com.scuola.telegram.config.ConfigurationManager;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class MyAmazingBot implements LongPollingSingleThreadUpdateConsumer {

    private final TelegramClient telegramClient;

    public MyAmazingBot(String botToken) {
        this.telegramClient = new OkHttpTelegramClient(botToken);
    }

    @Override
    public void consume(Update update) {
        // 1. Gestione dei messaggi di testo in ingresso
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            String firstName = update.getMessage().getFrom().getFirstName();
            String botUsername = ConfigurationManager.getInstance().getBotUsername();

            switch (messageText) {
                case "/start" -> sendText(chatId,
                        "Ciao " + firstName + "! 👋 Benvenuto su @" + botUsername + " (v10.3.0)!");
                case "/help"  -> sendText(chatId,
                        "📚 Comandi disponibili:\n/start - Messaggio di benvenuto\n/info - Dettagli tecnici\n/menu - Tastiera interattiva");
                case "/info"  -> sendText(chatId,
                        "🤖 Powered by Java 25 + Maven + TelegramBots 10.3.0 + .env Singleton!");
                case "/menu"  -> sendInlineMenu(chatId);
                default       -> sendText(chatId, "Echo: " + messageText);
            }
        }
        // 2. Gestione del click sui bottoni della tastiera Inline
        else if (update.hasCallbackQuery()) {
            String callbackData = update.getCallbackQuery().getData();
            long chatId = update.getCallbackQuery().getMessage().getChatId();
            String callbackId = update.getCallbackQuery().getId();

            // Rimuove lo stato di caricamento dal pulsante su Telegram
            try {
                telegramClient.execute(AnswerCallbackQuery.builder()
                        .callbackQueryId(callbackId)
                        .build());
            } catch (TelegramApiException e) {
                e.printStackTrace();
            }

            if ("CHECK_STATUS".equals(callbackData)) {
                sendText(chatId, "🟢 Sistema operativo! Token caricato correttamente da .env.");
            }
        }
    }

    private void sendText(long chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .build();
        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private void sendInlineMenu(long chatId) {
        InlineKeyboardButton docsBtn = InlineKeyboardButton.builder()
                .text("📖 Docs v10.3.0")
                .url("https://rubenlagus.github.io/TelegramBotsDocumentation/getting-started.html")
                .build();

        InlineKeyboardButton statusBtn = InlineKeyboardButton.builder()
                .text("⚡ Stato Bot")
                .callbackData("CHECK_STATUS")
                .build();

        InlineKeyboardMarkup keyboard = InlineKeyboardMarkup.builder()
                .keyboardRow(new InlineKeyboardRow(docsBtn, statusBtn))
                .build();

        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text("Scegli un'opzione dal menu interattivo:")
                .replyMarkup(keyboard)
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}