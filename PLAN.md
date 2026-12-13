# Plan projektu — SudokuOnly (Android / Kotlin + Jetpack Compose)

## 1. Cel projektu

Stworzenie natywnej aplikacji **Sudoku na Androida** (plik APK) w języku **Kotlin + Jetpack Compose**, oferującej komfort gry, podpowiedzi i konfigurację na poziomie popularnych aplikacji ze sklepu Google Play, ale **całkowicie bez reklam, bez mikropłatności i bez połączenia z internetem**.

---

## 2. Główne założenia technologiczne

| Obszar | Wybór | Uzasadnienie |
| --- | --- | --- |
| Platforma | Android (minSdk 26, targetSdk 34) | Pokrycie >95% urządzeń, nowoczesne API |
| Język | Kotlin 2.x | Standard Androida, zwięzłość, bezpieczeństwo typów |
| UI | Jetpack Compose + Material 3 | Deklaratywne UI, płynne animacje, łatwe motywy |
| Architektura | Multi-module (`:core` JVM + `:app` Android), MVVM / MVI | Logika gry w 100% niezależna od Androida i błyskawicznie testowalna |
| Persystencja | Jetpack DataStore (Preferences + JSON dla zapisu gry) | Lekkie, asynchroniczne (Coroutines/Flow), brak ciężkiej bazy na start |
| Internacjonalizacja | `values/strings.xml` (EN) + `values-pl/strings.xml` (PL) + `AppCompatDelegate` / przełącznik w ustawieniach | Zmiana języka bez restartu telefonu |
| Testy | JUnit 5 (`:core`), Compose UI Tests (`:app`) | Podejście TDD dla silnika gry |
| Uprawnienia | Brak `INTERNET` | Techniczna gwarancja braku reklam i telemetrii |

---

## 3. Funkcjonalności gry

### 3.1. Silnik Sudoku (`:core`)
- **Model planszy (`SudokuBoard`)**: siatka 9×9, komórki z wartością (`0..9`), flagą `isGiven` (cyfra początkowa) i zbiorem notatek (`Set<Int>`).
- **Walidator (`SudokuValidator`)**:
  - sprawdzanie konfliktów w wierszu, kolumnie i bloku 3×3,
  - zwracanie dokładnych pozycji konfliktowych do podświetlenia na planszy,
  - sprawdzanie poprawności i ukończenia planszy.
- **Solver (`SudokuSolver`)**:
  - szybki solver oparty o backtracking + heurystykę MRV (*Minimum Remaining Values*),
  - sprawdzanie czy plansza ma **dokładnie jedno rozwiązanie** (`countSolutions(board, limit = 2) == 1`).
- **Generator (`SudokuGenerator`)**:
  - generowanie pełnej losowej planszy, a następnie usuwanie pól z zachowaniem unikalności rozwiązania,
  - 4 poziomy trudności:
    - `EASY` (~38–42 wskazówek)
    - `MEDIUM` (~32–36 wskazówek)
    - `HARD` (~27–31 wskazówek)
    - `EXPERT` (~22–26 wskazówek)
  - deterministyczny `Random` (seed) ułatwiający testowanie.
- **System podpowiedzi (`HintEngine`)**:
  1. **Wykrycie błędu (`FIX_MISTAKE`)** — jeśli gracz ma na planszy błędną cyfrę, podpowiedź wskazuje konflikt/błąd.
  2. **Naked Single (`NAKED_SINGLE`)** — pole, dla którego możliwa jest tylko jedna cyfra (z wyjaśnieniem).
  3. **Hidden Single (`HIDDEN_SINGLE`)** — cyfra, która w danym wierszu/kolumnie/bloku 3×3 pasuje tylko w jedno miejsce.
  4. **Ujawnienie komórki (`REVEAL_CELL`)** — awaryjna podpowiedź z rozwiązania dla wybranego (lub najłatwiejszego) pola.
- **Kontroler gry (`GameController`)**:
  - wpisywanie cyfr i notatek,
  - automatyczne usuwanie notatek z tego samego wiersza, kolumny i bloku 3×3 po wpisaniu cyfry,
  - pełny stos **Undo / Redo**,
  - zliczanie błędów, obsługa limitu błędów (np. 3 błędy lub wyłączony),
  - wyliczanie pozostałych wystąpień każdej cyfry (`1..9`),
  - detekcja wygranej i pauzy.

### 3.2. Ustawienia gry (`GameSettings`)
- Podświetlanie błędów (`highlightMistakes`: sprawdza zgodność z rozwiązaniem lub tylko konflikty).
- Podświetlanie wiersza, kolumny i bloku 3×3 (`highlightRelatedCells`).
- Podświetlanie takich samych cyfr (`highlightSameNumbers`).
- Automatyczne czyszczenie notatek (`autoRemoveNotes`).
- Pokazywanie licznika błędów i limit błędów (`mistakeLimitEnabled`, domyślnie 3 lub bez limitu).
- Pokazywanie timera (`showTimer`).
- Ukrywanie/wyszarzanie ukończonych cyfr na klawiaturze (`hideCompletedNumbers`).
- Wibracje przy kliknięciu / błędzie (`hapticFeedback`).
- Motyw kolorystyczny (`LIGHT`, `DARK`, `SEPIA`, `AMOLED`, `SYSTEM`).
- Język interfejsu (`PL`, `EN`).

### 3.3. Ekrany aplikacji (`:app`)
1. **Ekran startowy (Home)**:
   - przycisk *Kontynuuj grę* (jeśli istnieje zapisana gra),
   - przycisk *Nowa gra* z wyborem poziomu trudności,
   - skrót do *Statystyk* i *Ustawień*.
2. **Ekran gry (Game)**:
   - górny pasek: poziom trudności, licznik błędów, timer, pauza, ustawienia,
   - responsywna plansza 9×9 z wyraźnymi liniami bloków 3×3 i czytelnymi notatkami 3×3 w komórkach,
   - pasek narzędzi: *Cofnij*, *Wymaż*, *Notatki (ON/OFF)*, *Podpowiedź* (z dymkiem wyjaśniającym),
   - klawiatura numeryczna `1–9` z licznikiem pozostałych cyfr,
   - dialog zwycięstwa (czas, błędy, nowa gra) i dialog pauzy (ukrywa planszę!).
3. **Ekran ustawień (Settings)**:
   - przejrzyste przełączniki dla wszystkich opcji z sekcji 3.2.
4. **Ekran statystyk (Statistics)**:
   - zakładki dla każdego poziomu trudności: rozpoczęte gry, wygrane, % wygranych, najlepszy czas, średni czas, obecna i najlepsza seria.

---

## 4. Kamienie milowe (Etapy wdrożenia)

### Etap 0: Fundament i TDD *(bieżący etap)*
- [x] `PLAN.md`, `README.md`, `LICENSE` (MIT)
- [ ] Konfiguracja projektu Gradle (Version Catalog `libs.versions.toml`, moduł `:core`)
- [ ] Modele domenowe i kontrakty silnika (`:core`)
- [ ] Kompletny zestaw testów jednostkowych JUnit 5 dla:
  - `SudokuValidatorTest`
  - `SudokuSolverTest`
  - `SudokuGeneratorTest`
  - `HintEngineTest`
  - `GameControllerTest`

### Etap 1: Implementacja silnika `:core`
- Implementacja wszystkich klas silnika aż do 100% zielonych testów (`./gradlew :core:test`).
- Testy wydajnościowe generatora (czas generowania planszy < 200 ms).

### Etap 2: Szkielet aplikacji `:app` (Android + Compose)
- Konfiguracja modułu `:app` (AGP, Compose, Material 3, Navigation, DataStore).
- System motywów (Jasny, Ciemny, Sepia, AMOLED) i zasoby językowe (PL + EN).
- Ekran startowy + nawigacja.

### Etap 3: Rozgrywka i UI planszy
- Komponent planszy 9×9 z podświetleniami, notatkami i obsługą gestów/kliknięć.
- Klawiatura `1–9`, pasek narzędzi (Undo, Erase, Notes, Hint) i wyjaśnienia podpowiedzi.
- Timer z pauzą oraz ekrany wygranej / przegranej (przy włączonym limicie błędów).

### Etap 4: Ustawienia, zapis stanu, statystyki i APK
- Ekran ustawień spięty z DataStore.
- Auto-zapis aktualnej planszy przy minimalizacji/zamknięciu aplikacji.
- Ekran statystyk.
- Testy UI Compose + budowanie gotowego pliku `app-debug.apk` / `app-release.apk`.
