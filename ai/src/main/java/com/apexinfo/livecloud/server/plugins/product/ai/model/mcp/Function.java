package com.apexinfo.livecloud.server.plugins.product.ai.model.mcp;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName Function
 * @date 2025/6/27 11:31
 * @Description: todo
 */
public class Function {
    private String name;
    private String code;
    private String description;
    private String url;
    private String toolName;
    private FunctionParam parameters;
    private FunctionParam response;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getToolName() {
        return toolName;
    }

    public void setToolName(String toolName) {
        this.toolName = toolName;
    }

    public FunctionParam getParameters() {
        return parameters;
    }

    public void setParameters(FunctionParam parameters) {
        this.parameters = parameters;
    }

    public FunctionParam getResponse() {
        return response;
    }

    public void setResponse(FunctionParam response) {
        this.response = response;
    }
}
