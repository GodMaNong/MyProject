package com.apexinfo.livecloud.server.plugins.product.ai.model;

import java.util.Map;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName UIPageModel
 * @date 2026/2/9 10:40
 * @Description: todo
 */
public class UIPageModel {
    private String name;
    private String pluginId;
    private Map<String, String> i18n;
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPluginId() {
        return pluginId;
    }

    public void setPluginId(String pluginId) {
        this.pluginId = pluginId;
    }

    public Map<String, String> getI18n() {
        return i18n;
    }

    public void setI18n(Map<String, String> i18n) {
        this.i18n = i18n;
    }
}
