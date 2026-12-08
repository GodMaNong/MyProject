package com.apexinfo.livecloud.server.plugins.product.ai.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName ContentItem
 * @date 2026/2/27 18:46
 * @Description: todo
 */
public class ContentItem {
    private String id;
    private String type;
    private String fileName;
    private String content;

    public ContentItem() {
    }

    public ContentItem(String id) {
        this.id = id;
    }

    public ContentItem(String id, String type, String fileName, String content) {
        this.id = id;
        this.type = type;
        this.fileName = fileName;
        this.content = content;
    }

    public ContentItem(String type, String fileName, String content) {
        this.type = type;
        this.fileName = fileName;
        this.content = content;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
