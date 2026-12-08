package com.apexinfo.livecloud.server.plugins.product.ai.agent.model;

import com.apex.util.Util;
import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.model.AgentModel;
import com.apexinfo.livecloud.server.plugins.product.unify.api.UnifyApiParamData;

import java.util.*;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AgentConfigModel
 * @date 2025/5/13 9:48
 * @Description: todo
 */
public class AgentConfig extends UnifyApiParamData {
    private List<AgentModel> agentModels;
    private List<TagAgent> tags;
    private String appid;


    public AgentConfig() {
    }
    public void initPicture(){
        if (agentModels != null){
            for (AgentModel agentModel : agentModels) {
                agentModel.setPicture(ContextUtil.getContextPath() + AIConstant.PARAM_AI_DEFAULT_AI);
            }
        }
    }

    public void initTags(){
        if (agentModels != null && tags != null){
            Map<String, TagAgent> tagMap = new HashMap<>();
            for (TagAgent tagAgent : tags) {
                tagMap.put(tagAgent.getId(), tagAgent);
            }
            for (AgentModel agentModel : agentModels) {
                if (agentModel.getTagCode() != null && agentModel.getTagCode().size() > 0){
                    continue;
                }
                List<String> agentTagCode = new LinkedList<>();
                if (!Util.isEmpty(agentModel.getTagId())){
                    for (String tagId : agentModel.getTagId().split(";")) {
                        TagAgent tagAgent = tagMap.get(tagId);
                        agentTagCode.add(tagAgent.getCode());
                    }
                }
                agentModel.setTagCode(agentTagCode);
            }
        }
    }

    public AgentConfig(List<AgentModel> agentModels) {
        this.agentModels = agentModels;
    }

    public List<AgentModel> getAgentModels() {
        return agentModels;
    }

    public void setAgentModels(List<AgentModel> agentModels) {
        this.agentModels = agentModels;
    }

    public String getAppid() {
        return appid;
    }

    public void setAppid(String appid) {
        this.appid = appid;
    }

    public List<TagAgent> getTags() {
        return tags;
    }

    public void setTags(List<TagAgent> tags) {
        this.tags = tags;
    }
}
