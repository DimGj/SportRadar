# Wordle — CLI (Spring Boot, Java 21) 🎯

Small command-line implementation of the Wordle game.
I implemented this as a Spring Boot app (Java 21) even though a plain Java program would have been enough — I chose Spring Boot for Spring familiarity and this was a good constrained way to exercise Spring concepts (beans, component scanning, conditional beans, tests, resource loading).

---

## Quick status / goals 🚀

* Language: **Java 21**
* Build: **Maven** (project includes the Maven Wrapper `mvnw`/`mvnw.cmd`)
* Framework: **Spring Boot 3.5.5** (used minimally for wiring & test support)
* Game: Command-line Wordle (5-letter words, 5 attempts, Wordle duplicate letter rules)
* Tests: JUnit 5 unit tests check the guessing logic (including duplicate-letter edge cases)
* No network activity at runtime. Word list is a local resource (`src/main/resources/words.txt`).

---

## Run / build instructions 🛠️

### Build & run tests

Windows (PowerShell):

```powershell
cd wordle
.\mvnw.cmd clean test
```

macOS / Linux:

```bash
cd wordle
./mvnw clean test
```

### Run the CLI (development)

Run with Spring Boot (starts the CLI):

```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

### Run without the CLI (useful for tests or CI)

The interactive CLI is implemented as a Spring `CommandLineRunner` bean which is **conditional** on a property. To explicitly disable it:

* Command-line:

```bash
# pass as an argument to spring-boot:run
.\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments=--wordle.cli.enabled=false
```

When disabled (e.g. in tests) the application context will start but the interactive runner will not be created — important so tests don't hang waiting for user input.

---

## Project tech stack 🧰

* Java 21
* Spring Boot 3.5.x
* Maven (wrapper included)
* JUnit 5 (`spring-boot-starter-test`)
* SLF4J/Logback (logging via Spring Boot starter)

---

## Files implemented (overview & details) 📁

Below are the main files I added/modified and what each does. File paths are relative to `src/main/java` or `src/main/resources`.

### 1. `com.dgjergji.wordle.WordleApplication`

**Path:** `src/main/java/com/dgjergji/wordle/WordleApplication.java`

**Purpose:** Main application class. Contains:

* `public static void main(String[] args)` — standard Spring Boot entry.
* A `@Bean` method that returns a `CommandLineRunner` which runs the interactive CLI (game loop).
* The CLI code: prints an intro, picks a random word from `WordList`, reads user guesses from `System.in`, calls `WordleService.checkGuess(...)` for feedback, prints colored or fallback feedback, and handles replay/exit logic.
* The `CommandLineRunner` bean is annotated with:

  ```java
  @ConditionalOnProperty(name="wordle.cli.enabled", havingValue="true", matchIfMissing=true)
  ```

  so the interactive runner is active by default, but tests or runs can disable it with `wordle.cli.enabled=false`.

**Notes / important behavior**

* Input is normalized with `toLowerCase(Locale.ROOT)`.
* Guess validation: only accepts 5 letter ASCII `a-z` guesses (rejects other inputs with message and lets user retry).
* Feedback printing supports ANSI colors (green/yellow). Which is supported in all modern terminals.
* Uses `WordleService` to calculate each letter feedback (keeps logic testable and separate from IO).

---

### 2. `com.dgjergji.wordle.service.WordleService`

**Path:** `src/main/java/com/dgjergji/wordle/service/WordleService.java`

**Purpose:** Pure game logic, compares a guess to the goal word and returns for each letter feedback.

**Key design**

* `public enum Result { CORRECT, EXISTS, WRONG }` —> CORRECT = green, EXISTS = yellow, WRONG = absent/gray.
* `public static record LetterFeedback(char letter, Result result)` — immutable single-letter feedback record (gives `letter()` and `result()` accessors).
* `public static List<LetterFeedback> checkGuess(String goal, String guess)`:

  * Validates inputs (non-null, same length).
  * Implements the **two-pass algorithm**:

    1. First pass: mark direct position matches as `CORRECT` and collect counts of other letters in the secret.
    2. Second pass: for positions not already `CORRECT`, if the secret still contains unmatched occurrences of `guess[i]` mark `EXISTS` and decrement the count; else mark `WRONG`.
  * This ensures the duplicate-letter rule is enforced correctly (no more yellows than the secret actually contains).
  * Returns an **unmodifiable** result list.

**Why this separation**

* Makes logic easy to unit test without Spring or I/O.
* Ensures requirements like duplicate-letter handling are verifiable.

---

### 3. `com.dgjergji.wordle.service.WordleServiceTest`

**Path:** `src/test/java/com/dgjergji/wordle/service/WordleServiceTest.java`

**Purpose:** Unit tests for the `WordleService.checkGuess` logic.

**What it checks**

* Duplicate-letter rules (e.g., secret `water` and guess `otter` should not produce an extra yellow on the first `t`).
* Correct marking of `CORRECT`, `EXISTS`, and `WRONG`.
* Behavior when guess contains non-letter characters (treated as `WRONG` at that position).
* Some additional sanity tests: fully correct guess returns all `CORRECT`, simple mixes of EXISTS/WRONG are handled correctly.

---

### 4. `com.dgjergji.wordle.service.WordList`

**Path:** `src/main/java/com/dgjergji/wordle/service/WordList.java`

**Purpose:** Reads and loads to the game the local word list resource and returns a filtered list of valid 5-letter words.

**Behavior**

* Loads `/words.txt` from the local filepath (`src/main/resources/words.txt`).
* Trims lines, lower-cases with `Locale.ROOT`, filters out blank lines, keeps only 5-letter ASCII `a..z` words (defensive).
* Uses `Stream.toList()` (Java 16+) to return an unmodifiable list.
* Catches `IOException` and wraps/throws it as `UncheckedIOException` (fail-fast). Currently project throws on I/O errors to surface misconfiguration early.

---

### 5. `src/main/resources/words.txt`

**Path:** `src/main/resources/words.txt`

**Purpose:** The persisted word list (one word per line, lowercase).

* Contains 100 valid 5-letter ASCII word entries.
* Edit the file and add/remove words — one per line. Keep them 5 letters (the loader filters to 5 letter ASCII words only).
* You can provide a larger real-word list if you prefer.

---

## Supported requirments ✅

* **Five guesses**: CLI enforces `MAX_GUESSES = 5`.
* **5-letter words**: Input validation requires 5 letter guesses (letters `a`–`z`).
* **Feedback coloring/notation**: Correct position → green, exists elsewhere → yellow , not existing → no background depending on purely on terminal.
* **Duplicate-letter rule**: Implemented in `WordleService.checkGuess` (two-pass: mark exacts first, then consume unmatched secret letters when marking EXISTS). Unit tests validate this.
* **Unit test**: `WordleServiceTest` includes tests verifying the duplicate-letter behavior and other edge cases.
* **No network communication**: No networking libs or calls; word list is read locally from `words.txt`.
* **Word list in a text file**: `src/main/resources/words.txt`.
* **Quick introduction**: `WordleApplication.printIntro()` prints game rules and usage at startup.
* **Guesses not in wordlist allowed**: The CLI allows guesses not present in the word list (per instructions).

---

## Design notes 🧭

* **Separation of concerns**: Game logic (`WordleService`) is pure and testable; I/O/interaction is in `WordleApplication`. This keeps the testing parts separately and straightforward testing coverage.
* **Spring Boot**: Used for simple dependency injection and to demonstrate familiarity (components, beans, conditional beans, tests). The Spring overhead is minimal and the interactive runner is kept behind a property flag so tests aren’t blocked.
* **validation input & resource handling**: Word list loader filters input and the logic tolerates unexpected characters but marks them `WRONG`, keeping behavior defined.
* **Unclosed scanner**: intentionally is left unclosed the Scanner wrapper system.in because closing it also closes the global System.in stream and can break other I/O or tests.

---

## Example guess ✍️

```
------------- Wordle (CLI Edition) -------------
Rules:
 - You have five guesses to find the 5 letter goal word.
 ...
Attempt 1/5. Enter a 5-letter word guess (or type 'exit' to quit): water
W   A   T   E   R
Legend: green=correct, yellow=exists, plain=wrong
Not correct yet. You have 4 attempts left.
...
```
---

## Troubleshoot 🛟

* If anything in the instructions fails on your environment (Windows old `cmd.exe` / ANSI issues), please make sure you try in a PowerShell Terminal.
