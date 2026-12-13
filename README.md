# SudokuOnly

Nowoczesne, szybkie i całkowicie darmowe **Sudoku na Androida** (Kotlin + Jetpack Compose) — **zero reklam, zero śledzenia, 100% offline**.

> *Modern, fast, and completely free **Sudoku for Android** (Kotlin + Jetpack Compose) — **zero ads, zero tracking, 100% offline**.*

---

## Dlaczego SudokuOnly?

Większość gier Sudoku na telefon zasypuje gracza pełnoekranowymi reklamami po każdej planszy, ogranicza liczbę podpowiedzi albo wymaga płatnej subskrypcji. **SudokuOnly** daje wszystko to, co najlepsze w popularnych aplikacjach Sudoku, ale bez żadnych przeszkadzajek:

- **Zero reklam i zero internetu** — aplikacja nie wymaga uprawnień sieciowych i działa w pełni offline.
- **4 poziomy trudności** — Łatwy, Średni, Trudny, Ekspert — każda plansza ma dokładnie jedno unikalne rozwiązanie.
- **Inteligentne podpowiedzi** — podpowiedzi logiczne (np. *Naked Single*, *Hidden Single*) wyjaśniające *dlaczego* dana cyfra pasuje, a nie tylko bezmyślne odsłanianie pola.
- **Notatki (ołówkowe)** — tryb notatek z opcją automatycznego usuwania nieaktualnych kandydatów po wpisaniu cyfry.
- **Cofnij / Ponów (Undo / Redo)** — pełna historia ruchów.
- **Bogate ustawienia** — jak w najlepszych komercyjnych aplikacjach:
  - podświetlanie błędów w czasie rzeczywistym,
  - podświetlanie wiersza, kolumny i bloku 3×3,
  - podświetlanie identycznych cyfr na planszy,
  - licznik błędów (z opcjonalnym limitem lub bez limitu),
  - timer gry (z możliwością ukrycia),
  - automatyczne czyszczenie notatek,
  - blokowanie ukończonych cyfr na klawiaturze (9/9),
  - wibracje (haptyka) i dźwięki,
  - motywy kolorystyczne: Jasny, Ciemny, Sepia, AMOLED,
  - zmiana języka w aplikacji: **Polski / English**.
- **Auto-zapis i statystyki** — możesz zamknąć aplikację w dowolnym momencie i wrócić do przerwanej gry; statystyki wygranych, najlepszych czasów i serii (streak) dla każdego poziomu.

---

## Architektura projektu

Projekt podzielony jest na dwa moduły Gradle:

```text
SudokuOnly/
├── core/          # Czysty moduł Kotlin/JVM (bez zależności Androida)
│                  # - model planszy, walidator, solver, generator
│                  # - silnik podpowiedzi (HintEngine)
│                  # - zarządzanie stanem gry, notatki, undo/redo
│                  # - szybkie testy jednostkowe (JUnit 5)
├── app/           # Aplikacja Android (Kotlin + Jetpack Compose + Material 3)
│                  # - ekrany gry, ustawień i statystyk (w kolejnych etapach)
│                  # - lokalizacja PL / EN
│                  # - zapis stanu i ustawień (DataStore)
├── PLAN.md        # Szczegółowy plan wdrożenia i kamienie milowe
└── LICENSE        # Licencja MIT
```

---

## Wymagania i budowanie

- **JDK 21** (lub JDK 17+)
- **Android SDK 34** (`ANDROID_HOME` wskazujące na katalog SDK)
- **Gradle Wrapper** (`./gradlew`)

### Uruchamianie testów jednostkowych (`:core`)

```bash
./gradlew :core:test
```

### Budowanie aplikacji Android (po ukończeniu etapu UI)

```bash
./gradlew :app:assembleDebug
```

Plik APK zostanie wygenerowany w `app/build/outputs/apk/debug/app-debug.apk`.

---

## Plan rozwoju

Szczegółowy plan etapów znajduje się w pliku [PLAN.md](PLAN.md).

- [x] **Etap 0:** Plan, README, licencja MIT, konfiguracja Gradle i zestaw testów jednostkowych (TDD)
- [x] **Etap 1:** Implementacja silnika Sudoku (`:core`) — walidator, solver, generator, podpowiedzi, kontroler gry
- [x] **Etap 2:** Szkielet aplikacji Android (`:app`) — Compose, Material 3, motywy, lokalizacja PL/EN
- [x] **Etap 3:** Plansza gry, klawiatura, notatki, podpowiedzi i animacje
- [x] **Etap 4:** Ekran ustawień, zapis stanu gry (DataStore), statystyki i budowanie APK

---

## Licencja

Projekt udostępniany na licencji [MIT](LICENSE).
