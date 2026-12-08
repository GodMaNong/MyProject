package com.apexinfo.livecloud.server.plugins.product.ai.agent.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName WorkflowModel
 * @date 2025/3/19 10:10
 * @Description: todo
 */
public class WorkflowModel {
    private String name;
    private String description;

    public WorkflowModel() {
    }

    public String buildWorkflowContent() {
        return name+ "|" + description;
    }

    public WorkflowModel(String name, String description) {
        this.name = name;
        this.description = description;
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
}
