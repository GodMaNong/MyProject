package com.apexinfo.livecloud.server.plugins.product.ai.model;

import com.apexinfo.livecloud.server.plugins.product.ai.prompt.PromptService;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIPromptModel
 * @date 2025/4/1 12:50
 * @Description: AI提示模型
 */
public class AIPromptModel {
    protected String name;
    protected String description;
    private String service;
    private String scope;
    private PromptService promptService;

    public AIPromptModel() {
    }

    public AIPromptModel(String name, String description, String service) {
        this.name = name;
        this.description = description;
        this.service = service;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public PromptService getPromptService() {
        return promptService;
    }

    public void setPromptService(PromptService promptService) {
        this.promptService = promptService;
    }
}
