package com.apexinfo.livecloud.server.plugins.product.ai.server;

import com.apex.form.User;
import com.apexinfo.livecloud.common.configuration.ConfigurationReader;
import com.apexinfo.livecloud.common.util.JsonObjectUtil;
import com.apexinfo.livecloud.common.util.ObjectUtil;
import com.apexinfo.livecloud.common.util.Util;
import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.common.exporter.Response;
import com.apexinfo.livecloud.server.core.context.PageContextFactory;
import com.apexinfo.livecloud.server.core.livebos.object.ObjectDefine;
import com.apexinfo.livecloud.server.core.param.ParamConfig;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.Util.HttpUtils;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.AgentService;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.RagService;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.AgentConfig;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.RoleModel;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.TagAgent;
import com.apexinfo.livecloud.server.plugins.product.ai.model.*;
import com.apexinfo.livecloud.server.plugins.product.ai.prompt.PromptService;
import com.apexinfo.livecloud.server.plugins.product.unify.config.service.ClientService;
import org.apache.log4j.Logger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.*;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIFactory
 * @date 2025/3/11 11:22
 * @Description: AI工厂服务
 */
public class AIFactory {
    private static final Logger logger = Logger.getLogger(PageContextFactory.class);
    private static AIFactory instance = null;

    private List<AIConfiguration> aiConfigurations = new ArrayList<>();
    private List<AgentModel> initAgentModels = new LinkedList<>();
    private List<AgentModel> agentModels = new LinkedList<>();
    private List<AIPromptModel> aiPromptModels = new LinkedList<>();
    private List<TagAgent> tagAgents = new LinkedList<>();
    private List<OperateConfiguration> operateConfigurations = new LinkedList<>();
    private Map<String, AIProcessService> aiProcessServiceMap = new HashMap<>();

    private static final String packages_agent = "apexinfo.configuration.product.AI.agent";
    private static final String packages_operate = "apexinfo.configuration.product.AI.operate";
    private static final String packages_prompt = "apexinfo.configuration.product.AI.prompt";
    private static final String packages_process = "apexinfo.configuration.product.AI.processor";

    public static AIFactory getInstance() {
        if (instance == null) {
            instance = new AIFactory();
        }
        return instance;
    }

    private AIFactory() {
    }

    public void registers(List<AIConfiguration> aiConfigurations) {
        this.aiConfigurations = aiConfigurations;
        initAgentModels = new LinkedList<>();
        agentModels = new LinkedList<>();
        tagAgents = new LinkedList<>();
        initAiConfigurations();
    }

    public void register() {
        try {
            if (initAgentModels == null || initAgentModels.size() == 0) {

                List<AIConfiguration> aiConfigurations = ConfigurationReader.INSTANCE.loadConfiguration(AIConfiguration.class, packages_agent);
                registers(aiConfigurations);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e, e);
        }
    }

    /**
     * 注册prompt
     * @return void
     */
    public void registerPrompt(){
        try {
            List<AIPromptConfiguration> aiConfigurations = ConfigurationReader.INSTANCE.loadConfiguration(AIPromptConfiguration.class, packages_prompt);
            registerPrompt(aiConfigurations);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e, e);
        }
    }


    /**
     * 注册prompt
     * @return void
     */
    public void registerOperate(){
        try {
            operateConfigurations = ConfigurationReader.INSTANCE.loadConfiguration(OperateConfiguration.class, packages_operate);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e, e);
        }
    }
    public void registerProcess() {
        try {
            List<AIProcessorConfiguration> aiConfigurations = ConfigurationReader.INSTANCE.loadConfiguration(AIProcessorConfiguration.class, packages_process);
            registerProcess(aiConfigurations);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e, e);
        }
    }
    /**
     * 注册ai处理器
     * @param aiProcessorConfigurations
     */
    public void registerProcess(List<AIProcessorConfiguration> aiProcessorConfigurations) {
        aiProcessServiceMap = new HashMap<>();
        if (aiProcessorConfigurations != null) {
            for (AIProcessorConfiguration aiProcessorConfiguration : aiProcessorConfigurations) {
                if (aiProcessorConfiguration == null){
                    continue;
                }
                for (ProcessConfiguration processConfiguration : aiProcessorConfiguration.getProcessor()) {
                    try {
                        if (processConfiguration == null){
                            continue;
                        }
                        AIProcessService aiProcessService = ObjectUtil.loadObject(processConfiguration.getProcessor(), AIProcessService.class);
                        aiProcessServiceMap.put(aiProcessorConfiguration.getEvent() + "_" + processConfiguration.getName(), aiProcessService);
                    } catch (Exception e) {
                        logger.error(e, e);
                        e.printStackTrace();
                    }
                }
            }
        }
    }
    /**
     * 构建处理器
     * @param code
     * @return
     */
    public AIProcessService buildProcessService(String code) {
        return aiProcessServiceMap.get(code);
    }
    /**
     * 注册prompt
     * @param aiPromptConfigurations
     */
    public void registerPrompt(List<AIPromptConfiguration> aiPromptConfigurations) {
        aiPromptModels = new LinkedList<>();
        if (aiPromptConfigurations != null) {
            for (AIPromptConfiguration aiPromptConfiguration : aiPromptConfigurations) {
                try {
                    if (aiPromptConfiguration != null && Util.nonEmpty(aiPromptConfiguration.getService())) {
                        PromptService promptService = ObjectUtil.loadObject(aiPromptConfiguration.getService(), PromptService.class);
                        AIPromptModel aiPromptModel = new AIPromptModel(aiPromptConfiguration.getName(), aiPromptConfiguration.getDescription(),
                                aiPromptConfiguration.getService());
                        aiPromptModel.setPromptService(promptService);
                        aiPromptModels.add(aiPromptModel);
                    }
                } catch (Exception e) {
                    logger.error(e, e);
                    e.printStackTrace();
                }
            }
        }
    }
    /**
     * 构建提示词
     * @param user
     * @param message
     * @param prompt
     * @return
     */
    public String buildPromptWord(User user, String message, String prompt){
        StringBuilder text = new StringBuilder();
        HttpServletRequest request = ContextUtil.getRequest();
        HttpServletResponse response = ContextUtil.getResponse();
        if (aiPromptModels != null && aiPromptModels.size() > 0){
            for (AIPromptModel aiPromptModel : aiPromptModels) {
                if (aiPromptModel.getPromptService() != null){
                    List<String> prompts = aiPromptModel.getPromptService().buildPrompt(request, response, user, message);
                    for (String word : prompts){
                        text.append(word);
                    }
                }
            }
        }
        text.append(prompt);
        return text.toString();
    }
    /**
     * 初始化AI配置
     * @return void
     */
    public void initAiConfigurations() {
        Boolean enable = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_ENABLED, "false", Boolean.class);
        if (aiConfigurations != null && enable) {
            //删除之前的图片配置
            agentModels = new LinkedList<>();
            initAgentModels = new LinkedList<>();
            for (AIConfiguration aiConfiguration : aiConfigurations) {
                if (aiConfiguration != null && Util.nonEmpty(aiConfiguration.getService())) {
                    AgentService agentService = ObjectUtil.loadObject(aiConfiguration.getService(), AgentService.class);
                    try {
                        List<VectorQuantity> vectorQuantities = agentService.register();
                        if (vectorQuantities != null && vectorQuantities.size() > 0){
                            VectorModel vectorModel = new VectorModel();
                            vectorModel.setVectorQuantities(vectorQuantities);
                            String url = buildrRegisterUrl();
                            HttpUtils.post(url, JsonObjectUtil.toJson(vectorModel), 10000);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    AgentModel agentModel = agentService.buildAgentModel();
                    agentModel.setService(aiConfiguration.getService());
//                    agentModel.setRoleService(agentService);
                    agentModel.setAuthCode(aiConfiguration.getCode());
                    agentModel.setChat(aiConfiguration.isChat());
                    agentModel.setAuthDescription(aiConfiguration.getDescription());
                    agentModel.setPrompt(aiConfiguration.getPrompt().getPrompt());
                    if (aiConfiguration.getRag() != null){
                        agentModel.setRags(aiConfiguration.getRag().getService());
                    }
                    if (aiConfiguration.getModel()!= null && aiConfiguration.getModel().split(AIConstant.SEP_2).length > 0){
                        agentModel.setModels(Arrays.asList(aiConfiguration.getModel().split(AIConstant.SEP_2)));
                    }
//                    agentModels.add(agentModel);//暂时开启所有模型
                    initAgentModels.add(agentModel);
                }
            }
            registerAgent();//注册功能
        }
    }


    private void registerAgent(){
        try {
            AgentConfig config = new AgentConfig(initAgentModels);
            config.setAppid(ClientService.getInstance().getAppId());
            String url = buildrAgentRegisterUrl();
            String response = HttpUtils.post(url, JsonObjectUtil.toJson(config), 10000);
            Response resp = JsonObjectUtil.toObject(response, Response.class);
            AgentConfig agentConfig = JsonObjectUtil.toObject(JsonObjectUtil.mapper.writeValueAsString(resp.getData()), AgentConfig.class);
            //初始化标签
            agentConfig.initTags();
            //保存数据
            agentModels = agentConfig.getAgentModels();
            tagAgents = agentConfig.getTags();
            AIInitService.getInstance().initPicture(agentModels);
        } catch (Exception e) {
            logger.error(e, e);
            e.printStackTrace();
        }
    }
    /**
     * 构建注册数据库url
     * @return
     */
    private String buildrRegisterUrl(){
        String url = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_CONNECT_URL, "", String.class);
        if (Util.isEmpty(url)){
            return url;
        }
        url = url + "/api/register";
        return url.replaceAll("(?<!:)/+", "/");
    }
    /**
     * 构建注册智能体url
     * @return
     */
    private String buildrAgentRegisterUrl(){
        String url = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_CONNECT_URL, "", String.class);
        if (Util.isEmpty(url)){
            return url;
        }
        url = url + "/api/registerAgent";
        return url.replaceAll("(?<!:)/+", "/");
    }

    /**
     * 根据权限获取智能体
     * @param user
     * @return
     */
    public List<RoleModel> buildAgentModels(User user, boolean hideAssistant) {
        List<RoleModel> roleModels = new LinkedList<>();
        for (AgentModel agentModel : agentModels) {
            if (user.hasRight(agentModel.getAuthCode()) || agentModel.getType() == 1){
                if (hideAssistant){
                    continue;
                }
                if (!agentModel.isChat()){
                    continue;
                }
                roleModels.add(new RoleModel(agentModel));
            }
        }
        return roleModels;
    }

    /**
     * 根据权限获取智能体
     * @param user
     * @return
     */
    public List<RoleModel> buildAgentModels(User user, String agent, boolean hideAssistant) {
        //初始化图片
        AIInitService.getInstance().initPicture(agentModels);
        List<RoleModel> roleModels = new LinkedList<>();
        if (hideAssistant){
            List<String> list = new ArrayList<>(Arrays.asList(agent.split(";")));
            for (AgentModel agentModel : agentModels) {
                if (user.hasRight(agentModel.getAuthCode()) || agentModel.getType() == 1){
                    if (list.contains(agentModel.getCode())){
                        roleModels.add(new RoleModel(agentModel));
                    }
                }
            }
        }else {
            for (AgentModel agentModel : agentModels) {
                if (user.hasRight(agentModel.getAuthCode()) || agentModel.getType() == 1){
                    if (!agentModel.isChat()){
                        continue;
                    }
                    roleModels.add(new RoleModel(agentModel));
                }
            }
        }
        return roleModels;
    }

    /**
     * 根据权限获取智能体
     * @param roleModels
     * @return
     */
    public List<TagAgent> buildAgentTags(List<RoleModel> roleModels) {
        List<TagAgent> tagAgentList = new LinkedList<>();
        if (tagAgents == null || roleModels == null){
            return tagAgentList;
        }
        Set<String> tagCodes = new HashSet<>();
        for (RoleModel roleModel : roleModels){
            if (roleModel == null || roleModel.getTagCode() == null){
                continue;
            }
            tagCodes.addAll(roleModel.getTagCode());
        }


        for (TagAgent tagAgent : tagAgents){
            if (tagCodes.contains(tagAgent.getCode())){
                tagAgentList.add(tagAgent);
            }
        }
        return tagAgentList;
    }


    /**
     * 获取所有智能体
     * @param hideModel
     * @return
     */
    public List<RoleModel> buildAgentModels(boolean hideModel) {
        List<RoleModel> roleModels = new LinkedList<>();
        for (AgentModel agentModel : agentModels) {
            if (!hideModel && !agentModel.isChat()){
                continue;
            }
            roleModels.add(new RoleModel(agentModel));
        }
        return roleModels;
    }

//    /**
//     * 获取代理模型组合
//     * @param user
//     * @return
//     */
//    public boolean buildAgentModels(User user, boolean hideModel) {
//        List<RoleModel> roleModels = new LinkedList<>();
//        for (AgentModel agentModel : agentModels) {
//            if (user.hasRight(agentModel.getAuthCode())){
//                if (!hideModel && !agentModel.isChat()){
//                    continue;
//                }
//                roleModels.add(new RoleModel(agentModel));
//            }
//        }
//        return roleModels;
//    }

    /**
     * 获取代理模型组合
     * @param user
     * @param id
     * @return
     */
    public RoleModel buildAgentModels(User user, String id) {
        for (AgentModel agentModel : agentModels) {
            if (user.hasRight(agentModel.getAuthCode()) && Objects.equals(agentModel.getCode(), id)){
                return new RoleModel(agentModel);
            }
        }
        return null;
    }
    /**
     * 获取代理模型组合
     * @param code
     * @return
     */
    public AgentModel buildAgentModel(String code) {
        for (AgentModel agentModel : agentModels) {
            if (Objects.equals(agentModel.getCode(), code)){
                return agentModel;
            }
        }
        return null;
    }

    /**
     * 获取代理模型组合
     * @param user
     * @param id
     * @return
     */
    public List<String> buildRagInfo(User user, String id) {
        List<String> rags = new LinkedList<>();
        for (AgentModel agentModel : agentModels) {
            if (user.hasRight(agentModel.getAuthCode()) && Objects.equals(agentModel.getCode(), id) && agentModel.getRags()!= null){
                agentModel.getRags().forEach(rag -> {
                    RagService ragService = ObjectUtil.loadObject(rag, RagService.class);
                    if (ragService!= null){
                        rags.addAll(ragService.buildRag());
                    }
                });
            }
        }
        return rags;
    }

    private String buildModel(List<String> aiModels, List<String> models){
        for (String model : models) {
            if (aiModels.contains(model)){
                return model;
            }
        }
        return null;
    }
    /**
     * 判断模型是否应用聊天平台
     * @param id
     * @return
     */
    public boolean buildAgentChat(String id) {
        if (Objects.equals(id, "0")){
            return true;
        }
        for (AgentModel agentModel : agentModels) {
            if (Objects.equals(agentModel.getCode(), id)){
                return agentModel.isChat();
            }
        }
        return false;
    }

    /**
     * 获取代理模型组合
     * @param user
     * @param id
     * @return
     */
    public AgentModel buildAgent(User user, String id) {
        for (AgentModel agentModel : agentModels) {
            if (user.hasRight(agentModel.getAuthCode()) && Objects.equals(agentModel.getCode(), id)){
                return agentModel;
            }
        }
        return null;
    }
    /**
     * 获取代理模型组合
     * @param user
     * @param code
     * @return
     */
    public String buildAgentService(User user, String code) {
        for (AgentModel agentModel : agentModels) {
            if (user.hasRight(agentModel.getAuthCode())
                    && Objects.equals(agentModel.getCode(), code)){
                return agentModel.getService();
            }
        }
        return null;
    }
    /**
     * 获取初始化代理模型组合
     * @param user
     * @param code
     * @return
     */
    public String buildInitAgentService(User user, String code) {
        for (AgentModel agentModel : initAgentModels) {
            if (user.hasRight(agentModel.getAuthCode()) && Objects.equals(agentModel.getCode(), code)){
                return agentModel.getService();
            }
        }
        return null;
    }
    /**
     * 获取代理模型组合
     * @param user
     * @param code
     * @return
     */
    public String buildPreprocessing(User user, String code) {
        for (AgentModel agentModel : agentModels) {
            if (user.hasRight(agentModel.getAuthCode()) && Objects.equals(agentModel.getCode(), code)){
                return agentModel.getPreprocessing();
            }
        }
        return null;
    }
    /**
     * 获取代理模型组合
     * @param user
     * @param code
     * @return
     */
    public String buildParse(User user, String code) {
        for (AgentModel agentModel : agentModels) {
            if (user.hasRight(agentModel.getAuthCode()) && Objects.equals(agentModel.getCode(), code)){
                return agentModel.getParse();
            }
        }
        return null;
    }
    /**
     * 获取代理模型组合
     * @param user
     * @param code
     * @return
     */
    public String buildInitParse(User user, String code) {
        for (AgentModel agentModel : initAgentModels) {
            if (user.hasRight(agentModel.getAuthCode()) && Objects.equals(agentModel.getCode(), code)){
                return agentModel.getParse();
            }
        }
        return null;
    }
    public List<AIConfiguration> getAiConfigurations() {
        return aiConfigurations;
    }

    public void setAiConfigurations(List<AIConfiguration> aiConfigurations) {
        this.aiConfigurations = aiConfigurations;
    }
    public List<ObjectDefine> getObjectDefines() {
        return toObjectDefines();
    }

    /**
     * 对象方法注册
     * @return
     */
    private List<ObjectDefine> toObjectDefines(){
        List<ObjectDefine> defs = new ArrayList<>();
        if (agentModels == null || agentModels.size() == 0){
            register();
        }
        if (agentModels == null || agentModels.size() == 0){
            return defs;
        }
        for (AgentModel agentModel : agentModels) {
            defs.add(agentModel.toObjectDefine());
        }
        return defs;
    }

    /**
     * 获取操作服务
     * @param operate
     * @return
     */
    public String getOperate(String operate){
        if (operateConfigurations == null || operateConfigurations.size() == 0){
            registerOperate();
        }
        if (operateConfigurations != null && operateConfigurations.size() > 0){
            for (OperateConfiguration operateConfiguration : operateConfigurations) {
                if (Objects.equals(operateConfiguration.getOperate(), operate)){
                    return operateConfiguration.getService();
                }
            }
        }
        return null;
    }
}
