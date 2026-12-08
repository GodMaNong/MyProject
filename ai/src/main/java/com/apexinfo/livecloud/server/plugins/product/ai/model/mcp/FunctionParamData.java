package com.apexinfo.livecloud.server.plugins.product.ai.model.mcp;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName FunctionParam
 * @date 2025/6/27 11:43
 * @Description: todo
 */
public class FunctionParamData {
    private String chineseName;
    private String type;
    private String description;
    private Object properties;

    public FunctionParamData() {
    }

    public FunctionParamData(String chineseName, String type, String description) {
        this.chineseName = chineseName;
        this.type = type;
        this.description = description;
    }

    public String getChineseName() {
        return chineseName;
    }

    public void setChineseName(String chineseName) {
        this.chineseName = chineseName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Object getProperties() {
        return properties;
    }

    public void setProperties(Object properties) {
        this.properties = properties;
    }
}
