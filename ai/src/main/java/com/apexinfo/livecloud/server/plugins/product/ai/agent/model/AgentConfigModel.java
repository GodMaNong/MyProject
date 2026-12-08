package com.apexinfo.livecloud.server.plugins.product.ai.agent.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AgentConfigModel
 * @date 2026/6/8 11:53
 * @Description: todo
 */
public class AgentConfigModel {
    private String id;
    private String md5;
    private String code;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMd5() {
        return md5;
    }

    public void setMd5(String md5) {
        this.md5 = md5;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
