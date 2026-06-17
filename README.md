# StudyFlow — Android-приложение для курсача

**StudyFlow** — мобильное приложение для студента, которое помогает вести учебные задачи, заметки и расписание. Проект сделан как простой, но законченный MVP для курсовой работы.

## Что уже реализовано

- Главный экран с приветствием и краткой сводкой.
- Раздел задач:
  - добавление задачи;
  - редактирование;
  - отметка выполнения;
  - удаление;
  - фильтры: все, активные, готовые.
- Раздел расписания:
  - день недели;
  - время;
  - предмет;
  - аудитория;
  - добавление, изменение и удаление пары.
- Раздел заметок:
  - добавление заметки;
  - редактирование;
  - удаление;
  - теги.
- Раздел статистики:
  - круговой индикатор прогресса;
  - диаграмма активности;
  - блок с техническим описанием для защиты.
- Профиль пользователя.
- Сброс демо-данных.
- Локальное хранение данных через `SharedPreferences` в JSON-формате.
- Интерфейс собран нативно на Java без XML-экранов и сторонних UI-библиотек.

## Как открыть проект

1. Разархивируй `StudyFlow_Android_Project.zip`.
2. Открой Android Studio.
3. Нажми **Open**.
4. Выбери папку `StudyFlow`.
5. Дождись Gradle Sync.
6. Запусти приложение на эмуляторе или телефоне через кнопку **Run**.

## Технический стек

- Язык: Java.
- Платформа: Android.
- Хранение данных: SharedPreferences + JSON.
- UI: нативные Android View, программная вёрстка.
- Минимальная версия Android: Android 6.0, API 23.
- Target SDK: API 35.
- Android Gradle Plugin: 8.6.1.

## Структура проекта

```text
StudyFlow/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/vladislav/studyflow/
│       │   ├── MainActivity.java
│       │   ├── data/AppStore.java
│       │   ├── model/TaskItem.java
│       │   ├── model/NoteItem.java
│       │   ├── model/ScheduleItem.java
│       │   └── ui/
│       │       ├── Ui.java
│       │       ├── ProgressCircleView.java
│       │       └── StatsBarsView.java
│       └── res/
│           ├── drawable/
│           └── values/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── README.md
└── COURSE_WORK_DESCRIPTION.md
```
