package com.apexinfo.livecloud.server.plugins.product.ai.model.mcp;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName FunctionModel
 * @date 2025/6/27 11:32
 * @Description: mcp函数模型
 */
public class FunctionModel {
    private String type;
    private Function function;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Function getFunction() {
        return function;
    }

    public void setFunction(Function function) {
        this.function = function;
    }
}
