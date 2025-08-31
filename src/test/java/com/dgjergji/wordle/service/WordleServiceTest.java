package com.dgjergji.wordle.service;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

// unit testing for checkGuess focusing on duplicate letter behavior

class WordleServiceTest {

    private List<WordleService.Result> mapResults(List<WordleService.LetterFeedback> fb) { 
        return fb.stream().map(WordleService.LetterFeedback::result).toList(); //converting to list of results for easier assertions
    }

    @Test
    void water_and_otter_no_yellow_for_duplicate_letter() {
        // goal: water, guess : otter
        // desired output: WRONG, WRONG (since the only T is matched at 3rd position), CORRECT (the correct T), CORRECT, CORRECT
        List<WordleService.LetterFeedback> fb = WordleService.checkGuess("water", "otter");
        List<WordleService.Result> results = mapResults(fb);

        assertEquals(List.of(
                WordleService.Result.WRONG,
                WordleService.Result.WRONG,
                WordleService.Result.CORRECT,
                WordleService.Result.CORRECT,
                WordleService.Result.CORRECT
        ), results);
    }

    @Test
    void apple_and_alley_duplicate_handling_existing_one() {
        // goal: apple, guess : alley
        // desired output:: CORRECT, EXISTS, WRONG (no more L left only the first must be yellow), EXISTS, WRONG
        List<WordleService.LetterFeedback> fb = WordleService.checkGuess("apple", "alley");
        List<WordleService.Result> results = mapResults(fb);

        assertEquals(List.of(
                WordleService.Result.CORRECT,
                WordleService.Result.EXISTS,
                WordleService.Result.WRONG,
                WordleService.Result.EXISTS,
                WordleService.Result.WRONG
        ), results);
    }

    @Test
    void all_correct() {
        List<WordleService.LetterFeedback> fb = WordleService.checkGuess("paper", "paper");
        List<WordleService.Result> results = mapResults(fb);

        assertEquals(List.of(
                WordleService.Result.CORRECT,
                WordleService.Result.CORRECT,
                WordleService.Result.CORRECT,
                WordleService.Result.CORRECT,
                WordleService.Result.CORRECT
        ), results);
    }

    @Test
    void nonLetterCharactersAreWrong() {
        // non letter in guess should be treated as WRONG
        List<WordleService.LetterFeedback> fb = WordleService.checkGuess("apple", "2025!");
        List<WordleService.Result> results = mapResults(fb);

        assertEquals(WordleService.Result.WRONG, results.get(0));
    }
}
