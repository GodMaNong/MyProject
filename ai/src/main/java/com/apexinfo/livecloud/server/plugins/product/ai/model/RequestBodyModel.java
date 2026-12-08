package com.apexinfo.livecloud.server.plugins.product.ai.model;

import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.RoleModel;

import java.util.List;
import java.util.Map;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName RequestBodyModel
 * @date 2025/2/17 19:53
 * @Description: 请求体模型
 */
public class RequestBodyModel {
    private int agentType;
    private List<SessionRecordData> data;
    private String message;
    private List<ContentItem> attachContent;
    private String messageId;
    private String model;
    private RoleModel roleModel;
    private UserInfo userInfo;
    private List<Workflow> workflow;
    private List<String> knowledge;
    private Map<String, String> promptWordKey;
    private RequestBodyChat requestBodyChat;
    private String appid;
    private Object manageParameters;
    private boolean enableOnlineSearch;

    public RequestBodyModel() {
    }
    public RequestBodyModel(List<SessionRecordData> data, String message, String messageId, String model, RoleModel roleModel, UserInfo userInfo) {
        this.data = data;
        this.message = message;
        this.messageId = messageId;
        this.model = model;
        this.roleModel = roleModel;
        this.userInfo = userInfo;
    }
    public RequestBodyModel(List<SessionRecordData> data, String message, String messageId, String model, RoleModel roleModel, UserInfo userInfo, ModelData modelData) {
        this.data = data;
        this.message = message;
        this.messageId = messageId;
        this.model = model;
        this.roleModel = roleModel;
        this.userInfo = userInfo;
    }
    public List<SessionRecordData> getData() {
        return data;
    }
    public void setData(List<SessionRecordData> data) {
        this.data = data;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessageId() {
        return messageId;
    }
    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }
    public RoleModel getRoleModel() {
        return roleModel;
    }
    public void setRoleModel(RoleModel roleModel) {
        this.roleModel = roleModel;
    }
    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        this.model = model;
    }
    public UserInfo getUserInfo() {
        return userInfo;
    }
    public void setUserInfo(UserInfo userInfo) {
        this.userInfo = userInfo;
    }
    public List<Workflow> getWorkflow() {
        return workflow;
    }
    public void setWorkflow(List<Workflow> workflow) {
        this.workflow = workflow;
    }
    public List<String> getKnowledge() {
        return knowledge;
    }
    public void setKnowledge(List<String> knowledge) {
        this.knowledge = knowledge;
    }
    public String getAppid() {
        return appid;
    }
    public void setAppid(String appid) {
        this.appid = appid;
    }
    public RequestBodyChat getRequestBodyChat() {
        return requestBodyChat;
    }
    public void setRequestBodyChat(RequestBodyChat requestBodyChat) {
        this.requestBodyChat = requestBodyChat;
    }

    public Object getManageParameters() {
        return manageParameters;
    }

    public void setManageParameters(Object manageParameters) {
        this.manageParameters = manageParameters;
    }

    public boolean isEnableOnlineSearch() {
        return enableOnlineSearch;
    }

    public void setEnableOnlineSearch(boolean enableOnlineSearch) {
        this.enableOnlineSearch = enableOnlineSearch;
    }

    public Map<String, String> getPromptWordKey() {
        return promptWordKey;
    }

    public void setPromptWordKey(Map<String, String> promptWordKey) {
        this.promptWordKey = promptWordKey;
    }

    public List<ContentItem> getAttachContent() {
        return attachContent;
    }

    public void setAttachContent(List<ContentItem> attachContent) {
        this.attachContent = attachContent;
    }

    public int getAgentType() {
        return agentType;
    }

    public void setAgentType(int agentType) {
        this.agentType = agentType;
    }
}
