package com.dgjergji.wordle.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

//Loads the word list from filepath resource "/words.txt", returns them on lowercase and ASCII coded
@Component
public class WordList {

    private static final String WORDS_FILE = "/words.txt";
    private static final Logger log = LoggerFactory.getLogger(WordList.class);

    public List<String> loadWords() {
        try (InputStream in = getClass().getResourceAsStream(WORDS_FILE)) {
            if (in == null) {
                log.error("Words file not found: {}", WORDS_FILE);
                throw new IllegalStateException("Missing words resource: " + WORDS_FILE);
            }
            try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                return r.lines()
                        .map(String::trim)
                        .filter(d -> !d.isBlank())
                        .map(d -> d.toLowerCase(Locale.ROOT))
                        .filter(d -> d.length() == 5 && d.chars().allMatch(ch -> ch >= 'a' && ch <= 'z')) //extra validaton for non-ascii words in addition to application logic
                        .toList(); //its unmodifiable (for safety)
            }
        } catch (IOException e) {
            throw new java.io.UncheckedIOException("Failed to load words from resource " + WORDS_FILE, e);
        }
    }
}
