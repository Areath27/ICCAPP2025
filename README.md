Aplikacje można zainstalować na dwa sposoby: z pliku APK oraz kompilując kod źródłowy projektu.

Proces instalacji aplikacji z pliku apk przebiega w następujący sposób:
1) W pamięci smartfonu należy umieścić plik instalacyjny APK oraz tekstowe pliki konfiguracyjne.
2) Następnie za pomocą systemowego managera plików należy zlokalizować, a następnie wybrać powyższy plik apk. 
3) Po wybraniu pliku pojawi się powiadomienie o ryzyku związanym z instalacją oprogramowania spoza sklepu Play. Należy zaakceptować powiadomienie
4) Po zainstalowaniu należy uruchomić aplikację: Intra Company Crowdsensing

Aby zapoznać się z kodem źródłowym oraz zyskać możliwość jego debugowania, edycji oraz kompilacji, konieczne jest zainstalowanie Android Studio oraz gita:
Instalatory środowiska programistycznego są dostępne pod następującym adresem:
https://developer.android.com/studio

Proces kompilacji aplikacji na smartfonie przebiega w następujący sposób:
1) Smartfon z systemem Android należy podłączyć kablem USB do komputera
2) Na smartfonie należy aktywować opcje programistyczne. Szczegóły są opisane w poniższym artykule w rozdziale: "Enable developer options": https://developer.android.com/studio/debug/dev-options
3) Następnie należy w pamięci telefonu umieścić pliki konfiguracyjne.
4) Na koniec należy uruchomić aplikację przyciskiem Run

Aplikację można także przetestować na emulatorze. Aby stworzyć emulator należy w Android studio:
1) Z zakładki tools wybrać opcję Device manager.
2) Nacisnąć przycisk Create Device
3) Wybrać kategorię Phone
4) Z listy urządzeń wybrać smartfon (rekomendowany Pixel 4)
5) Wybrać wersję systemu Android instalowaną na emulatorze (rekomendowany Android Q)
6) Zakończyć instalację przyciskami Next oraz finish


user_preferences.txt:
Jest to plik, który zawiera obiekt w formacie JSON, który przechowuje takie informacje, jak:
- nazwa użytkownika
- tablica numerów id pytań kierowanych do badanego (ids)
- pory dnia, w które badany odpowiada na pytania (preferred_times)
- dni tygodnia, w które pracownik odpowiada na pytania (preferred_days)
- maksymalna liczba pytań dziennie zadawanych pracownikowi (max_number_per_day)
- daty początku oraz końca badania (start_date oraz end_date)

Używanie aplikacji:
1) Na ekranie startowym jest przycisk „Load user preferences”. Po jego wciśnięciu- otwierany jest manager plików urządzenia, celem wybrania pliku z preferencjami badanego.
2) Po poprawnym wczytaniu obu plików do pamięci aplikacji – planowane jest wyświetlanie notyfikacji, a sama aplikacja jest zamykana. W tym momencie można wrócić do swoich codziennych obowiązków, bez obawy o działanie aplikacji.
3) W zaplanowanych momentach, wyświetlane są notyfikacje z prośbą o udzielenie odpowiedzi na pytanie. Badany ma wtedy trzy możliwości reakcji:
- odmowa udzielenia odpowiedzi – poprzez odrzucenie notyfikacji;
- zignorowanie notyfikacji – notyfikacja znika po odczekaniu ustawionego w aplikacji interwału czasu;
- akceptacja udzielenia odpowiedzi na pytanie poprzez kliknięcie w notyfikację;
4) W przypadku zaakceptowania prośby użytkownik jest przekierowywany do ekranu udzielenia odpowiedzi. Na ekranie tym przedstawiana jest treść zadanego pytania oraz w zależności od typu pytania możliwe reakcje. Jeśli mamy do czynienia z pytaniem zamkniętym, to wyświetlanych jest od dwóch do pięciu przycisków reprezentujących odpowiedzi. W przypadku pytań z odpowiedzią numeryczną wyświetlane jest pole tekstowe do wprowadzenia liczby oraz przycisk Save służący do potwierdzenia odpowiedzi. Niezależnie od typu pytania na ekranie odpowiedzi znajduje się także:
- przycisk „Don’t know” – służący do udzielenia odpowiedzi „nie wiem”;
- przycisk „Why ask?” – po jego wybraniu użytkownikowi wyświetlane jest nowe okno, w którym może on przeczytać powód dla którego zadajemy dane pytanie;
- przycisk „Get hint” – po jego wciśnięciu użytkownikowi pokazywane jest nowe okno, w którym może on przeczytać podpowiedź odnośnie pomocy w udzieleniu odpowiedzi;
- przycisk „Add comment” – po jego wciśnięciu pokazywane jest pole tekstowe, służące badanemu dla wpisania komentarza odnośnie pytania;
Po udzieleniu odpowiedzi na pytanie wynik jest zapisywany w pliku tekstowym w pamięci urządzenia (plik tekstowy w folderze sensing_requests_data w folderze systemowym Documents) oraz w bazie danych, a następnie aplikacja jest zamykana.

W aplikacji wgrany jest model zakładu sieci i usług teleinformatycznych, w celu zmiany modelu należy umieścić nowy model w folderze app -> assets. Pełny tutorial tworzenia oraz rozwijania modelu przestawiony jest w mojej pracy magisterskiej w rozdziale dziewiątym.

Plik tekstowy z planem badania:
Po poprawnym skonfigurowaniu aplikacji  w folderze sensing_requests_data w folderze systemowym Documents zostanie stworzony plik tekstowy w formacie JSON z planem badania. Po jego otworzeniu możemy zobaczyć jakiego dnia o jakiej godzinie jakie pytanie zostanie wyświetlone użytkownikowi.

UWAGA: Aplikacja jest zaprogramowana ze wsparciem dla smartfonów z systemem Android od wersji 8.0 (Oreo). Dlatego nie będzie działać na starszych urządzeniach.
