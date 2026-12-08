package com.apexinfo.livecloud.server.plugins.product.ai.model.operate;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName ConversationData
 * @date 2026/7/30 19:34
 * @Description: todo
 */
public class ConversationData {
    private int id;
    private String name;
    private String data;


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
