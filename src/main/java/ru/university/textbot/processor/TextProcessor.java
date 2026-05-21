package ru.university.textbot.processor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TextProcessor {

    public static String sortLetters(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }

        String cleaned = input.replaceAll("[^a-zA-Zа-яА-Я]", "");

        if (cleaned.isEmpty()) {
            return "⚠️ В сообщении нет букв для сортировки!";
        }

        List<Character> chars = new ArrayList<>();
        for (char c : cleaned.toCharArray()) {
            chars.add(c);
        }

        Collections.sort(chars);

        StringBuilder result = new StringBuilder();
        for (char c : chars) {
            result.append(c);
        }

        return result.toString();
    }

    public static String formatResponse(String userMessage, String sortedResult) {
        return " Исходное сообщение: \"" + userMessage + "\"\n\n" +
                " Отсортированные буквы:\n" + sortedResult + "\n\n" +
                "! (Пробелы и знаки препинания удалены)";
    }
}