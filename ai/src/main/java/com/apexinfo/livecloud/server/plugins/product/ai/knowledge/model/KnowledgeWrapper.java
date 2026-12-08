package com.apexinfo.livecloud.server.plugins.product.ai.knowledge.model;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName KnowledgeWrapper
 * @date 2025/10/17 18:40
 * @Description: todo
 */
public class KnowledgeWrapper {
    private List<Knowledge> knowledgeList;

    public KnowledgeWrapper() {
    }

    public KnowledgeWrapper(List<Knowledge> knowledgeList) {
        this.knowledgeList = knowledgeList;
    }

    public List<Knowledge> getKnowledgeList() {
        return knowledgeList;
    }

    public void setKnowledgeList(List<Knowledge> knowledgeList) {
        this.knowledgeList = knowledgeList;
    }
}
