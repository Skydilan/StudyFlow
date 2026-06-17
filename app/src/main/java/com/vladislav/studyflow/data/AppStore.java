package com.vladislav.studyflow.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.vladislav.studyflow.model.NoteItem;
import com.vladislav.studyflow.model.ScheduleItem;
import com.vladislav.studyflow.model.TaskItem;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class AppStore {
    private static final String PREFS = "study_flow_storage_vladislav";
    private static final String KEY_FIRST_RUN = "first_run_done";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_TASKS = "tasks";
    private static final String KEY_NOTES = "notes";
    private static final String KEY_SCHEDULE = "schedule";

    private final SharedPreferences prefs;

    public AppStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        seedIfNeeded();
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "Владислав");
    }

    public void setUserName(String name) {
        prefs.edit().putString(KEY_USER_NAME, clean(name, "Владислав")).apply();
    }

    public List<TaskItem> getTasks() {
        ArrayList<TaskItem> result = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(prefs.getString(KEY_TASKS, "[]"));
            for (int i = 0; i < array.length(); i++) {
                result.add(TaskItem.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException ignored) { }
        Collections.sort(result, (a, b) -> Long.compare(b.createdAt, a.createdAt));
        return result;
    }

    public void saveTasks(List<TaskItem> tasks) {
        JSONArray array = new JSONArray();
        for (TaskItem item : tasks) {
            try { array.put(item.toJson()); } catch (JSONException ignored) { }
        }
        prefs.edit().putString(KEY_TASKS, array.toString()).apply();
    }

    public void upsertTask(TaskItem task) {
        List<TaskItem> tasks = getTasks();
        boolean updated = false;
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).id.equals(task.id)) {
                tasks.set(i, task);
                updated = true;
                break;
            }
        }
        if (!updated) tasks.add(0, task);
        saveTasks(tasks);
    }

    public void deleteTask(String id) {
        List<TaskItem> tasks = getTasks();
        ArrayList<TaskItem> result = new ArrayList<>();
        for (TaskItem item : tasks) if (!item.id.equals(id)) result.add(item);
        saveTasks(result);
    }

    public List<NoteItem> getNotes() {
        ArrayList<NoteItem> result = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(prefs.getString(KEY_NOTES, "[]"));
            for (int i = 0; i < array.length(); i++) {
                result.add(NoteItem.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException ignored) { }
        Collections.sort(result, (a, b) -> Long.compare(b.updatedAt, a.updatedAt));
        return result;
    }

    public void saveNotes(List<NoteItem> notes) {
        JSONArray array = new JSONArray();
        for (NoteItem item : notes) {
            try { array.put(item.toJson()); } catch (JSONException ignored) { }
        }
        prefs.edit().putString(KEY_NOTES, array.toString()).apply();
    }

    public void upsertNote(NoteItem note) {
        List<NoteItem> notes = getNotes();
        boolean updated = false;
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).id.equals(note.id)) {
                notes.set(i, note);
                updated = true;
                break;
            }
        }
        if (!updated) notes.add(0, note);
        saveNotes(notes);
    }

    public void deleteNote(String id) {
        List<NoteItem> notes = getNotes();
        ArrayList<NoteItem> result = new ArrayList<>();
        for (NoteItem item : notes) if (!item.id.equals(id)) result.add(item);
        saveNotes(result);
    }

    public List<ScheduleItem> getSchedule() {
        ArrayList<ScheduleItem> result = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(prefs.getString(KEY_SCHEDULE, "[]"));
            for (int i = 0; i < array.length(); i++) {
                result.add(ScheduleItem.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException ignored) { }
        Collections.sort(result, new Comparator<ScheduleItem>() {
            @Override
            public int compare(ScheduleItem a, ScheduleItem b) {
                int dayCompare = Integer.compare(dayOrder(a.day), dayOrder(b.day));
                if (dayCompare != 0) return dayCompare;
                return safe(a.time).compareTo(safe(b.time));
            }
        });
        return result;
    }

    public void saveSchedule(List<ScheduleItem> schedule) {
        JSONArray array = new JSONArray();
        for (ScheduleItem item : schedule) {
            try { array.put(item.toJson()); } catch (JSONException ignored) { }
        }
        prefs.edit().putString(KEY_SCHEDULE, array.toString()).apply();
    }

    public void upsertSchedule(ScheduleItem scheduleItem) {
        List<ScheduleItem> schedule = getSchedule();
        boolean updated = false;
        for (int i = 0; i < schedule.size(); i++) {
            if (schedule.get(i).id.equals(scheduleItem.id)) {
                schedule.set(i, scheduleItem);
                updated = true;
                break;
            }
        }
        if (!updated) schedule.add(scheduleItem);
        saveSchedule(schedule);
    }

    public void deleteSchedule(String id) {
        List<ScheduleItem> schedule = getSchedule();
        ArrayList<ScheduleItem> result = new ArrayList<>();
        for (ScheduleItem item : schedule) if (!item.id.equals(id)) result.add(item);
        saveSchedule(result);
    }

    public String nextId() {
        return UUID.randomUUID().toString();
    }

    public int completedTasksCount() {
        int count = 0;
        for (TaskItem task : getTasks()) if (task.done) count++;
        return count;
    }

    public int activeTasksCount() {
        int count = 0;
        for (TaskItem task : getTasks()) if (!task.done) count++;
        return count;
    }

    public int progressPercent() {
        int total = getTasks().size();
        if (total == 0) return 0;
        return Math.round(completedTasksCount() * 100f / total);
    }

    public void resetDemoData() {
        prefs.edit().clear().apply();
        seedIfNeeded();
    }

    private void seedIfNeeded() {
        if (prefs.getBoolean(KEY_FIRST_RUN, false)) return;

        ArrayList<TaskItem> tasks = new ArrayList<>();
        long now = System.currentTimeMillis();
        tasks.add(new TaskItem(nextId(), "Подготовить доклад по БД", "Базы данных", "Сегодня, 18:00", "Высокий", false, now));
        tasks.add(new TaskItem(nextId(), "Сдать практическую работу №4", "Android", "Завтра", "Средний", false, now - 1000));
        tasks.add(new TaskItem(nextId(), "Повторить SQL-запросы", "Разработка", "Пятница", "Низкий", true, now - 2000));
        saveTasks(tasks);

        ArrayList<NoteItem> notes = new ArrayList<>();
        notes.add(new NoteItem(nextId(), "Идея для курсача", "Мобильное приложение StudyFlow помогает студенту вести задачи, заметки и расписание в одном месте.", "проект", now));
        notes.add(new NoteItem(nextId(), "Что показать на защите", "CRUD задач, локальное сохранение данных, статистика выполнения, аккуратный UI без сервера.", "защита", now - 2000));
        saveNotes(notes);

        ArrayList<ScheduleItem> schedule = new ArrayList<>();
        schedule.add(new ScheduleItem(nextId(), "Пн", "09:00", "Мобильная разработка", "303"));
        schedule.add(new ScheduleItem(nextId(), "Пн", "11:00", "Базы данных", "210"));
        schedule.add(new ScheduleItem(nextId(), "Ср", "10:00", "Информационная безопасность", "118"));
        schedule.add(new ScheduleItem(nextId(), "Пт", "12:30", "Проектирование ИС", "406"));
        saveSchedule(schedule);

        prefs.edit()
                .putBoolean(KEY_FIRST_RUN, true)
                .putString(KEY_USER_NAME, "Владислав")
                .apply();
    }

    private String clean(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) return fallback;
        return value.trim();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private int dayOrder(String day) {
        if (day == null) return 99;
        switch (day) {
            case "Пн": return 1;
            case "Вт": return 2;
            case "Ср": return 3;
            case "Чт": return 4;
            case "Пт": return 5;
            case "Сб": return 6;
            case "Вс": return 7;
            default: return 99;
        }
    }
}
