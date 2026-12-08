package com.apexinfo.livecloud.server.plugins.product.ai.agent.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName TagAgent
 * @date 2026/6/5 20:14
 * @Description: todo
 */
public class TagAgent {
    private String id;
    private String name;
    private String code;
    private String i18n;

    public TagAgent() {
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

    public String getI18n() {
        return i18n;
    }

    public void setI18n(String i18n) {
        this.i18n = i18n;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
