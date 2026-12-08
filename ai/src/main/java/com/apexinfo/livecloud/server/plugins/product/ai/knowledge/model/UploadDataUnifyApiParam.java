package com.apexinfo.livecloud.server.plugins.product.ai.knowledge.model;

import com.apexinfo.livecloud.server.plugins.product.unify.api.UnifyApiParamData;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName KnowledgeUnifyConfig
 * @date 2025/10/21 11:45
 * @Description: todo
 */
public class UploadDataUnifyApiParam extends UnifyApiParamData {
    private int type;//上传数据的key
    private String key;//上传数据的key
    private String name;//上传数据的名称
    private String sign;//上传数据的签名
    private List<Knowledge> data;//上传的知识数据列表

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public List<Knowledge> getData() {
        return data;
    }

    public void setData(List<Knowledge> data) {
        this.data = data;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
}
