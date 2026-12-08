package com.apexinfo.livecloud.server.plugins.product.ai.model.studio;

import com.apexinfo.livecloud.common.util.Util;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIAgent
 * @date 2026/3/30 14:51
 * @Description: todo
 */
public class AIAgentParam {
    private String name;
    private String description;
    private String value;
    private String valueRange;
    private AIObjectSubTable subTable;
    private boolean show = true;

    public AIAgentParam() {
    }

    public AIAgentParam(String name) {
        this.name = name;
    }

    public AIAgentParam(String name, String description) {
        this.name = name;
        this.description = description;
    }
    public AIAgentParam(String name, String description, String value, boolean show) {
        this.name = name;
        this.description = description;
        this.value = value;
        this.show = show;
    }
    public AIAgentParam addAIObjectSubTableParam(String name, String description) {
        if (subTable == null) {
            return this;
        }
        subTable.addAIObjectParams(name, description);
        return this;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public String getValue() {
        if (Util.isEmpty(value)){
            return "";
        }
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getValueRange() {
        return valueRange;
    }

    public void setValueRange(String valueRange) {
        this.valueRange = valueRange;
    }

    public boolean isShow() {
        return show;
    }

    public void setShow(boolean show) {
        this.show = show;
    }

    public AIObjectSubTable getSubTable() {
        return subTable;
    }

    public void setSubTable(AIObjectSubTable subTable) {
        this.subTable = subTable;
    }
}
