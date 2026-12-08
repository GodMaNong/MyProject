package com.apexinfo.livecloud.server.plugins.product.ai.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName FileDownModel
 * @date 2026/4/27 17:38
 * @Description: todo
 */
public class FileDownModel {
    private byte[] content;
    private String fileName;

    public byte[] getContent() {
        return content;
    }

    public void setContent(byte[] content) {
        this.content = content;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}
