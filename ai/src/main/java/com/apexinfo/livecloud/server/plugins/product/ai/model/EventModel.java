package com.apexinfo.livecloud.server.plugins.product.ai.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName EventModel
 * @date 2025/2/25 14:04
 * @Description: todo
 */
public class EventModel {
    @JsonProperty("eventId")
    private String eventId;
    @JsonProperty("text")
    private String text;
    @JsonProperty("type")
    private int type; //1||普通输出 2||状态输出 3||执行步骤输出4||思考过程
    @JsonProperty("step")
    private EventStepModel step;

    public EventModel() {
        this.text = "";
    }
    public EventModel(String eventId) {
        this.eventId = eventId;
        this.text = "";
    }

    public EventModel(String eventId, String text, int type) {
        this.eventId = eventId;
        this.text = text;
        this.type = type;
    }

    public EventModel(String eventId, String text, int type, String stepId, int stepStatus, String stepMessage, String stepTime) {
        this.eventId = eventId;
        this.text = String.join("", text);
        this.type = type;
        EventStepModel eventStepModel = new EventStepModel();
        eventStepModel.setId(stepId);
        eventStepModel.setStatus(stepStatus);
        eventStepModel.setMessage(stepMessage);
        eventStepModel.setTime(stepTime);

        this.step = eventStepModel;

    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public EventStepModel getStep() {
        return step;
    }

    public void setStep(EventStepModel step) {
        this.step = step;
    }

    @Override
    public String toString() {
        return "EventModel{" +
                "eventId='" + eventId + '\'' +
                ", text='" + text + '\'' +
                ", type=" + type +
                ", step=" + step +
                '}';
    }
}
