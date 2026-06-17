package com.vladislav.studyflow;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.vladislav.studyflow.data.AppStore;
import com.vladislav.studyflow.model.NoteItem;
import com.vladislav.studyflow.model.ScheduleItem;
import com.vladislav.studyflow.model.TaskItem;
import com.vladislav.studyflow.ui.ProgressCircleView;
import com.vladislav.studyflow.ui.StatsBarsView;
import com.vladislav.studyflow.ui.Ui;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int SCREEN_HOME = 0;
    private static final int SCREEN_TASKS = 1;
    private static final int SCREEN_SCHEDULE = 2;
    private static final int SCREEN_NOTES = 3;
    private static final int SCREEN_STATS = 4;

    private AppStore store;
    private LinearLayout content;
    private LinearLayout navBar;
    private int currentScreen = SCREEN_HOME;
    private String taskFilter = "Все";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new AppStore(this);

        Window window = getWindow();
        window.setStatusBarColor(Ui.BG);
        window.setNavigationBarColor(Ui.WHITE);

        LinearLayout root = Ui.vertical(this);
        root.setBackgroundColor(Ui.BG);
        root.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        content = Ui.vertical(this);
        content.setPadding(Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 14));
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1
        ));

        navBar = Ui.horizontal(this);
        navBar.setGravity(Gravity.CENTER);
        navBar.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 10));
        navBar.setBackgroundColor(Ui.WHITE);
        root.addView(navBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        setContentView(root);
        render();
    }

    private void render() {
        try {
            renderUnsafe();
        } catch (Exception error) {
            showSafeErrorScreen(error);
        }
    }

    private void renderUnsafe() {
        content.removeAllViews();
        if (currentScreen == SCREEN_HOME) renderHome();
        if (currentScreen == SCREEN_TASKS) renderTasks();
        if (currentScreen == SCREEN_SCHEDULE) renderSchedule();
        if (currentScreen == SCREEN_NOTES) renderNotes();
        if (currentScreen == SCREEN_STATS) renderStats();
        renderNav();
    }

    private void showSafeErrorScreen(Exception error) {
        if (content != null) {
            content.removeAllViews();
            TextView title = Ui.text(this, "Ошибка экрана", 22, Ui.DANGER, android.graphics.Typeface.BOLD);
            TextView message = Ui.label(this, "Приложение поймало ошибку и не закрылось. Нажми «Сбросить демо», чтобы очистить локальные данные.");
            TextView reset = Ui.button(this, "Сбросить демо", Ui.PRIMARY, Ui.WHITE);
            reset.setOnClickListener(v -> {
                store.resetDemoData();
                currentScreen = SCREEN_HOME;
                render();
            });
            content.addView(title);
            content.addView(message);
            Ui.margin(message, 0, 10, 0, 12);
            content.addView(reset);
        } else {
            TextView fallback = Ui.text(this, "Ошибка запуска. Переустанови приложение.", 18, Ui.DANGER, android.graphics.Typeface.BOLD);
            fallback.setGravity(Gravity.CENTER);
            setContentView(fallback);
        }
        Toast.makeText(this, "Ошибка: " + error.getClass().getSimpleName(), Toast.LENGTH_LONG).show();
    }

    private void renderNav() {
        navBar.removeAllViews();
        navBar.addView(navItem("Главная", SCREEN_HOME));
        navBar.addView(navItem("Задачи", SCREEN_TASKS));
        navBar.addView(navItem("Пары", SCREEN_SCHEDULE));
        navBar.addView(navItem("Заметки", SCREEN_NOTES));
        navBar.addView(navItem("Статы", SCREEN_STATS));
    }

    private TextView navItem(String title, int screen) {
        boolean selected = currentScreen == screen;
        TextView item = Ui.text(this, title, 12, selected ? Ui.PRIMARY : Ui.MUTED, selected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(Ui.dp(this, 4), Ui.dp(this, 10), Ui.dp(this, 4), Ui.dp(this, 10));
        if (selected) item.setBackground(Ui.round(0xFFEFF1FF, Ui.dp(this, 18)));
        item.setOnClickListener(v -> {
            currentScreen = screen;
            render();
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        params.setMargins(Ui.dp(this, 2), 0, Ui.dp(this, 2), 0);
        item.setLayoutParams(params);
        return item;
    }

    private void renderHome() {
        LinearLayout hero = Ui.card(this);
        hero.setPadding(Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 18));
        hero.setBackground(Ui.round(Ui.PRIMARY, Ui.dp(this, 26)));

        TextView hello = Ui.text(this, "Привет, " + store.getUserName() + " 👋", 25, Ui.WHITE, android.graphics.Typeface.BOLD);
        hero.addView(hello);
        TextView sub = Ui.text(this, "Сегодня можно закрыть пару задач и спокойно готовиться к защите.", 14, 0xFFE9ECFF, android.graphics.Typeface.NORMAL);
        sub.setLineSpacing(Ui.dp(this, 2), 1.0f);
        hero.addView(sub);
        Ui.margin(sub, 0, 6, 0, 0);

        LinearLayout quick = Ui.horizontal(this);
        quick.addView(smallStat("Активные", String.valueOf(store.activeTasksCount())));
        quick.addView(smallStat("Прогресс", store.progressPercent() + "%"));
        quick.addView(smallStat("Заметки", String.valueOf(store.getNotes().size())));
        hero.addView(quick);
        Ui.margin(quick, 0, 16, 0, 0);
        content.addView(hero);

        LinearLayout actions = Ui.horizontal(this);
        TextView addTask = Ui.button(this, "+ задача", Ui.PRIMARY, Ui.WHITE);
        addTask.setOnClickListener(v -> showTaskDialog(null));
        TextView addNote = Ui.button(this, "+ заметка", 0xFFEFF1FF, Ui.PRIMARY);
        addNote.setOnClickListener(v -> showNoteDialog(null));
        TextView profile = Ui.button(this, "профиль", 0xFFFFFFFF, Ui.TEXT);
        profile.setBackground(Ui.round(Ui.WHITE, Ui.dp(this, 16), Ui.BORDER, 1));
        profile.setOnClickListener(v -> showProfileDialog());
        actions.addView(addTask, weightedParams(1, 0, 0, 6, 0));
        actions.addView(addNote, weightedParams(1, 6, 0, 6, 0));
        actions.addView(profile, weightedParams(1, 6, 0, 0, 0));
        content.addView(actions);

        addSectionTitle("Ближайшие задачи", "первые незакрытые дедлайны");
        List<TaskItem> active = new ArrayList<>();
        for (TaskItem task : store.getTasks()) if (!task.done) active.add(task);
        if (active.isEmpty()) {
            content.addView(emptyCard("Все задачи закрыты", "Можно добавить новую задачу или подготовить заметку для защиты."));
        } else {
            int limit = Math.min(3, active.size());
            for (int i = 0; i < limit; i++) content.addView(taskMiniCard(active.get(i)));
        }

        addSectionTitle("Расписание", "что есть в учебном плане");
        List<ScheduleItem> schedule = store.getSchedule();
        int scheduleLimit = Math.min(3, schedule.size());
        for (int i = 0; i < scheduleLimit; i++) content.addView(scheduleMiniCard(schedule.get(i)));
        if (scheduleLimit == 0) content.addView(emptyCard("Расписание пустое", "Добавь пару, чтобы видеть её на главной."));
    }

    private TextView smallStat(String label, String value) {
        TextView view = Ui.text(this, value + "\n" + label, 13, Ui.WHITE, android.graphics.Typeface.BOLD);
        view.setGravity(Gravity.CENTER);
        view.setBackground(Ui.round(0x22FFFFFF, Ui.dp(this, 20), 0x33FFFFFF, 1));
        view.setPadding(Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10));
        view.setLineSpacing(Ui.dp(this, 2), 1.0f);
        view.setLayoutParams(weightedParams(1, 4, 0, 4, 0));
        return view;
    }

    private void renderTasks() {
        addHeader("Задачи", "CRUD-раздел: добавление, редактирование, выполнение и удаление задач.", "+ Добавить", v -> showTaskDialog(null));

        LinearLayout filters = Ui.horizontal(this);
        String[] options = {"Все", "Активные", "Готовые"};
        for (String option : options) {
            TextView chip = Ui.chip(this, option, option.equals(taskFilter) ? Ui.PRIMARY : Ui.WHITE, option.equals(taskFilter) ? Ui.WHITE : Ui.TEXT);
            chip.setBackground(Ui.round(option.equals(taskFilter) ? Ui.PRIMARY : Ui.WHITE, Ui.dp(this, 100), option.equals(taskFilter) ? Ui.PRIMARY : Ui.BORDER, 1));
            chip.setOnClickListener(v -> {
                taskFilter = option;
                render();
            });
            filters.addView(chip);
            Ui.margin(chip, 0, 0, 8, 0);
        }
        content.addView(filters);
        Ui.margin(filters, 0, 6, 0, 8);

        List<TaskItem> tasks = filteredTasks();
        if (tasks.isEmpty()) {
            content.addView(emptyCard("Задач пока нет", "Нажми «Добавить», чтобы создать первую учебную задачу."));
            return;
        }
        for (TaskItem task : tasks) content.addView(taskCard(task));
    }

    private List<TaskItem> filteredTasks() {
        ArrayList<TaskItem> result = new ArrayList<>();
        for (TaskItem task : store.getTasks()) {
            if ("Активные".equals(taskFilter) && task.done) continue;
            if ("Готовые".equals(taskFilter) && !task.done) continue;
            result.add(task);
        }
        return result;
    }

    private void renderSchedule() {
        addHeader("Расписание", "Мини-журнал пар: день, время, предмет и аудитория.", "+ Пара", v -> showScheduleDialog(null));
        List<ScheduleItem> schedule = store.getSchedule();
        if (schedule.isEmpty()) {
            content.addView(emptyCard("Расписание пустое", "Добавь пары по дням недели."));
            return;
        }
        for (ScheduleItem item : schedule) content.addView(scheduleCard(item));
    }

    private void renderNotes() {
        addHeader("Заметки", "Короткие записи по предметам, идеям и подготовке к защите.", "+ Добавить", v -> showNoteDialog(null));
        List<NoteItem> notes = store.getNotes();
        if (notes.isEmpty()) {
            content.addView(emptyCard("Заметок пока нет", "Добавь первую заметку по проекту или предмету."));
            return;
        }
        for (NoteItem note : notes) content.addView(noteCard(note));
    }

    private void renderStats() {
        addHeader("Статистика", "Раздел для демонстрации аналитики внутри мобильного приложения.", null, null);

        LinearLayout progressCard = Ui.card(this);
        progressCard.setGravity(Gravity.CENTER_HORIZONTAL);
        ProgressCircleView progress = new ProgressCircleView(this);
        progress.setProgress(store.progressPercent());
        progressCard.addView(progress);
        TextView info = Ui.label(this, "Прогресс считается по выполненным задачам. Данные сохраняются локально через SharedPreferences в JSON-формате.");
        info.setGravity(Gravity.CENTER);
        progressCard.addView(info);
        content.addView(progressCard);

        LinearLayout chartCard = Ui.card(this);
        chartCard.addView(Ui.section(this, "Учебная активность"));
        StatsBarsView bars = new StatsBarsView(this);
        bars.setValues(store.completedTasksCount(), store.activeTasksCount(), store.getNotes().size());
        chartCard.addView(bars);
        content.addView(chartCard);

        LinearLayout technical = Ui.card(this);
        technical.addView(Ui.section(this, "Что можно рассказать на защите"));
        technical.addView(Ui.label(this, "• Нативная Android-разработка на Java\n• Данные хранятся локально без сервера\n• Реализованы CRUD-операции\n• Интерфейс собран программно, без сторонних UI-библиотек\n• Есть кастомные View для прогресса и диаграммы"));
        content.addView(technical);
    }

    private void addHeader(String title, String subtitle, String action, View.OnClickListener listener) {
        LinearLayout top = Ui.horizontal(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout texts = Ui.vertical(this);
        texts.addView(Ui.title(this, title));
        TextView sub = Ui.label(this, subtitle);
        texts.addView(sub);
        top.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (action != null) {
            TextView button = Ui.button(this, action, Ui.PRIMARY, Ui.WHITE);
            button.setOnClickListener(listener);
            top.addView(button);
        }
        content.addView(top);
        Ui.margin(top, 0, 0, 0, 12);
    }

    private void addSectionTitle(String title, String subtitle) {
        LinearLayout box = Ui.vertical(this);
        box.addView(Ui.section(this, title));
        box.addView(Ui.label(this, subtitle));
        content.addView(box);
        Ui.margin(box, 0, 18, 0, 4);
    }

    private LinearLayout taskCard(TaskItem task) {
        LinearLayout card = Ui.card(this);
        LinearLayout row = Ui.horizontal(this);
        TextView status = Ui.chip(this, task.done ? "✓" : "○", task.done ? 0xFFE7F8F1 : 0xFFEFF1FF, task.done ? Ui.SUCCESS : Ui.PRIMARY);
        row.addView(status);
        Ui.margin(status, 0, 0, 10, 0);

        LinearLayout texts = Ui.vertical(this);
        TextView title = Ui.text(this, task.title, 17, task.done ? Ui.MUTED : Ui.TEXT, android.graphics.Typeface.BOLD);
        texts.addView(title);
        texts.addView(Ui.label(this, task.subject + " • " + task.deadline + " • " + task.priority));
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        card.addView(row);

        LinearLayout actions = Ui.horizontal(this);
        TextView done = Ui.button(this, task.done ? "Вернуть" : "Готово", task.done ? 0xFFF2F4F7 : 0xFFE7F8F1, task.done ? Ui.TEXT : Ui.SUCCESS);
        done.setOnClickListener(v -> {
            task.done = !task.done;
            store.upsertTask(task);
            render();
        });
        TextView edit = Ui.button(this, "Изменить", 0xFFEFF1FF, Ui.PRIMARY);
        edit.setOnClickListener(v -> showTaskDialog(task));
        TextView del = Ui.button(this, "Удалить", 0xFFFFE8E8, Ui.DANGER);
        del.setOnClickListener(v -> confirm("Удалить задачу?", "Задача исчезнет из списка.", () -> {
            store.deleteTask(task.id);
            render();
        }));
        actions.addView(done, weightedParams(1, 0, 12, 5, 0));
        actions.addView(edit, weightedParams(1, 5, 12, 5, 0));
        actions.addView(del, weightedParams(1, 5, 12, 0, 0));
        card.addView(actions);
        return card;
    }

    private LinearLayout taskMiniCard(TaskItem task) {
        LinearLayout card = Ui.card(this);
        LinearLayout row = Ui.horizontal(this);
        TextView badge = Ui.chip(this, task.priority, priorityBg(task.priority), priorityColor(task.priority));
        row.addView(badge);
        Ui.margin(badge, 0, 0, 10, 0);
        LinearLayout texts = Ui.vertical(this);
        texts.addView(Ui.text(this, task.title, 16, Ui.TEXT, android.graphics.Typeface.BOLD));
        texts.addView(Ui.label(this, task.subject + " • " + task.deadline));
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        card.addView(row);
        card.setOnClickListener(v -> {
            currentScreen = SCREEN_TASKS;
            render();
        });
        return card;
    }

    private LinearLayout noteCard(NoteItem note) {
        LinearLayout card = Ui.card(this);
        LinearLayout row = Ui.horizontal(this);
        TextView tag = Ui.chip(this, note.tag, 0xFFEFF1FF, Ui.PRIMARY);
        row.addView(tag);
        TextView date = Ui.label(this, formatDate(note.updatedAt));
        date.setGravity(Gravity.RIGHT);
        row.addView(date, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        card.addView(row);

        TextView title = Ui.text(this, note.title, 18, Ui.TEXT, android.graphics.Typeface.BOLD);
        card.addView(title);
        Ui.margin(title, 0, 10, 0, 0);
        TextView body = Ui.label(this, note.text);
        body.setTextSize(14);
        card.addView(body);

        LinearLayout actions = Ui.horizontal(this);
        TextView edit = Ui.button(this, "Изменить", 0xFFEFF1FF, Ui.PRIMARY);
        edit.setOnClickListener(v -> showNoteDialog(note));
        TextView del = Ui.button(this, "Удалить", 0xFFFFE8E8, Ui.DANGER);
        del.setOnClickListener(v -> confirm("Удалить заметку?", "Эта запись будет удалена.", () -> {
            store.deleteNote(note.id);
            render();
        }));
        actions.addView(edit, weightedParams(1, 0, 12, 5, 0));
        actions.addView(del, weightedParams(1, 5, 12, 0, 0));
        card.addView(actions);
        return card;
    }

    private LinearLayout scheduleCard(ScheduleItem item) {
        LinearLayout card = Ui.card(this);
        card.addView(scheduleHeader(item));
        LinearLayout actions = Ui.horizontal(this);
        TextView edit = Ui.button(this, "Изменить", 0xFFEFF1FF, Ui.PRIMARY);
        edit.setOnClickListener(v -> showScheduleDialog(item));
        TextView del = Ui.button(this, "Удалить", 0xFFFFE8E8, Ui.DANGER);
        del.setOnClickListener(v -> confirm("Удалить пару?", "Запись исчезнет из расписания.", () -> {
            store.deleteSchedule(item.id);
            render();
        }));
        actions.addView(edit, weightedParams(1, 0, 12, 5, 0));
        actions.addView(del, weightedParams(1, 5, 12, 0, 0));
        card.addView(actions);
        return card;
    }

    private LinearLayout scheduleMiniCard(ScheduleItem item) {
        LinearLayout card = Ui.card(this);
        card.addView(scheduleHeader(item));
        card.setOnClickListener(v -> {
            currentScreen = SCREEN_SCHEDULE;
            render();
        });
        return card;
    }

    private LinearLayout scheduleHeader(ScheduleItem item) {
        LinearLayout row = Ui.horizontal(this);
        TextView day = Ui.chip(this, item.day, 0xFFEFF1FF, Ui.PRIMARY);
        row.addView(day);
        Ui.margin(day, 0, 0, 12, 0);
        LinearLayout texts = Ui.vertical(this);
        texts.addView(Ui.text(this, item.subject, 17, Ui.TEXT, android.graphics.Typeface.BOLD));
        texts.addView(Ui.label(this, item.time + " • аудитория " + item.room));
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return row;
    }

    private LinearLayout emptyCard(String title, String message) {
        LinearLayout card = Ui.card(this);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(Ui.text(this, title, 17, Ui.TEXT, android.graphics.Typeface.BOLD));
        TextView text = Ui.label(this, message);
        text.setGravity(Gravity.CENTER);
        card.addView(text);
        return card;
    }

    private void showTaskDialog(TaskItem existing) {
        LinearLayout form = dialogForm();
        EditText title = input("Название задачи", existing == null ? "" : existing.title, false);
        EditText subject = input("Предмет", existing == null ? "" : existing.subject, false);
        EditText deadline = input("Дедлайн", existing == null ? "" : existing.deadline, false);
        Spinner priority = spinner(new String[]{"Низкий", "Средний", "Высокий"}, existing == null ? "Средний" : existing.priority);
        form.addView(title);
        form.addView(subject);
        form.addView(deadline);
        form.addView(labelAbove("Приоритет"));
        form.addView(priority);

        new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Новая задача" : "Редактирование задачи")
                .setView(form)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    if (title.getText().toString().trim().isEmpty()) {
                        Toast.makeText(this, "Введите название задачи", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    TaskItem task = new TaskItem(
                            existing == null ? store.nextId() : existing.id,
                            title.getText().toString().trim(),
                            value(subject, "Без предмета"),
                            value(deadline, "Без дедлайна"),
                            priority.getSelectedItem().toString(),
                            existing != null && existing.done,
                            existing == null ? System.currentTimeMillis() : existing.createdAt
                    );
                    store.upsertTask(task);
                    render();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showNoteDialog(NoteItem existing) {
        LinearLayout form = dialogForm();
        EditText title = input("Заголовок", existing == null ? "" : existing.title, false);
        EditText tag = input("Тег", existing == null ? "" : existing.tag, false);
        EditText text = input("Текст заметки", existing == null ? "" : existing.text, true);
        form.addView(title);
        form.addView(tag);
        form.addView(text);

        new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Новая заметка" : "Редактирование заметки")
                .setView(form)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    if (title.getText().toString().trim().isEmpty()) {
                        Toast.makeText(this, "Введите заголовок", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    NoteItem note = new NoteItem(
                            existing == null ? store.nextId() : existing.id,
                            title.getText().toString().trim(),
                            value(text, "Пустая заметка"),
                            value(tag, "общее"),
                            System.currentTimeMillis()
                    );
                    store.upsertNote(note);
                    render();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showScheduleDialog(ScheduleItem existing) {
        LinearLayout form = dialogForm();
        Spinner day = spinner(new String[]{"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"}, existing == null ? "Пн" : existing.day);
        EditText time = input("Время", existing == null ? "" : existing.time, false);
        EditText subject = input("Предмет", existing == null ? "" : existing.subject, false);
        EditText room = input("Аудитория", existing == null ? "" : existing.room, false);
        form.addView(labelAbove("День недели"));
        form.addView(day);
        form.addView(time);
        form.addView(subject);
        form.addView(room);

        new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Новая пара" : "Редактирование пары")
                .setView(form)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    if (subject.getText().toString().trim().isEmpty()) {
                        Toast.makeText(this, "Введите предмет", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ScheduleItem item = new ScheduleItem(
                            existing == null ? store.nextId() : existing.id,
                            day.getSelectedItem().toString(),
                            value(time, "09:00"),
                            subject.getText().toString().trim(),
                            value(room, "—")
                    );
                    store.upsertSchedule(item);
                    render();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showProfileDialog() {
        LinearLayout form = dialogForm();
        EditText name = input("Имя", store.getUserName(), false);
        form.addView(name);

        new AlertDialog.Builder(this)
                .setTitle("Профиль")
                .setView(form)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    store.setUserName(name.getText().toString());
                    render();
                })
                .setNeutralButton("Сбросить демо", (dialog, which) -> {
                    store.resetDemoData();
                    render();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private LinearLayout dialogForm() {
        LinearLayout form = Ui.vertical(this);
        int p = Ui.dp(this, 8);
        form.setPadding(p, p, p, 0);
        return form;
    }

    private EditText input(String hint, String value, boolean multiline) {
        EditText edit = new EditText(this);
        edit.setHint(hint);
        edit.setText(value);
        edit.setTextSize(15);
        edit.setTextColor(Ui.TEXT);
        edit.setHintTextColor(Ui.MUTED);
        edit.setSingleLine(!multiline);
        if (multiline) {
            edit.setMinLines(4);
            edit.setGravity(Gravity.TOP | Gravity.START);
            edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        } else {
            edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        }
        edit.setPadding(Ui.dp(this, 12), Ui.dp(this, 6), Ui.dp(this, 12), Ui.dp(this, 6));
        formMargin(edit);
        return edit;
    }

    private TextView labelAbove(String text) {
        TextView label = Ui.label(this, text);
        formMargin(label);
        return label;
    }

    private Spinner spinner(String[] items, String selected) {
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        for (int i = 0; i < items.length; i++) {
            if (items[i].equals(selected)) spinner.setSelection(i);
        }
        formMargin(spinner);
        return spinner;
    }

    private void formMargin(View view) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
        view.setLayoutParams(params);
    }

    private void confirm(String title, String message, Runnable action) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Да", (dialog, which) -> action.run())
                .setNegativeButton("Нет", null)
                .show();
    }

    private LinearLayout.LayoutParams weightedParams(float weight, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
        params.setMargins(Ui.dp(this, left), Ui.dp(this, top), Ui.dp(this, right), Ui.dp(this, bottom));
        return params;
    }

    private String value(EditText editText, String fallback) {
        String value = editText.getText().toString().trim();
        return value.isEmpty() ? fallback : value;
    }

    private String formatDate(long time) {
        return new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date(time));
    }

    private int priorityBg(String priority) {
        if ("Высокий".equals(priority)) return 0xFFFFE8E8;
        if ("Средний".equals(priority)) return 0xFFFFF4DD;
        return 0xFFE7F8F1;
    }

    private int priorityColor(String priority) {
        if ("Высокий".equals(priority)) return Ui.DANGER;
        if ("Средний".equals(priority)) return Ui.WARNING;
        return Ui.SUCCESS;
    }
}
