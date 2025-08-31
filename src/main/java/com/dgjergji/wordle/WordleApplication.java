package com.dgjergji.wordle;

import com.dgjergji.wordle.service.WordList;
import com.dgjergji.wordle.service.WordleService;
import com.dgjergji.wordle.service.WordleService.LetterFeedback;
import com.dgjergji.wordle.service.WordleService.Result;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

/**
 * This is the main class of the project. It implements a simple command-line to run the Wordle game
 */
@SpringBootApplication
public class WordleApplication {

    public static void main(String[] args) {
        SpringApplication.run(WordleApplication.class, args);
    }

    // this bean runs after Spring Boot context starts
    @Bean
    @ConditionalOnProperty(name = "wordle.cli.enabled", havingValue = "true", matchIfMissing = true)
    public CommandLineRunner run(WordList wordList) {
        return args -> {
            printIntro();

            List<String> words = wordList.loadWords(); //load our word list

            if (words.isEmpty()) {
                System.out.println("Error: Word list is empty or missing");
                return;
            }

            // game mechanics
            Random random = new Random();
            Scanner scanner = new Scanner(System.in);
            boolean activeGame = true;

            // allow multiple games in one run
            while (activeGame) {
                String goalWord = words.get(random.nextInt(words.size())).toLowerCase(Locale.ROOT); //choose a random word from the word list
                final int MAX_GUESSES = 5;
                int numAttempts = 0;
                boolean solved = false;

                // actual game
                while (numAttempts < MAX_GUESSES) {
                    System.out.printf("Attempt %d/%d. Enter a 5 letter word guess (or type 'exit' to quit): ", numAttempts + 1, MAX_GUESSES);
                    String raw = scanner.nextLine();
                    if (raw == null) {
                        System.out.println("\nInput closed. Exiting the game.");
                        return;
                    }

                    String guess = raw.trim().toLowerCase(Locale.ROOT);
					// allowing to exit at any stage
                    if (guess.equalsIgnoreCase(	"exit")) {
                        System.out.println("Exiting. Goodbye!");
                        return;
                    }
                    // required input: 5 lowercase letters (a-z), preffered allMatch due to short circuiting being faster than regex
                    if (guess.length() != 5 || !guess.chars().allMatch(ch -> ch >= 'a' && ch <= 'z')) {
                        System.out.println("Invalid guess: please enter exactly 5 letters (a–z).");
                        continue; // don't count as an attempt
                    }

                    numAttempts++;

                    // use the pure logic class to compute feedback (this keeps logic testable)
                    List<LetterFeedback> feedback = WordleService.checkGuess(goalWord, guess);
                    printFeedbackWithAnsi(guess, feedback);

                    if (hasWon(feedback)) {
						System.out.println("Congratulations, you guessed the word!");
						solved = true;
						break;
					}

					// show remaining attempts in case of not solved yet
					int remaining = MAX_GUESSES - numAttempts;
					if (remaining > 0) {
						String attemptsWord = "attempts";
						if (remaining == 1) {
                        	attemptsWord = "attempt";
                        }
						System.out.printf("Not correct yet. You have %d %s left.%n", remaining, attemptsWord);
                    }
                } // game finished

                if (!solved) {
                    System.out.println("You ran out of guesses. The word was: " + goalWord.toUpperCase());
                }

                // ask for a new game
                System.out.print("Play again? (y/N): ");
                String againFlag = scanner.nextLine();
                if (againFlag == null) { //anything other than 'y' or 'yes' is counting as no
                    activeGame = false;
                } else {
                    againFlag = againFlag.trim().toLowerCase(Locale.ROOT);
                    activeGame = againFlag.equals("y") || againFlag.equals("yes");
                }
                System.out.println();
            }

            System.out.println("Thanks for playing Wordle in CMD. Goodbye!");
        };
    }

    // simple  intro for the game
    private static void printIntro() {
        System.out.println("------------- Wordle (CLI Edition) -------------");
        System.out.println("Rules:");
        System.out.println(" - You have five guesses to find the 5-letter goal word.");
        System.out.println(" - After each guess you will see a feedback:");
        System.out.println("     * If letter has green background, it exists and in the correct position.");
        System.out.println("     * If letter has yellow background, it exists in the word but in a different position.");
        System.out.println("     * If letter has no background, it does not exist in the word .");
        System.out.println(" - The yellow (existing) feedback follows the Wordle duplicate-letter rule: it will not mark more occurrences than the goal word actually contains.");
        System.out.println(" - You are allowed to guess words not in the provided word list.");
        System.out.println("Type 'exit' at any prompt to quit the program.\n");
    }

	// print feedback using ANSI background colors (all modern terminals support this)
    private static void printFeedbackWithAnsi(String guess, List<LetterFeedback> feedback) {
        // needed ascii codes for colors of  Wordle
        final String ANSI_RESET  = "\u001B[0m"; // needed to reset colors after each letter
        final String ANSI_GREEN  = "\u001B[42m"; // 42 is green bg
        final String ANSI_YELLOW = "\u001B[43m"; // 43 is yellow bg
        final String ANSI_BLACK  = "\u001B[30m"; // 30 is black fg

    try {
        for (int i = 0; i < guess.length(); i++) {
            LetterFeedback letterResult = feedback.get(i);
            char upper = Character.toUpperCase(letterResult.letter());

            switch (letterResult.result()) {
                case CORRECT:
                    System.out.print(ANSI_GREEN + ANSI_BLACK + " " + upper + " " + ANSI_RESET + " ");
                    break;
                case EXISTS:
                    System.out.print(ANSI_YELLOW + ANSI_BLACK + " " + upper + " " + ANSI_RESET + " ");
                    break;
                case WRONG:
                default:
                    // no background in case of wrong letter
                    System.out.print(" " + upper + "  ");
                    break;
            }
            System.out.flush();
        }
        System.out.println();
        System.out.println("Meaning: green=correct, yellow=exists, plain=wrong"); //aditional info for the user
        }catch (Exception e) {
            System.out.println("Error printing feedback: " + e.getMessage());
        }
    }

	private static boolean hasWon(List<LetterFeedback> feedback) {
        for (LetterFeedback letter : feedback) {
            if (letter.result() != Result.CORRECT) 
                return false;
        }
        return true;
    }
}
