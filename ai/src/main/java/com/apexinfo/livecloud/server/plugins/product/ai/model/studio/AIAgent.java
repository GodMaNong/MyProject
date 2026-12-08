package com.apexinfo.livecloud.server.plugins.product.ai.model.studio;

import com.apexinfo.livecloud.common.util.Util;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIAgent
 * @date 2026/3/30 14:51
 * @Description: todo
 */
public class AIAgent {
    private String code;//智能体代码
    private String message;//消息
    private String aiMessage;//消息
    private Map<String, String> params;//智能体参数
    private List<AIObjectTable> objectTableList;//对象代理列表;

    public AIAgent() {
    }
    public AIAgent addParams(String name, String value) {
        if (params == null){
            params = new HashMap<>();
        }
        params.put(name, value);
        return this;
    }
    public AIAgent addAIObjectTable(AIObjectTable objectTable) {
        if (objectTableList == null){
            objectTableList = new LinkedList<>();
        }
        objectTableList.add(objectTable);
        return this;
    }


    public AIObjectTable buildObjectTable(String table, String idField, Object id, String type) {
        return new AIObjectTable(table, idField, id, type);
    }
    public AIObjectTable buildObjectTable(String table, String idField, Object id) {
        return new AIObjectTable(table, idField, id);
    }

    public AIAgentParam buildParam(String name, String idField, Object id) {
        AIAgentParam aiAgentParam =  new AIAgentParam(name);
        aiAgentParam.setValue(name);
        AIObjectSubTable subTable = new AIObjectSubTable(idField, id);
        aiAgentParam.setSubTable(subTable);
        return aiAgentParam;
    }

    public AIObjectTable buildObjectTable(String table, Object id) {
        return new AIObjectTable(table, id);
    }
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public List<AIObjectTable> getObjectTableList() {
        return objectTableList;
    }

    public void setObjectTableList(List<AIObjectTable> objectTableList) {
        this.objectTableList = objectTableList;
    }

    public String getMessage() {
        return message;
    }

    public AIAgent setMessage(String message) {
        this.message = message;
        return this;
    }

    public Map<String, String> getParams() {
        return params;
    }

    public void setParams(Map<String, String> params) {
        this.params = params;
    }

    public String getAiMessage() {
        if (Util.isEmpty(aiMessage)){
            return message;
        }
        return aiMessage;
    }

    public AIAgent setAiMessage(String aiMessage) {
        this.aiMessage = aiMessage;
        return this;
    }

}
