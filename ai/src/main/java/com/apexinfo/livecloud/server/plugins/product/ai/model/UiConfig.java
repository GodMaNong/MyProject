package com.apexinfo.livecloud.server.plugins.product.ai.model;

import com.apex.util.F;
import com.apexinfo.livecloud.common.util.Util;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName UiConfig
 * @date 2025/5/7 9:43
 * @Description: 页面配置
 */
public class UiConfig {
    private String agent;
    private boolean hideModel;
    private boolean hideAssistant;
    private boolean hideRecord;//隐藏记录
    private boolean hideCreate;//隐藏创建
    private String toolbar;
    private String token;
    private String operate;
    private String mode;//启动模式
    private boolean enable;

    public UiConfig() {
    }

    public UiConfig(String agent, String hideModel, String hideAssistant, String toolbar) {
        this(agent, hideModel, hideAssistant, toolbar, null, null);
    }

    public UiConfig(String agent, String hideModel, String hideAssistant, String toolbar, String token, String operate) {

        this(false, false, agent, hideModel, F.toBoolean(hideAssistant), toolbar, token, operate);
    }
    public UiConfig(String agent, String hideModel, String hideAssistant, String toolbar, String token, String operate, String mode) {

        this(false, false, agent, hideModel, F.toBoolean(hideAssistant), toolbar, token, operate, mode);
    }
    public UiConfig(boolean hideRecord, boolean hideCreate,String agent, String hideModel, boolean hideAssistant, String toolbar, String token, String operate) {
        this(hideRecord, hideCreate, agent, hideModel, hideAssistant, toolbar, token, operate, null);
    }
    public UiConfig(boolean hideRecord, boolean hideCreate,String agent, String hideModel, boolean hideAssistant, String toolbar, String token, String operate, String mode) {
        this.agent = agent;
        this.hideModel = parseBooleanValue(hideModel, true);
        this.hideAssistant = hideAssistant;
        this.toolbar = toolbar;
        this.token = token;
        this.operate = operate;
        this.hideCreate = hideCreate;
        this.hideRecord = hideRecord;
        this.mode = mode;
    }

    private boolean parseBooleanValue(String value, boolean defaultValue){
        if (Util.isEmpty(value)){
            return defaultValue;
        }
        return F.toBoolean(value);
    }


    public UiConfig(String agent, String hideModel, String hideAssistant, String toolbar, String token) {
        this(agent, hideModel, hideAssistant, toolbar, token, null);
    }
    public UiConfig(String agent, boolean hideModel, boolean hideAssistant, String toolbar) {
        this(agent, String.valueOf(hideModel), String.valueOf(hideAssistant), toolbar, null, null);
    }

    public String getAgent() {
        return agent;
    }

    public void setAgent(String agent) {
        this.agent = agent;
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

    public boolean isHideRecord() {
        return hideRecord;
    }

    public void setHideRecord(boolean hideRecord) {
        this.hideRecord = hideRecord;
    }

    public String getToolbar() {
        return toolbar;
    }

    public void setToolbar(String toolbar) {
        this.toolbar = toolbar;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getOperate() {
        return operate;
    }

    public void setOperate(String operate) {
        this.operate = operate;
    }

    public boolean isEnable() {
        return enable;
    }

    public void setEnable(boolean enable) {
        this.enable = enable;
    }


    public boolean isHideCreate() {
        return hideCreate;
    }

    public void setHideCreate(boolean hideCreate) {
        this.hideCreate = hideCreate;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }
}
