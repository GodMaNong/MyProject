package com.apexinfo.livecloud.server.plugins.product.ai.model.attachment;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AgentAttachment
 * @date 2026/3/3 18:22
 * @Description: 配置表数据
 */
public class AgentAttachment {
    private int id;
    private String code;
    private String attachment;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getAttachment() {
        return attachment;
    }

    public void setAttachment(String attachment) {
        this.attachment = attachment;
    }
}
