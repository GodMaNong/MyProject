package com.apexinfo.livecloud.server.plugins.product.ai.knowledge.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName KnowledgeData
 * @date 2025/10/14 15:32
 * @Description: todo
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnowledgeAPIResponse {
    private String key;
    private List<String> dataList;

    public KnowledgeAPIResponse() {
    }
    public KnowledgeAPIResponse(String key) {
        this.key = key;
    }

    public KnowledgeAPIResponse(String key, List<String> dataList) {
        this.key = key;
        this.dataList = dataList;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public List<String> getDataList() {
        return dataList;
    }

    public void setDataList(List<String> dataList) {
        this.dataList = dataList;
    }
}
