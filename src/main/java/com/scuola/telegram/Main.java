package com.scuola.telegram;


//8845761560:AAH5gtoHVs5Ge-uT14Ox16QwzrbEybzw88A


import com.scuola.telegram.bot.MyAmazingBot;
import com.scuola.telegram.config.ConfigurationManager;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;

public class
Main {
    public static void main(String[] args) {
        // Recuperiamo il token dal file .env tramite il Singleton ConfigurationManager
        ConfigurationManager config = ConfigurationManager.getInstance();
        String botToken = config.getBotToken();

        // Blocco try-with-resources ufficiale (TelegramBots v10.3.0)
        // Garantisce la chiusura pulita dei thread e delle connessioni allo stop
        try (TelegramBotsLongPollingApplication botsApplication = new TelegramBotsLongPollingApplication()) {

            // Registriamo il nostro bot nel motore Long Polling
            botsApplication.registerBot(botToken, new MyAmazingBot(botToken));

            System.out.println("✅ Bot @" + config.getBotUsername() + " avviato con successo (v10.3.0)!");

            // Mantiene il thread principale attivo in ascolto
            Thread.currentThread().join();
        } catch (Exception e) {
            System.err.println("❌ Errore durante l'esecuzione del bot:");
            e.printStackTrace();
        }
    }
}