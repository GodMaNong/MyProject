package com.apexinfo.livecloud.server.plugins.product.ai.model.mcp;

import java.util.Map;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName FunctionParam
 * @date 2025/6/27 11:43
 * @Description: 函数参数
 */
public class FunctionParam {
    private String type;
    private Map<String, FunctionParamData> properties;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Map<String, FunctionParamData> getProperties() {
        return properties;
    }

    public void setProperties(Map<String, FunctionParamData> properties) {
        this.properties = properties;
    }
}
