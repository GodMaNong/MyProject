package com.apexinfo.livecloud.server.plugins.product.ai.knowledge.model;

import com.apexinfo.livecloud.server.plugins.product.unify.api.UnifyApiParamData;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName KnowledgeUnifyConfig
 * @date 2025/10/21 11:45
 * @Description: todo
 */
public class KnowledgeUnifyConfig extends UnifyApiParamData {
    private String appid;//发送端appid
    private String modelCode;//模型编码
    private String dbCode;//数据库编码
    private String collectionName;//集合名称
    private String collectionCode;//集合编码
    private String description;//描述
    private int length;//集合长度
     private String similarity;//相似度

    public String getAppid() {
        return appid;
    }

    public void setAppid(String appid) {
        this.appid = appid;
    }

    public String getModelCode() {
        return modelCode;
    }

    public void setModelCode(String modelCode) {
        this.modelCode = modelCode;
    }

    public String getDbCode() {
        return dbCode;
    }

    public void setDbCode(String dbCode) {
        this.dbCode = dbCode;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(String collectionName) {
        this.collectionName = collectionName;
    }

    public String getCollectionCode() {
        return collectionCode;
    }

    public void setCollectionCode(String collectionCode) {
        this.collectionCode = collectionCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public String getSimilarity() {
        return similarity;
    }

    public void setSimilarity(String similarity) {
        this.similarity = similarity;
    }
}
