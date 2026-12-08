package com.apexinfo.livecloud.server.plugins.product.ai.model;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName SessionRecord
 * @date 2025/2/17 15:23
 * @Description: 对话模型数据
 */
public class SessionRecordModel {
    private String message;
    private int type; // 0：用户 1：AI
    private List<SessionRecordAttachment> attachments;
    private List<EventStepShowModel> step;
    public SessionRecordModel() {

    }
    public SessionRecordModel(SessionRecordData sessionRecordData1) {
        this.message = sessionRecordData1.getMessage();
        this.type = sessionRecordData1.getType();
    }

    public SessionRecordModel(String message, int type) {
        this.message = message;
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public List<SessionRecordAttachment> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<SessionRecordAttachment> attachments) {
        this.attachments = attachments;
    }

    public List<EventStepShowModel> getStep() {
        return step;
    }

    public void setStep(List<EventStepShowModel> step) {
        this.step = step;
    }
}
