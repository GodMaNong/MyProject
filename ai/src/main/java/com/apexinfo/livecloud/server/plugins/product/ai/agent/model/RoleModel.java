package com.apexinfo.livecloud.server.plugins.product.ai.agent.model;

import com.apexinfo.livecloud.common.util.Util;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.model.AIAbility;
import com.apexinfo.livecloud.server.plugins.product.ai.model.AgentModel;
import com.apexinfo.livecloud.server.plugins.product.unify.api.UnifyApiParamData;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName RoleModel
 * @date 2025/2/19 22:49
 * @Description: 智能体角色模型
 */
public class RoleModel extends UnifyApiParamData {
    private String id;
    private String name;
    private String description;
    private String picture;
    private String model;
    private boolean system;
    private AIAbility ability;
    private List<String> tagCode;

    private String openingRemarks;

    public RoleModel() {
    }
    public RoleModel(String name, String description, String picture) {
        this.name = name;
        this.description = description;
        this.picture = picture;
    }
    public RoleModel(AgentModel agentModel) {
        this.id = agentModel.getCode();
        this.name = agentModel.getName();
        this.description = agentModel.getDescription();
        this.picture = agentModel.getPicture();
        this.system = true;
        this.ability = agentModel.getAbility();
        this.tagCode = agentModel.getTagCode();

        try {
            this.openingRemarks = agentModel.buildOpeningRemarks();
        } catch (Exception e) {
            this.openingRemarks = agentModel.getOpeningRemarks();
        }
    }

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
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
    public String getPicture() {
        return picture;
    }
    public void setPicture(String picture) {
        this.picture = picture;
    }
    public boolean isSystem() {
        return system;
    }
    public void setSystem(boolean system) {
        this.system = system;
    }
    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        this.model = model;
    }

    public AIAbility getAbility() {
        return ability;
    }

    public void setAbility(AIAbility ability) {
        this.ability = ability;
    }

    public List<String> getTagCode() {
        return tagCode;
    }

    public void setTagCode(List<String> tagCode) {
        this.tagCode = tagCode;
    }

    public String getOpeningRemarks() {
        if (Util.isEmpty(openingRemarks)){
            return AIConstant.I18N_MESSAGE_WELCOME;
        }
        return openingRemarks;
    }

    public void setOpeningRemarks(String openingRemarks) {
        this.openingRemarks = openingRemarks;
    }
}
