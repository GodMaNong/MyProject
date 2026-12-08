package com.apexinfo.livecloud.server.plugins.product.ai.knowledge.model;

import com.apexinfo.livecloud.server.plugins.product.unify.api.UnifyApiParamData;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName KnowledgeData
 * @date 2025/10/14 15:32
 * @Description: todo
 */
public class KnowledgeUpdateUnifyApiParam extends UnifyApiParamData {
    private String key;
    private String sign;
    private String dataId;
    private String name;
    private String content;
    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

    public String getDataId() {
        return dataId;
    }

    public void setDataId(String dataId) {
        this.dataId = dataId;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }
}
