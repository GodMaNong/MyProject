package com.apexinfo.livecloud.server.plugins.product.ai.model;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName ModelData
 * @date 2025/6/16 10:57
 * @Description: 模型配置数据
 */
public class ModelData {
    private int deployMethod;
    private String url;
    private String key;
    private String code;
    private String name;
    private int documentMethod;
    private String docUploadUrl;
    private String type;
    private List<ModelParam> params;
    public int getDeployMethod() {
        return deployMethod;
    }
    public void setDeployMethod(int deployMethod) {
        this.deployMethod = deployMethod;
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
    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public List<ModelParam> getParams() {
        return params;
    }
    public void setParams(List<ModelParam> params) {
        this.params = params;
    }

    public int getDocumentMethod() {
        return documentMethod;
    }

    public void setDocumentMethod(int documentMethod) {
        this.documentMethod = documentMethod;
    }

    public String getDocUploadUrl() {
        return docUploadUrl;
    }

    public void setDocUploadUrl(String docUploadUrl) {
        this.docUploadUrl = docUploadUrl;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
