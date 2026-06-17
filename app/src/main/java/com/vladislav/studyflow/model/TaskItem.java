package com.vladislav.studyflow.model;

import org.json.JSONException;
import org.json.JSONObject;

public class TaskItem {
    public String id;
    public String title;
    public String subject;
    public String deadline;
    public String priority;
    public boolean done;
    public long createdAt;

    public TaskItem(String id, String title, String subject, String deadline, String priority, boolean done, long createdAt) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.deadline = deadline;
        this.priority = priority;
        this.done = done;
        this.createdAt = createdAt;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject object = new JSONObject();
        object.put("id", id);
        object.put("title", title);
        object.put("subject", subject);
        object.put("deadline", deadline);
        object.put("priority", priority);
        object.put("done", done);
        object.put("createdAt", createdAt);
        return object;
    }

    public static TaskItem fromJson(JSONObject object) {
        return new TaskItem(
                object.optString("id"),
                object.optString("title"),
                object.optString("subject"),
                object.optString("deadline"),
                object.optString("priority", "Средний"),
                object.optBoolean("done", false),
                object.optLong("createdAt", System.currentTimeMillis())
        );
    }
}
