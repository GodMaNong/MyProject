package com.apexinfo.livecloud.server.plugins.product.ai.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName VectorQuantity
 * @date 2025/3/11 23:20
 * @Description: todo
 */
public class VectorQuantity {
    private String md5;
    private String code;
    private String content;

    public VectorQuantity() {
    }

    public VectorQuantity(String md5, String code, String content) {
        this.md5 = md5;
        this.code = code;
        this.content = content;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMd5() {
        return md5;
    }

    public void setMd5(String md5) {
        this.md5 = md5;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
