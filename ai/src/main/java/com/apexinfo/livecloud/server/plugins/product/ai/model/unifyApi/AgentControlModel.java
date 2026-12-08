package com.apexinfo.livecloud.server.plugins.product.ai.model.unifyApi;

import com.apexinfo.livecloud.server.plugins.product.unify.api.UnifyApiParamData;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AgentControlModel
 * @date 2025/2/25 19:06
 * @Description: 智能体控制台模型
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AgentControlModel extends UnifyApiParamData {
    private String code;
    private String appId;
    private String userId;

    public AgentControlModel() {
    }

    public AgentControlModel(String code, String appId) {
        this.code = code;
        this.appId = appId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
