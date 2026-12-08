package com.apexinfo.livecloud.server.plugins.product.ai.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName FunctionResult
 * @date 2025/3/21 9:10
 * @Description: todo
 */
public class FunctionResult {
    private String text;
    private String endingText;

    public FunctionResult() {
    }

    public FunctionResult(String text) {
        this.text = text;
    }

    public FunctionResult(String text, String endingText) {
        this.text = text;
        this.endingText = endingText;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getEndingText() {
        return endingText;
    }

    public void setEndingText(String endingText) {
        this.endingText = endingText;
    }
}
