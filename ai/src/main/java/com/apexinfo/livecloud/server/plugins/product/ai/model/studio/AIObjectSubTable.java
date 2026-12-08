package com.apexinfo.livecloud.server.plugins.product.ai.model.studio;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIAgent
 * @date 2026/3/30 14:51
 * @Description: todo
 */
public class AIObjectSubTable {
    private String idField;//id字段名
    private Object id;//id值
    private List<AIAgentParam> params;

    public AIObjectSubTable() {
    }

    public AIObjectSubTable(String idField, String field, Object id) {
        this.idField = idField;
        this.id = id;
    }
    public AIObjectSubTable(String idField, Object id) {
        this.idField = idField;
        this.id = id;
    }
    /**
     * 添加AI对象参数
     * @param name
     * @param description
     * @return
     */
    public AIObjectSubTable addAIObjectParams(String name, String description) {
        if (params == null){
            params = new LinkedList<>();
        }
        AIAgentParam param = new AIAgentParam(name, description);
        params.add(param);
        return this;
    }

    public List<AIAgentParam> getParams() {
        return params;
    }

    public void setParams(List<AIAgentParam> params) {
        this.params = params;
    }

    public String getIdField() {
        return idField;
    }

    public void setIdField(String idField) {
        this.idField = idField;
    }

    public Object getId() {
        return id;
    }

    public void setId(Object id) {
        this.id = id;
    }

}
