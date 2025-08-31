package com.dgjergji.wordle.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * logic mechanism for checking a guess against the actual goal word.
 *
 * Alogrithm:
 *   * First pass marks the exact-position matches (green).
 *   * Count unmatched letters from the goal and store them in an alphabetical array.
 *   * For remaining guess positions, mark as EXISTS (yellow) only if the goal still has occurrences of that letter, in existing case a decrement occurs.
 *
 * Usage:
 *   List<LetterFeedback> feedback = WordleService.checkGuess("water", "otter");
 */

public final class WordleService {

    public enum Result {
        CORRECT,    //correct letter in correct position (green)
        EXISTS,    //letter exists but different position (yellow)
        WRONG      //letter not in the word (gray)
    }

    // simple data record to hold letter and its result from checkGuess method and passed back to the user
    public static record LetterFeedback(char letter, Result result) {
        @Override
        public String toString() {
            return letter + ":" + result;
        }
    }

    private WordleService() { } // don't allow creation of instances

    // compute feedback for a given guess
    public static List<LetterFeedback> checkGuess(String goalStr, String guessStr) {
        // some validations
        if (goalStr == null || guessStr == null) {
            throw new IllegalArgumentException("goal and guess words must be non-null");
        }
        String goal = goalStr.toLowerCase(Locale.ROOT);
        String guess = guessStr.toLowerCase(Locale.ROOT);
        if (goal.length() != guess.length()) {
            throw new IllegalArgumentException("goal and guess words must have same length");
        }

        int n = goal.length();
        List<LetterFeedback> results = new ArrayList<>(Collections.nCopies(n, null)); // do a null-initialized list
        int[] goalLetters = new int[26]; //26 cells for a-z letter counts (i assumed its for English words only)

        // First pass: mark exact matches and collect counts of non-matching goal word letters.
        for (int i = 0; i < n; i++) {
            char goalChar = goal.charAt(i);
            char guessChar = guess.charAt(i);

            if (goalChar == guessChar) { // exact match here
                results.set(i, new LetterFeedback(guessChar, Result.CORRECT));
            } else {
                // not exact, keep the letter of goal word since it can be yellow letter on the guess
                if (goalChar >= 'a' && goalChar <= 'z')
                    goalLetters[goalChar - 'a']++; //increment to get the count of this letter in the goal word
            }
        }

        // filter for non-exact matches and mark EXISTS/WRONG using the goalLetters array
        for (int i = 0; i < n; i++) {

            if (results.get(i) != null && results.get(i).result == Result.CORRECT) { // validator, if correct from previous pass, skip
                continue;
            }

            char guessChar = guess.charAt(i);
            // extra layer of protection for weird input: guess containing letter not in a-z, treat as WRONG (absent)
            if (guessChar < 'a' || guessChar > 'z') {
                results.set(i, new LetterFeedback(guessChar, Result.WRONG));
                continue;
            }

            int letterIdx = guessChar - 'a';
            if (goalLetters[letterIdx] > 0) {
                // if there are remaining letters of this letter in the goal, mark as EXISTS
                results.set(i, new LetterFeedback(guessChar, Result.EXISTS));
                goalLetters[letterIdx]--;
            } else {
                // no (remaining) letters for this one, mark as WRONG
                results.set(i, new LetterFeedback(guessChar, Result.WRONG));
            }
        }

        // returning read-only list for safety
        return List.copyOf(results);
    }
}
