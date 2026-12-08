package com.apexinfo.livecloud.server.plugins.product.ai.model;

import java.util.List;
import java.util.Map;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName RequestBodyModel
 * @date 2025/2/17 19:53
 * @Description: 请求体聊天模型
 */
public class RequestBodyChatModel {
    private String messageId;
    private String message;
    private String prompt;
    private String userName;
    /** 用户 ID（Mem0 优先用此字段；未传时回退 userName） */
    private String userId;
    private String agentCode;
    private String appId;
    private int onlineSearch;//是否联网搜索 1：是 0：否
    private Map<String, String> promptWordKey;
    private List<ContentItem> attachContent;
    private List<SessionRecordData> data;

    public RequestBodyChatModel() {
    }
    public RequestBodyChatModel(String message, String prompt, String userName) {
        this.message = message;
        this.prompt = prompt;
        this.userName = userName;
    }
    public RequestBodyChatModel(String message, String prompt, String userName, String agentCode, String appId) {
        this.message = message;
        this.prompt = prompt;
        this.userName = userName;
        this.agentCode = agentCode;
        this.appId = appId;
    }

    public RequestBodyChatModel(String message, String userName, String agentCode, String appId) {
        this.message = message;
        this.userName = userName;
        this.agentCode = agentCode;
        this.appId = appId;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getUserName() {
        return userName;
    }
    public void setUserName(String userName) {
        this.userName = userName;
    }
    public String getAgentCode() {
        return agentCode;
    }
    public void setAgentCode(String agentCode) {
        this.agentCode = agentCode;
    }
    public String getAppId() {
        return appId;
    }
    public void setAppId(String appId) {
        this.appId = appId;
    }

    public List<SessionRecordData> getData() {
        return data;
    }

    public void setData(List<SessionRecordData> data) {
        this.data = data;
    }

    public int getOnlineSearch() {
        return onlineSearch;
    }

    public void setOnlineSearch(int onlineSearch) {
        this.onlineSearch = onlineSearch;
    }

    public List<ContentItem> getAttachContent() {
        return attachContent;
    }

    public void setAttachContent(List<ContentItem> attachContent) {
        this.attachContent = attachContent;
    }

    public Map<String, String> getPromptWordKey() {
        return promptWordKey;
    }

    public void setPromptWordKey(Map<String, String> promptWordKey) {
        this.promptWordKey = promptWordKey;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
