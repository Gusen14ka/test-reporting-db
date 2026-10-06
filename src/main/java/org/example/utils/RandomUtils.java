package org.example.utils;

import org.example.data.ConfigManager;
import org.example.logger.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;


public final class RandomUtils {
    private static final String LOG_NAME = "RandomUtils";

    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";

    private RandomUtils() {
    }

    public static String generateString() {
        return generateString(List.of(LOWERCASE, UPPERCASE, DIGITS),
                ConfigManager.getInstance().getCustomConfigSchema().randomStringLength());
    }

    public static String generateString(List<String> charSets, int len) {
        Log.write(LOG_NAME, "Generating Random String");
        if (charSets == null || charSets.isEmpty()) {
            throw new IllegalArgumentException("Character sets must not be empty");
        }

        if (len < charSets.size()) {
            throw new IllegalArgumentException(
                    "Length must be at least the number of character sets"
            );
        }

        String allCharacters = String.join("", charSets);
        List<Character> result = new ArrayList<>();

        for (String charSet : charSets) {
            if (charSet == null || charSet.isEmpty()) {
                throw new IllegalArgumentException(
                        "Character sets must not contain empty strings"
                );
            }

            result.add(charSet.charAt(
                    ThreadLocalRandom.current().nextInt(charSet.length())
            ));
        }

        for (int i = result.size(); i < len; i++) {
            result.add(allCharacters.charAt(
                    ThreadLocalRandom.current().nextInt(allCharacters.length())
            ));
        }

        Collections.shuffle(result, ThreadLocalRandom.current());

        StringBuilder string = new StringBuilder(len);
        for (char character : result) {
            string.append(character);
        }

        return string.toString();
    }

    public static int getRandomInt(int min, int max) {
        Log.write(LOG_NAME, "Getting random number");
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }
}
