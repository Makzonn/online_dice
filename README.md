# Мегатрон-3000 → «Онлайн кости»

Приложение для броска игральных костей, свёрстанное по макету «Онлайн кости»
(ТЗ «Генератор игральных костей»).

## Что на экране

- Заголовок **ОНЛАЙН КОСТИ** с градиентом и мини-кубиком.
- Выбранные кости (от 1 до 10) — d4, d6, d8, d10, d12, d20 с анимацией броска.
- Кнопка **БРОСИТЬ** — кубики подпрыгивают, крутятся и фиксируют результат.
- Кнопка **ТИП КУБИКА** — выпадающий список типов с подписями
  («d6 — шестигранник» и т. д.).
- Кнопка **КОЛИЧЕСТВО КУБИКОВ** с кнопками «−» и «+».
- Переключатель **ДЕНЬ / НОЧЬ** — светлый и «фотографический» фоны из макета.
- Круглые разделы внизу: онлайн игры, секундомер, партнёры, новости.

Под кубиками выводится строка вида `3 × d6 · сумма 11`.

## Запуск на этом компьютере

Gradle 8.9 не работает на JDK 25, поэтому в `gradle.properties` прописан
`org.gradle.java.home` — путь к JDK 21 (`~/.jdks/openjdk-21.0.2`), который
Android Studio скачала сама. В Android Studio проект уже настроен на этот JDK
(`.idea/gradle.xml`), так что Sync и Run работают из коробки.

Требуется Android SDK (уже установлен в `%LOCALAPPDATA%\Android\Sdk`)
и эмулятор `Medium_Phone_API_37.0`.

Самый простой способ — двойной клик по `run.bat` в корне проекта: скрипт
собирает APK, при необходимости запускает эмулятор, устанавливает и открывает
приложение.

Вручную:

```bat
gradlew.bat assembleDebug
%LOCALAPPDATA%\Android\Sdk\emulator\emulator.exe -avd Medium_Phone_API_37.0
%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe install -r app\build\outputs\apk\debug\app-debug.apk
%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe shell am start -n com.example.megatron3000/.MainActivity
```

## Ресурсы

- `res/drawable-nodpi/bg_day.jpg`, `bg_night.jpg` — фоны из макета.
- `res/drawable-nodpi/ic_online_games.png`, `ic_timer.png`, `ic_partners.png`,
  `ic_news.png` — круглые значки разделов.
- `res/font/montserrat_*.ttf` — шрифт макета.
- Кубики (d4…d20) и все кнопки нарисованы кодом в Compose, поэтому
  масштабируются без потерь.
