package com.apexinfo.livecloud.server.plugins.product.ai.knowledge.model;

import com.apexinfo.livecloud.server.plugins.product.unify.api.UnifyApiParamData;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AgentConfigModel
 * @date 2025/5/13 9:48
 * @Description: todo
 */
public class KnowledgeConfig extends UnifyApiParamData {
    private String Object;
    private String appid;
    public KnowledgeConfig() {
    }

    public String getObject() {
        return Object;
    }

    public void setObject(String object) {
        Object = object;
    }

    public String getAppid() {
        return appid;
    }

    public void setAppid(String appid) {
        this.appid = appid;
    }
}
