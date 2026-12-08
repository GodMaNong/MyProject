package com.apexinfo.livecloud.server.plugins.product.ai.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName SessionRecord
 * @date 2025/2/17 15:23
 * @Description: 附件模型
 */
public class SessionRecordAttachment {
    private String id;
    private int type;
    private String name;
    private String url;

    public SessionRecordAttachment() {
    }

    public SessionRecordAttachment(int type, String name) {
        this.type = type;
        this.name = name;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
