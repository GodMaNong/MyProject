package com.apexinfo.livecloud.server.plugins.product.ai.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIModel
 * @date 2025/2/25 19:06
 * @Description: todo
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AIModel {
    private String name;

    private List<String> aiModels;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getAiModels() {
        return aiModels;
    }

    public void setAiModels(List<String> aiModels) {
        this.aiModels = aiModels;
    }
}
