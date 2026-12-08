package com.apexinfo.livecloud.server.plugins.product.ai.model.studio;

import com.apex.util.Util;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIAgent
 * @date 2026/3/30 14:51
 * @Description: todo
 */
public class AIObjectTable {
    private String table;//表名
    private String idField;//id字段名
    private Object id;//id值
    private String type;//类型
    private List<AIAgentParam> params;
    private List<String> files;

    public AIObjectTable() {
    }

    public AIObjectTable(String table) {
        this.table = table;
    }

    public AIObjectTable(String table, String idField, Object id) {
        this.table = table;
        this.idField = idField;
        this.id = id;
    }

    public AIObjectTable(String table, Object id) {
        this.table = table;
        this.id = id;
    }

    public AIObjectTable(String table, String idField, Object id, String type) {
        this.table = table;
        this.idField = idField;
        this.id = id;
        this.type = type;
    }

    /**
     * 添加AI对象参数
     * @param param
     */
    public AIObjectTable addAIObjectParams(AIAgentParam param) {
        if (params == null){
            params = new LinkedList<>();
        }
        params.add(param);
        return this;
    }
    /**
     * 添加AI对象参数
     * @param name
     * @param description
     * @return
     */
    public AIObjectTable addAIObjectParams(String name, String description) {
        if (params == null){
            params = new LinkedList<>();
        }
        AIAgentParam param = new AIAgentParam(name, description);
        params.add(param);
        return this;
    }


    /**
     * 添加AI对象参数
     * @param name
     * @param description
     * @return
     */
    public AIObjectTable addAIObjectParams(String name, String description, String value, boolean show) {
        if (params == null){
            params = new LinkedList<>();
        }
        AIAgentParam param = new AIAgentParam(name, description, value, show);
        params.add(param);
        return this;
    }
    /**
     * 添加AI对象参数
     * @param name
     * @param description
     * @return
     */
    public AIObjectTable addAIParseField(String name, String description) {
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

    public String getTable() {
        return table;
    }

    public void setTable(String table) {
        this.table = table;
    }

    public String getIdField() {
        if (Util.isEmpty(idField)){
            return "ID";
        }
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
    public AIObjectTable addFiles(String file) {
        if (files == null){
            files = new LinkedList<>();
        }
        files.add(file);
        return this;
    }
    public List<String> getFiles() {
        return files;
    }

    public void setFiles(List<String> files) {
        this.files = files;
    }


    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
