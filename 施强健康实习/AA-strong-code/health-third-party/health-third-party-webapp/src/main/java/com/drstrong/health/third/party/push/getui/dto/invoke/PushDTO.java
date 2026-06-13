package com.drstrong.health.third.party.push.getui.dto.invoke;


public class PushDTO<T> {

    /**
     * 请求唯一标识号(10-32位之间)
     */
    private String request_id;

    private String taskName;
    private String group_name;

    private Settings settings;

    private T audience;

    private PushMessage push_message;
    private PushChannel push_channel;


    public String getRequest_id() {
        return request_id;
    }

    public void setRequest_id(String request_id) {
        this.request_id = request_id;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getGroup_name() {
        return group_name;
    }

    public void setGroup_name(String group_name) {
        this.group_name = group_name;
    }

    public Settings getSettings() {
        return settings;
    }

    public void setSettings(Settings settings) {
        this.settings = settings;
    }

    public T getAudience() {
        return audience;
    }

    public void setAudience(T audience) {
        this.audience = audience;
    }

    public PushMessage getPush_message() {
        return push_message;
    }

    public void setPush_message(PushMessage push_message) {
        this.push_message = push_message;
    }

    public PushChannel getPush_channel() {
        return push_channel;
    }

    public void setPush_channel(PushChannel push_channel) {
        this.push_channel = push_channel;
    }

    @Override
    public String toString() {
        return "PushDTO{" +
                "requestId='" + request_id + '\'' +
                ", taskName='" + taskName + '\'' +
                ", groupName='" + group_name + '\'' +
                ", settings=" + settings +
                ", audience=" + audience +
                ", pushMessage=" + push_message +
                ", pushChannel=" + push_channel +
                '}';
    }
}
