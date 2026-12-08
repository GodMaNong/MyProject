package com.apexinfo.livecloud.server.plugins.product.ai.model;

import java.util.Objects;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName OperateType
 * @date 2025/4/2 17:45
 * @Description: 操作功能
 */
public enum OperateType {
    CONFIRM("confirm", "选中"),
    ADD("add", "增加"),
    UPDATE("update", "修改"),
    DELETE("delete", "删除"),
    LIST("list", "获取列表");

    private String name;
    private String description;

    OperateType(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public static OperateType formValue(String name){
        for(OperateType operateType : OperateType.values()){
            if(Objects.equals(operateType.getName(), name)){
                return operateType;
            }
        }
        return LIST;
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
}
