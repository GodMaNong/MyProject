package com.apexinfo.livecloud.server.plugins.product.ai.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName SessionRecord
 * @date 2025/2/17 15:23
 * @Description: 对话历史
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SessionRecord {
    private String id;
    private String title;
    private String messageId;
    private String agent;
    private List<SessionRecord> sessionRecordList;
    private List<SessionRecordModel> data;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public List<SessionRecordModel> getData() {
        return data;
    }

    public void setData(List<SessionRecordModel> data) {
        this.data = data;
    }

    public List<SessionRecord> getSessionRecordList() {
        return sessionRecordList;
    }

    public void setSessionRecordList(List<SessionRecord> sessionRecordList) {
        this.sessionRecordList = sessionRecordList;
    }

    public String getAgent() {
        return agent;
    }

    public void setAgent(String agent) {
        this.agent = agent;
    }
}
