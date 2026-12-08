package com.apexinfo.livecloud.server.plugins.product.ai.knowledge.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName KnowledgeData
 * @date 2025/10/14 15:32
 * @Description: todo
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnowledgeUploadResponse {
    private String code;
    private int sum;
    private int success;
    private int fail;
    private List<KnowledgeUploadResult> detail;

    public KnowledgeUploadResponse() {
    }

    public KnowledgeUploadResponse(String code, int sum, int success, int fail) {
        this.code = code;
        this.sum = sum;
        this.success = success;
        this.fail = fail;
        this.detail = new LinkedList<>();
    }

    public void buildSuccess(){
        this.success++;
    }

    public void buildFail(){
        this.fail++;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getSum() {
        return sum;
    }

    public void setSum(int sum) {
        this.sum = sum;
    }

    public int getSuccess() {
        return success;
    }

    public void setSuccess(int success) {
        this.success = success;
    }

    public int getFail() {
        return fail;
    }

    public void setFail(int fail) {
        this.fail = fail;
    }

    public List<KnowledgeUploadResult> getDetail() {
        return detail;
    }

    public void setDetail(List<KnowledgeUploadResult> detail) {
        this.detail = detail;
    }
}
