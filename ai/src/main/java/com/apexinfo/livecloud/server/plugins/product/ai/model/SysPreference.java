package com.apexinfo.livecloud.server.plugins.product.ai.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author AI
 * @ClassName SysPreference
 * @date 2025/4/23
 * @Description: 系统偏好设置实体类
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SysPreference {
    private String id;
    private String refId;
    private String key;
    private String value;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRefId() {
        return refId;
    }

    public void setRefId(String refId) {
        this.refId = refId;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
