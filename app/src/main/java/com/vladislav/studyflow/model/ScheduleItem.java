package com.vladislav.studyflow.model;

import org.json.JSONException;
import org.json.JSONObject;

public class ScheduleItem {
    public String id;
    public String day;
    public String time;
    public String subject;
    public String room;

    public ScheduleItem(String id, String day, String time, String subject, String room) {
        this.id = id;
        this.day = day;
        this.time = time;
        this.subject = subject;
        this.room = room;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject object = new JSONObject();
        object.put("id", id);
        object.put("day", day);
        object.put("time", time);
        object.put("subject", subject);
        object.put("room", room);
        return object;
    }

    public static ScheduleItem fromJson(JSONObject object) {
        return new ScheduleItem(
                object.optString("id"),
                object.optString("day"),
                object.optString("time"),
                object.optString("subject"),
                object.optString("room")
        );
    }
}
