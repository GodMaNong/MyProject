package com.apexinfo.livecloud.server.plugins.product.ai.agent.model;

import com.apexinfo.livecloud.server.plugins.product.ai.model.SessionRecord;
import com.apexinfo.livecloud.server.plugins.product.ai.model.SessionRecordData;
import com.apexinfo.livecloud.server.plugins.product.ai.model.UIPageModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.UserInfo;

import java.util.List;
import java.util.Map;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName RoleModelData
 * @date 2025/2/17 11:50
 * @Description: 角色模型数据
 */
public class RoleModelData {
    private boolean enabled;
    private String title;
    private String messageId;
    private String indexUrl;
    private  List<SessionRecordData> data;
    private  List<SessionRecord> records;
    private boolean hideModel;
    private boolean hideAssistant;
    private RoleResponse roleModel;
    private UserInfo userInfo;
    private Map<String, String> i18n;
    private String event;
    private String action;
    private List<UIPageModel> uiPageModels;
//    private DefaultUIPageModel model;
    private int mode;//AI显示模式 1|普通模式 2|炫彩模式
    private int operateLocation;//操作模式 1|底框  2|侧边
    private String AIPicture;//AI图片
    private String welcomeMessage;//欢迎标语

    public RoleModelData() {
    }

    public RoleModelData(boolean enabled) {
        this.enabled = enabled;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public List<SessionRecordData> getData() {
        return data;
    }

    public void setData(List<SessionRecordData> data) {
        this.data = data;
    }

    public List<SessionRecord> getRecords() {
        return records;
    }

    public void setRecords(List<SessionRecord> records) {
        this.records = records;
    }

    public RoleResponse getRoleModel() {
        return roleModel;
    }

    public void setRoleModel(RoleResponse roleModel) {
        this.roleModel = roleModel;
    }

    public UserInfo getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(UserInfo userInfo) {
        this.userInfo = userInfo;
    }

    public Map<String, String> getI18n() {
        return i18n;
    }

    public void setI18n(Map<String, String> i18n) {
        this.i18n = i18n;
    }

    public String getIndexUrl() {
        return indexUrl;
    }

    public void setIndexUrl(String indexUrl) {
        this.indexUrl = indexUrl;
    }

    public boolean isHideModel() {
        return hideModel;
    }

    public void setHideModel(boolean hideModel) {
        this.hideModel = hideModel;
    }

    public boolean isHideAssistant() {
        return hideAssistant;
    }

    public void setHideAssistant(boolean hideAssistant) {
        this.hideAssistant = hideAssistant;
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

//    public DefaultUIPageModel getModel() {
//        return model;
//    }
//
//    public void setModel(DefaultUIPageModel model) {
//        this.model = model;
//    }

    public List<UIPageModel> getUiPageModels() {
        return uiPageModels;
    }

    public void setUiPageModels(List<UIPageModel> uiPageModels) {
        this.uiPageModels = uiPageModels;
    }

    public int getMode() {
        return mode;
    }

    public void setMode(int mode) {
        this.mode = mode;
    }

    public int getOperateLocation() {
        return operateLocation;
    }

    public void setOperateLocation(int operateLocation) {
        this.operateLocation = operateLocation;
    }

    public String getAIPicture() {
        return AIPicture;
    }

    public void setAIPicture(String AIPicture) {
        this.AIPicture = AIPicture;
    }

    public String getWelcomeMessage() {
        return welcomeMessage;
    }

    public void setWelcomeMessage(String welcomeMessage) {
        this.welcomeMessage = welcomeMessage;
    }

}
