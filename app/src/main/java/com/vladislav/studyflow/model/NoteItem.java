package com.vladislav.studyflow.model;

import org.json.JSONException;
import org.json.JSONObject;

public class NoteItem {
    public String id;
    public String title;
    public String text;
    public String tag;
    public long updatedAt;

    public NoteItem(String id, String title, String text, String tag, long updatedAt) {
        this.id = id;
        this.title = title;
        this.text = text;
        this.tag = tag;
        this.updatedAt = updatedAt;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject object = new JSONObject();
        object.put("id", id);
        object.put("title", title);
        object.put("text", text);
        object.put("tag", tag);
        object.put("updatedAt", updatedAt);
        return object;
    }

    public static NoteItem fromJson(JSONObject object) {
        return new NoteItem(
                object.optString("id"),
                object.optString("title"),
                object.optString("text"),
                object.optString("tag", "общее"),
                object.optLong("updatedAt", System.currentTimeMillis())
        );
    }
}
