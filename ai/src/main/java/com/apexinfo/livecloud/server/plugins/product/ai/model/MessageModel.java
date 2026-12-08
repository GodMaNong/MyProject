package com.apexinfo.livecloud.server.plugins.product.ai.model;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName MessageModel
 * @date 2025/2/25 9:19
 * @Description: 消息模型
 */
public class MessageModel {
    private String event;
    private String action;
    private String messageId;
    private String message;
    private List<String> fileList;
    private List<ContentItem> attachContent;
    private String bonusData;
    private String roleId;
    private String model;
    private Object data;
    public String buildEvent(){
        return event + "_" + action;
    }
    public String getMessageId() {
        return messageId;
    }
    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public String getRoleId() {
        return roleId;
    }
    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }
    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        this.model = model;
    }
    public String getEvent() {
        return event;
    }
    public void setEvent(String event) {
        this.event = event;
    }
    public String getAction() {
        return action;
    }
    public void setAction(String action) {
        this.action = action;
    }
    public Object getData() {
        return data;
    }
    public void setData(Object data) {
        this.data = data;
    }

    public String getBonusData() {
        return bonusData;
    }

    public void setBonusData(String bonusData) {
        this.bonusData = bonusData;
    }

    public List<ContentItem> getAttachContent() {
        return attachContent;
    }

    public void setAttachContent(List<ContentItem> attachContent) {
        this.attachContent = attachContent;
    }

    public List<String> getFileList() {
        return fileList;
    }

    public void setFileList(List<String> fileList) {
        this.fileList = fileList;
    }
}
