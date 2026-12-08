package com.apexinfo.livecloud.server.plugins.product.ai.knowledge.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName KnowledgeData
 * @date 2025/10/14 15:32
 * @Description: todo
 */
public class Knowledge {
    private String name;
    private String content;

    public Knowledge() {
    }

    public Knowledge(String name, String content) {
        this.name = name;
        this.content = content;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
