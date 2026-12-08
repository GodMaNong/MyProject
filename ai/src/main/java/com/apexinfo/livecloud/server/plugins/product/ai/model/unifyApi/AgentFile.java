package com.apexinfo.livecloud.server.plugins.product.ai.model.unifyApi;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AgentControlModel
 * @date 2025/2/25 19:06
 * @Description: 智能体控制台模型
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AgentFile {
    private String fileName;
    private byte[] data;
    public AgentFile() {
    }

    public AgentFile(String fileName, byte[] data) {
        this.fileName = fileName;
        this.data = data;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }
}
