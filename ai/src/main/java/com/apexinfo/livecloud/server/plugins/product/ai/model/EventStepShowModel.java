package com.apexinfo.livecloud.server.plugins.product.ai.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName EventModel
 * @date 2025/2/25 14:04
 * @Description: 步骤展示数据
 */
public class EventStepShowModel {
    private String parentId;
    private String text;
    private String id;
    private int status;
    private String message;
    private String time;

    public EventStepShowModel() {
    }
    public EventStepShowModel(String text, EventStepModel eventStepModel) {
        this.text = text;
        this.id = eventStepModel.getId();
        this.status = eventStepModel.getStatus();
        this.message = eventStepModel.getMessage();
        this.time = eventStepModel.getTime();
        this.parentId = eventStepModel.getParentId();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }
}
