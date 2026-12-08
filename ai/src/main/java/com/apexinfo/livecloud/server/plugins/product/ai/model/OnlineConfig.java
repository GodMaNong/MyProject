package com.apexinfo.livecloud.server.plugins.product.ai.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName OnlineConfig
 * @date 2025/11/10 11:33
 * @Description: AI联网模型
 */
public class OnlineConfig {
    private String id;
    private String name;
    private String url;
    private String key;

    public OnlineConfig() {
    }

    public OnlineConfig(String id, String name, String url, String key) {
        this.id = id;
        this.name = name;
        this.url = url;
        this.key = key;
    }
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }
}
