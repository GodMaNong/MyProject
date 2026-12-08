package com.apexinfo.livecloud.server.plugins.product.ai.model;

import com.apexinfo.livecloud.common.util.Util;
import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.core.Core;
import com.apexinfo.livecloud.server.core.livebos.object.ObjectDefine;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import java.util.LinkedList;
import java.util.List;
/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AgentModel
 * @date 2025/3/11 11:41
 * @Description: 智能体模型
 */
public class AgentModel {
    private String code;
    private String authCode;
    private String authDescription;
    private boolean chat;
    private String name;
    private String description;
    private String picture;
    private String service;
    private String parse;
    private String preprocessing;
    private String model;
    private List<String> models;
    private String prompt;
    private List<String> rags;
    private String pdfExport;
    private int type;
    private int agentType;
    private AIAbility ability;
    private String pictureMd5;//图片文件md5
    private String tagId;//标签id
    private List<String> tagCode;//标签编码
    private String openingRemarks;//开场白
    private List<String> recommended;//推荐
    public AgentModel() {
    }

    public AgentModel(String code, String name, String description, String picture) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.picture = picture;
    }
    public AgentModel(String code, String name, String description, int type) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.type = type;
    }
    public AgentModel(String code, String name, String description, int type, AIAbility ability) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.type = type;
        this.ability = ability;
    }

    /**
     * 权限注册
     * @return
     */
    public ObjectDefine toObjectDefine() {
        ObjectDefine objectDefine = new ObjectDefine();
        objectDefine.setName(authCode);
        objectDefine.setDescribe(name);
        List<String> path = new LinkedList<>();
        path.add("智能体");
        objectDefine.setPath(path);
        return objectDefine;
    }


    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }
    public String getName() {
        return Core.i18n().getValue(name, name);
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescription() {
        return Core.i18n().getValue(description, description);
    }
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 获取智能体图片
     * @return
     */
    public String getPicture() {
        if (Util.isEmpty(picture)) {
            return ContextUtil.getContextPath() + AIConstant.PARAM_AI_DEFAULT_AI;
        }
        return picture;
    }
    public void setPicture(String picture) {
        this.picture = picture;
    }
    public String getService() {
        return service;
    }
    public void setService(String service) {
        this.service = service;
    }
    public String getParse() {
        return parse;
    }
    public void setParse(String parse) {
        this.parse = parse;
    }
    public String getPreprocessing() {
        return preprocessing;
    }
    public void setPreprocessing(String preprocessing) {
        this.preprocessing = preprocessing;
    }
    public String getAuthCode() {
        return authCode;
    }
    public void setAuthCode(String authCode) {
        this.authCode = authCode;
    }
    public boolean isChat() {
        return chat;
    }
    public void setChat(boolean chat) {
        this.chat = chat;
    }
    public String getAuthDescription() {
        return authDescription;
    }
    public void setAuthDescription(String authDescription) {
        this.authDescription = authDescription;
    }
    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        this.model = model;
    }
    public List<String> getModels() {
        return models;
    }
    public void setModels(List<String> models) {
        this.models = models;
    }
    public String getPrompt() {
        return prompt;
    }
    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
    public List<String> getRags() {
        return rags;
    }
    public void setRags(List<String> rags) {
        this.rags = rags;
    }
    public int getType() {
        return type;
    }
    public void setType(int type) {
        this.type = type;
    }

    public String getPdfExport() {
        return pdfExport;
    }

    public void setPdfExport(String pdfExport) {
        this.pdfExport = pdfExport;
    }

    public AIAbility getAbility() {
        return ability;
    }

    public void setAbility(AIAbility ability) {
        this.ability = ability;
    }

    public int getAgentType() {
        return agentType;
    }

    public void setAgentType(int agentType) {
        this.agentType = agentType;
    }

    public String getTagId() {
        return tagId;
    }

    public void setTagId(String tagId) {
        this.tagId = tagId;
    }

    public String getPictureMd5() {
        return pictureMd5;
    }

    public void setPictureMd5(String pictureMd5) {
        this.pictureMd5 = pictureMd5;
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

    public List<String> getRecommended() {
        return recommended;
    }

    public void setRecommended(List<String> recommended) {
        this.recommended = recommended;
    }

    /**
     * 构建打开提示词
     * @return
     * @throws Exception
     */
    public String buildOpeningRemarks() throws Exception {
        if (getRecommended() == null || getRecommended().size() == 0){
            return getOpeningRemarks();
        }
        //手写拼装 ai.select 的 plugin 块，与下游已验证可解析的多行格式完全一致（\t 缩进、数组每行一项、plugin 块前后留空行）
        StringBuilder plugin = new StringBuilder();
        plugin.append("\n\n```plugin\n");
        plugin.append("{\n");
        plugin.append("\t\"name\": \"ai.select\",\n");
        plugin.append("\t\"response\": {\n");
        plugin.append("\t\t\"select\": [\n");
        List<String> recommended = getRecommended();
        for (int i = 0; i < recommended.size(); i++) {
            plugin.append("\t\t\t\"").append(escapeJson(recommended.get(i))).append("\"");
            if (i < recommended.size() - 1) {
                plugin.append(",");
            }
            plugin.append("\n");
        }
        plugin.append("\t\t]\n");
        plugin.append("\t}\n");
        plugin.append("}\n");
        plugin.append("```\n");
        return getOpeningRemarks() + plugin.toString();
    }

    /**
     * JSON 字符串转义，避免 recommended 中的特殊字符破坏 plugin 块结构
     * @param s
     * @return
     */
    private static String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
