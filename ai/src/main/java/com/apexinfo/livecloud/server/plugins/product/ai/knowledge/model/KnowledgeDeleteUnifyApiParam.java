package com.apexinfo.livecloud.server.plugins.product.ai.knowledge.model;

import com.apexinfo.livecloud.server.plugins.product.unify.api.UnifyApiParamData;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName KnowledgeData
 * @date 2025/10/14 15:32
 * @Description: todo
 */
public class KnowledgeDeleteUnifyApiParam extends UnifyApiParamData {
    private String key;
    private String sign;
    private String dataId;
    private int type;//1:删除知识库列表，2：删除数据库详细数据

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

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
}
