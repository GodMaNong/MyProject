package com.apexinfo.livecloud.server.plugins.product.ai.model;

import java.util.Map;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName FunctionCallRequest
 * @date 2025/3/5 14:57
 * @Description: todo
 */
public class FunctionCallRequest {
    private String function;
    private Map<String, Object> arguments;

    public String getFunction() {
        return function;
    }

    public void setFunction(String function) {
        this.function = function;
    }

    public Map<String, Object> getArguments() {
        return arguments;
    }

    public void setArguments(Map<String, Object> arguments) {
        this.arguments = arguments;
    }
}
