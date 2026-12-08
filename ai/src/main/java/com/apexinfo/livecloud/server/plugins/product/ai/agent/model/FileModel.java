package com.apexinfo.livecloud.server.plugins.product.ai.agent.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName FileDownModel
 * @date 2026/3/24 17:13
 * @Description: todo
 */
public class FileModel {
    private String name;
    private Object value;
    private String description;

    public FileModel() {
    }

    public FileModel(String name, Object value, String description) {
        this.name = name;
        this.value = value;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
