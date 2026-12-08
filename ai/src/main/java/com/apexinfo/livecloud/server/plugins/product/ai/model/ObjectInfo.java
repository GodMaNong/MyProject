package com.apexinfo.livecloud.server.plugins.product.ai.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName ObjectInfo
 * @date 2025/3/19 18:01
 * @Description: todo
 */
public class ObjectInfo {
    private String fid;
    private String describe;
    private String type;
    private String srcTab;
    private String objectCode;
    public String getFid() {
        return fid;
    }

    public void setFid(String fid) {
        this.fid = fid;
    }

    public String getDescribe() {
        return describe;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSrcTab() {
        return srcTab;
    }

    public void setSrcTab(String srcTab) {
        this.srcTab = srcTab;
    }

    public String getObjectCode() {
        return objectCode;
    }

    public void setObjectCode(String objectCode) {
        this.objectCode = objectCode;
    }
}
