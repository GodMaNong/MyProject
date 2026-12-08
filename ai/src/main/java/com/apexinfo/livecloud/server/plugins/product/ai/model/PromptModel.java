package com.apexinfo.livecloud.server.plugins.product.ai.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlValue;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName PromptModel
 * @date 2025/4/7 9:58
 * @Description: todo
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class PromptModel {
    @XmlValue
    private String prompt;

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
}
