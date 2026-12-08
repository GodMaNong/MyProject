package com.apexinfo.livecloud.server.plugins.product.ai.agent.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName FileDownModel
 * @date 2026/3/24 17:13
 * @Description: todo
 */
public class FileDetail {
    private String title;
    private String url;

    public FileDetail() {
    }

    public FileDetail(String title, String url) {
        this.title = title;
        this.url = url;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
