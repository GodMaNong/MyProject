package com.apexinfo.livecloud.server.plugins.product.ai.server;

import com.apex.form.*;
import com.apex.livebos.tool.security.Utils;
import com.apex.util.F;
import com.apexinfo.livecloud.common.configuration.Property;
import com.apexinfo.livecloud.common.util.JsonObjectUtil;
import com.apexinfo.livecloud.common.util.ObjectUtil;
import com.apexinfo.livecloud.common.util.Util;
import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.common.HttpParam;
import com.apexinfo.livecloud.server.common.HttpUrl;
import com.apexinfo.livecloud.server.common.LBUtil;
import com.apexinfo.livecloud.server.common.exporter.Response;
import com.apexinfo.livecloud.server.core.Core;
import com.apexinfo.livecloud.server.core.cache.CacheStorage;
import com.apexinfo.livecloud.server.core.cache.CacheStorageManager;
import com.apexinfo.livecloud.server.core.fragment.ComponentConfiguration;
import com.apexinfo.livecloud.server.core.fragment.ComponentConfigurationManager;
import com.apexinfo.livecloud.server.core.helper.Helper;
import com.apexinfo.livecloud.server.core.i18n.I18NManager;
import com.apexinfo.livecloud.server.core.param.ParamConfig;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.Util.Base64ImageUtils;
import com.apexinfo.livecloud.server.plugins.product.ai.Util.HttpUtils;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.AgentService;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.RoleModel;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.RoleModelData;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.RoleResponse;
import com.apexinfo.livecloud.server.plugins.product.ai.mapper.AIMapper;
import com.apexinfo.livecloud.server.plugins.product.ai.mapper.impl.AIMapperImpl;
import com.apexinfo.livecloud.server.plugins.product.ai.model.*;
import com.apexinfo.livecloud.server.plugins.product.ai.model.studio.AIAgent;
import com.apexinfo.livecloud.server.plugins.product.ai.model.studio.AIAgentParam;
import com.apexinfo.livecloud.server.plugins.product.ai.model.studio.AIObjectTable;
import com.apexinfo.livecloud.server.plugins.product.ai.model.unifyApi.AgentControlModel;
import com.apexinfo.livecloud.server.plugins.product.ai.operate.OperateService;
import com.apexinfo.livecloud.server.plugins.product.ai.parse.ParseContext;
import com.apexinfo.livecloud.server.plugins.product.ai.parse.service.CommonParseContext;
import com.apexinfo.livecloud.server.plugins.product.uischeme.UISchemeService;
import com.apexinfo.livecloud.server.plugins.product.unify.config.service.ClientService;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.commons.fileupload.FileItem;
import org.apache.log4j.Logger;
import org.springframework.http.HttpHeaders;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.commons.CommonsMultipartFile;
import org.springframework.web.reactive.function.BodyExtractors;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.SignalType;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIService
 * @date 2025/2/17 12:01
 * @Description: AI服务控制类
 */
public class AIService extends AIBaseService{
    private static AIService instance = null;
    //    private IForgetPasswordMapper dao;
    protected AIMapper aiMapper;
    private static final Logger logger = Logger.getLogger(AIService.class);
    public static final Long CACHE_TIME = 3600000L;
    private WebClient webClient = null;
    private HttpHeaders headers = null;
    private static final String FILE_TABLE_AI_ROLE = "T_Sys_AIRole";
    private static final String FILE_FIELD_AI_ROLE = "FPicture";
    private CacheStorage cacheStorage = CacheStorageManager.INSTANCE.getCacheStorage();
    private static final ExecutorService executorService = Executors.newFixedThreadPool(10);


    public static AIService getInstance() {
        if (instance == null) {
            instance = new AIService();
        }
        return instance;
    }

    protected AIService() {
        init();
    }

    private void init() {
        aiMapper = new AIMapperImpl();
        initHeaders();
        initWebClient();
    }

    public String getMasterUrl() {
        return HttpUrl.build().setUri(AIConstant.CONTROLLER_CONFIG).setParam(new HttpParam(AIConstant.PARAM_TOOLBAR, AIConstant.PARAM_TOOLBAR)).toUrl();
    }
    public String getIndexUrl() {
        return HttpUrl.build().setUri(AIConstant.CONTROLLER_INDEX).setParam(new HttpParam(AIConstant.PARAM_EVENT, AIConstant.PARAM_EVENT_AI)).toUrl();
    }

    public boolean isEnableDisplayPosition(String key){
        boolean enable = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_ENABLED, "false", Boolean.class);
        if (!enable){
            return false;
        }

        if (Objects.equals("window", key)){
            return true;
        }
        String displayPosition = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_CONNECT_DISPLAY_POSITION, "sidebar", String.class);
        if (Util.isEmpty(displayPosition)){
            return false;
        }
        for (String position : displayPosition.split(AIConstant.SEP_2)){
            if (Objects.equals(position, key)){
                return true;
            }
        }
        return false;
    }

    /**
     * 初始化配置
     * @param agent
     * @param hideModel
     * @param hideAssistant
     * @param toolbar
     * @return
     */
    public UiConfig initCache(String agent, String hideModel, String hideAssistant, String toolbar, String operate, String enable, String mode){
        UiConfig uiConfig = cacheStorage.get(agent + "_" + hideModel + "_" + hideAssistant + "_" + toolbar + "_" + operate);
        if (uiConfig == null || Util.isEmpty(uiConfig.getToken())){
            String token = Util.getRandomID();
            uiConfig = new UiConfig(agent, hideModel, hideAssistant, toolbar, token, operate, mode);
            uiConfig.setEnable(F.toBoolean(enable));
        }
        cacheStorage.put(agent + "_" + hideModel + "_" + hideAssistant + "_" + toolbar, uiConfig, CACHE_TIME);
        cacheStorage.put(uiConfig.getToken(), uiConfig, CACHE_TIME);
        return uiConfig;
    }

    /**
     * 初始化配置
     * @param request
     * @param response
     * @param toolbar
     * @return
     */
    public UiConfig buildCache(HttpServletRequest request, HttpServletResponse response, String toolbar, String token, String operate, String mode){

        if (!Util.isEmpty(token)){
            UiConfig uiConfig = cacheStorage.get(token);
            if (uiConfig != null){
                //如果外部参数设置mode,需要优先走外部mode
                if (!Util.isEmpty(mode)){
                    uiConfig.setMode(mode);
                }
                if (Util.isEmpty(uiConfig.getToolbar())){
                    uiConfig.setToolbar(toolbar);
                }
                return uiConfig;
            }
        }

        boolean hideAssistant = Boolean.parseBoolean(request.getParameter(AIConstant.PARAM_HIDE_ASSISTANT));
        boolean hideRecord = Boolean.parseBoolean(request.getParameter(AIConstant.PARAM_HIDE_RECORD));
        boolean hideCreate = Boolean.parseBoolean(request.getParameter(AIConstant.PARAM_HIDE_CREATE));
        String agent = request.getParameter(AIConstant.PARAM_AGENT);
        return new UiConfig(hideRecord, hideCreate, agent ,String.valueOf(true), hideAssistant, toolbar, token, operate, mode);
    }


    public SessionRecordAttachment uploadFile(MultipartFile file) throws SQLException {
        SessionRecordAttachment attachment = new SessionRecordAttachment();

        attachment.setType(Base64ImageUtils.getFileTypeFlag(file.getOriginalFilename()));
        attachment.setName(file.getOriginalFilename());
        long id = aiMapper.insertContentItem();
        attachment.setId(String.valueOf(id));

        try {
            MultiDocumentInfo multiDocumentInfo = new MultiDocumentInfo();
            List<DocEntry> entries = new LinkedList<>();
            int sequence = 1;
            ImageStreamInfo imageStreamInfo =  new ImageStreamInfo(new ByteArrayInputStream(file.getBytes()), file.getOriginalFilename(), file.getSize());
            DocEntry docEntry =  getDocEntry(imageStreamInfo, String.valueOf(0));
            entries.add(docEntry);

            multiDocumentInfo.setNextId(sequence);
            multiDocumentInfo.setEntries(entries);
            FormBuilder formBuilder = FormBuilder.create(AIConstant.PARAM_AGENT_ATTACHMENT);
            FormObject formObject = formBuilder.getFormObject(attachment.getId());

            updateFile(multiDocumentInfo, formBuilder, formObject, AIConstant.PARAM_ATTACHMENT);
        } catch (IOException e) {
            e.printStackTrace();
        }
        attachment.setUrl(buildAttachmentFileUrl(attachment.getId(), attachment.getType()));
      return attachment;
    }

    /**
     *
     * @return
     */
    private String buildAttachmentFileUrl(String id, int type){
        return LBUtil.getFileViewLink(AIConstant.PARAM_AGENT_ATTACHMENT, AIConstant.PARAM_ATTACHMENT, id, "0");
    }

    /**
     * 上传文件
     * @param id
     * @param file
     * @throws SQLException
     */
    private void uploadTempFile(String id, MultipartFile file, String operate) throws SQLException {
        FormBuilder fb = FormBuilder.create(AIConstant.PARAM_AGENT_ATTACHMENT);
        FormObject formObject = fb.getFormObject(id);
        CommonsMultipartFile cmfile = (CommonsMultipartFile) file;
        FileItem fileitem = cmfile.getFileItem();

        UploadDocument doc = new UploadDocument(fileitem);
        Column colFile = formObject.getColumn(AIConstant.PARAM_ATTACHMENT);
        colFile.setValue(fileitem.getName());
        colFile.setDocument(doc);
        formObject.setOperate(operate);
        try {
            fb.doOperate(formObject);
        } catch (SQLException e) {
            logger.error(e,e);
            e.printStackTrace();
        }
    }

    /**
     * 获取模型配置
     * @param request
     * @param response
     * @param user
     * @return
     */
    public RoleModelData getConfig(HttpServletRequest request, HttpServletResponse response, User user, String agent
            , boolean hideModel, boolean hideAssistant, String toolbar, String operate, String mode){
        RoleModelData roleModelData = new RoleModelData();
        String messageId = request.getParameter(AIConstant.PARAM_MESSAGE_ID);
        List<SessionRecordData> sessionRecordData = new LinkedList<>();

        SessionRecord sessionRecord = aiMapper.getMessageRecord(user.getId(), messageId);
        if (sessionRecord != null && !AIFactory.getInstance().buildAgentChat(sessionRecord.getAgent()) && !Util.isEmpty(messageId) && messageId.length() == 32){
            messageId = null;
        }

        if (Util.isEmpty(messageId)){
            messageId = Util.getRandomID();
        }
        //获取智能体
        roleModelData.setRoleModel(buildRoleResponse(user,  agent, hideAssistant, operate));


        //window作为弹窗打开，不需要记录历史记录
        List<SessionRecord> sessionRecords = new LinkedList<>();
        if (!Objects.equals(toolbar, AIConstant.PARAM_WINDOW)){
            SessionRecord sessionRecord1  = buildRecordList(user, messageId, 0, agent, operate);
            sessionRecords = sessionRecord1.getSessionRecordList();
//            sessionRecords = aiMapper.getMessageRecordByUser(user.getId(), 0);
            sessionRecordData = buildRecordData(messageId, user, roleModelData.getRoleModel().getRole());

        }else{
            if (!Util.isEmpty(agent)){
                String service = AIFactory.getInstance().buildAgentService(user, agent);
                if (!Util.isEmpty(service)){
                    AgentService agentService = ObjectUtil.loadObject(service, AgentService.class);
                    sessionRecordData = agentService.initSessionRecordData();
                }
            }
        }

        //设置对话历史记录
        roleModelData.setRecords(sessionRecords);
        //设置当前对话记录ID
        roleModelData.setMessageId(messageId);
        roleModelData.setEnabled(true);
        roleModelData.setData(sessionRecordData);
        roleModelData.setTitle("新对话");

        roleModelData.setHideModel(hideModel);
        if (hideAssistant) {
            List<String> list = new ArrayList<>(Arrays.asList(agent.split(";")));
            if (list.size() > 1) {
                hideAssistant = false;
            }
        }
        roleModelData.setHideAssistant(hideAssistant);
        String url = HttpUrl.build()
                .setUri(AIConstant.CONTROLLER_UI)
                .setParams(new HttpParam(AIConstant.PARAM_EVENT, "ai.ui"))
                .toUrl();
        roleModelData.setIndexUrl(url);
        com.apexinfo.livecloud.server.common.UserInfo userInfo1 = LBUtil.getUserInfo(user);
        UserInfo userInfo = new UserInfo(userInfo1);
        roleModelData.setUserInfo(userInfo);
        roleModelData.setI18n(I18NManager.getInstance().getLocaleMap(Collections.singletonList("apexinfo.i18n.product.ai.page"), I18NManager.getInstance().getCurrLocale()));

        roleModelData = buildOperateResponse(request, response, operate, roleModelData);
        List<UIPageModel> uiPageModels = loadPlugin();
        //AI插件加载
        roleModelData.setUiPageModels(uiPageModels);
        buildMode(roleModelData, mode);
        return roleModelData;
    }

    /**
     * 构建AI显示模式
     * @param roleModelData
     */
    private void buildMode(RoleModelData roleModelData, String mode){
        if (Util.isEmpty(mode)){
            roleModelData.setMode(ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_SHOW_MODE, AIConstant.DEFAULT_MODE, Integer.class));
        }else {
            roleModelData.setMode(F.toInt(mode));
        }
        roleModelData.setOperateLocation(ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_OPERATION_DISPLAYS_LOCATION, AIConstant.DEFAULT_MODE, Integer.class));
        roleModelData.setAIPicture(ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_INTERFACE_DEFAULT_PROFILE_PICTURE_URL, ""));
        roleModelData.setWelcomeMessage(ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_DEFAULT_PROFILE_PICTURE_SLOGAN, ""));
    }

    /**
     * AI插件加载
     * @return
     */
    private List<UIPageModel> loadPlugin(){
        List<ComponentConfiguration> configurations = ComponentConfigurationManager.getInstance().getAffiliations(AIConstant.PARAM_PLUGIN_AI);
        List<UIPageModel> uiPageModels = new LinkedList<>();
        for (ComponentConfiguration componentConfiguration : configurations){
            UIPageModel pluginInfo = new UIPageModel();
            if (Helper.getInstance().isMobile()){
                if (Util.isEmpty(componentConfiguration.getMobileId())){
                    continue;
                }
                pluginInfo.setPluginId(componentConfiguration.getMobileId());
            }else {
                if (Util.isEmpty(componentConfiguration.getPluginId())){
                    continue;
                }
                pluginInfo.setPluginId(componentConfiguration.getPluginId());
            }
            pluginInfo.setName(componentConfiguration.getName());
            if (!Util.isEmpty(componentConfiguration.getPluginName())){
                pluginInfo.setName(componentConfiguration.getPluginName());
            }
            List<Property> properties = componentConfiguration.getProperty();
            for (Property property : properties){
                if (!Objects.equals(AIConstant.PARAM_I18N, property.getName())){
                    continue;
                }
                Locale locale = SystemConfig.INSTANCE.getDefaultLocale();
                Map<String, String> localeMap = I18NManager.getInstance().getLocaleMap(property.getValue(), locale);
                pluginInfo.setI18n(localeMap);
            }
            uiPageModels.add(pluginInfo);
        }
        return uiPageModels;
    }
    /**
     *
     * @param request
     * @param response
     * @param operate
     * @return
     */
    private RoleModelData buildOperateResponse(HttpServletRequest request, HttpServletResponse response, String operate, RoleModelData roleModelData){
        if (!Util.isEmpty(operate)){
            String service = AIFactory.getInstance().getOperate(operate);
            OperateService agentService = ObjectUtil.loadObject(service, OperateService.class);
            roleModelData = agentService.buildAgentModel(request, response, roleModelData);
        }
        return roleModelData;
    }


    /**
     * 构建会话数据记录
     * @param messageId
     * @param user
     * @return
     */
    private List<SessionRecordData> buildRecordData(String messageId, User user, RoleModel roleModel){
        List<SessionRecordData> sessionRecordDataList = new LinkedList<>();
        if (!Util.isEmpty(messageId)){
            try {
                List<SessionRecordData> sessionRecordData = buildRecordData(user, messageId);
                sessionRecordDataList.addAll(sessionRecordData);
            } catch (Exception e) {
            }
        }
        if (sessionRecordDataList.size() == 0){
            sessionRecordDataList.add(new SessionRecordData(roleModel.getOpeningRemarks(), 1));
        }
        return sessionRecordDataList;
    }

    /**
     * 添加角色模型
     * @param user
     * @param name
     * @param description
     * @return
     */
    public RoleResponse operateRole(User user, String id, String name, String description, MultipartFile file, String operate){
        OperateType operateType = OperateType.formValue(operate);
        switch (operateType){
            case ADD:
                return addRole(user, name, description, file);
            case UPDATE:
                return updateRole(user, id, name, description, file);
//            case DELETE:
//                return deleteRole(user, id);
            case CONFIRM:
                return confirmRole(user, id);
        }
        return buildRoleResponse(user, null, false, null);
    }

    /**
     * 添加角色模型
     * @param user
     * @param name
     * @param description
     * @param file
     * @return
     */
    public RoleResponse addRole(User user, String name, String description, MultipartFile file){
        long id = aiMapper.addRole(name, description);
        try {
            if (file != null){
                uploadFile(String.valueOf(id), file, "Update");
            }
        } catch (SQLException e) {
            logger.error(e,e);
            e.printStackTrace();
        }
        return buildRoleResponse(user, null, true, null);
    }
    /**
     * 确认角色
     * @param user
     * @param id
     * @return
     */
    public RoleResponse confirmRole(User user, String id){
        user.getPreferences().setProperty(AIConstant.PREFERENCE_UI_AI_ID, id);
        user.savePreferences();

        return buildRoleResponse(user, id, false, null);
    }
    /**
     * 添加角色模型
     * @param user
     * @param id
     * @param name
     * @param description
     * @param file
     * @return
     */
    public RoleResponse updateRole(User user, String id, String name, String description, MultipartFile file){
        aiMapper.updateRole(id, name, description);
        try {
            if (file != null){
                uploadFile(id, file, "Update");
            }
        } catch (SQLException e) {
            logger.error(e,e);
            e.printStackTrace();
        }
        return buildRoleResponse(user, null, true, null);
    }


    /**
     * 上传文件
     * @param id
     * @param file
     * @throws SQLException
     */
    private void uploadFile(String id, MultipartFile file, String operate) throws SQLException {
        FormBuilder fb = FormBuilder.create(FILE_TABLE_AI_ROLE);
        FormObject formObject = fb.getFormObject(id);
        CommonsMultipartFile cmfile = (CommonsMultipartFile) file;
        FileItem fileitem = cmfile.getFileItem();

        UploadDocument doc = new UploadDocument(fileitem);
        Column colFile = formObject.getColumn(FILE_FIELD_AI_ROLE);
        colFile.setValue(fileitem.getName());
        colFile.setDocument(doc);
        formObject.setOperate(operate);
        try {
            fb.doOperate(formObject);
        } catch (SQLException e) {
            logger.error(e,e);
            e.printStackTrace();
        }
    }

    /**
     * 删除附件
     * @param id
     * @throws SQLException
     */
    private void deleteFile(String id, String operate) throws SQLException {
        FormBuilder fb = FormBuilder.create(FILE_TABLE_AI_ROLE);
        FormObject formObject = fb.getFormObject(id);
        formObject.setOperate(operate);
        try {
            fb.doOperate(formObject);
        } catch (SQLException e) {
            logger.error(e,e);
            e.printStackTrace();
        }
    }
    /**
     * 构建聊天
     * @param user
     * @param agent
     * @param agent
     * @param hideAssistant
     * @return
     */
    private RoleResponse buildRoleResponse(User user, String agent, boolean hideAssistant, String operate){
        List<RoleModel> roleModels = new LinkedList<>();
        //移除默认角色
        List<RoleModel> roleModelList = AIFactory.getInstance().buildAgentModels(user, agent, hideAssistant);

        if (Objects.equals(agent, AIConstant.PARAM_AI_FULL)){
            roleModelList.add(buildRoleModel());
        }else if (Objects.equals(operate, "aiControl")){
            roleModelList.add(buildRoleModel(agent));
        }

        //门户过滤
        roleModelList = filterPortalConfiguration(roleModelList, hideAssistant);


        //查询【按最新使用时间排序】的智能体列表
        List<String> agentList = aiMapper.getUseAgent();

        RoleModel roleModel = null;
        String selectAgent = user.getPreferences().getProperty(AIConstant.PREFERENCE_UI_AI_ID);
        //获取当前选中的角色（放到第一位）
        roleModel = buildRole(user, selectAgent, roleModelList);
        if (roleModel != null){
            roleModels.add(roleModel);
        }

        // ====================== 核心排序逻辑 ======================
        // 1. 先把 选中agent 从原列表移除，避免重复
        RoleModel finalRoleModel = roleModel;
        roleModelList.removeIf(rm -> Objects.equals(rm.getId(), finalRoleModel.getId()));

        // 2. 按照使用时间排序（用过的在前，没用过的在后）
        roleModelList.sort(Comparator.comparingInt(
                rm -> {
                    int index = agentList.indexOf(rm.getId());
                    // 在使用列表里：返回下标（越小越靠前）
                    // 不在使用列表里：返回极大值，排最后
                    return index != -1 ? index : Integer.MAX_VALUE;
                }
        ));

        // 3. 把排序后的所有角色追加到集合（第一位已经是指定agent）
        roleModels.addAll(roleModelList);
        // ==========================================================
        return new RoleResponse(roleModel, roleModels, AIFactory.getInstance().buildAgentTags(roleModels));
    }

    private List<RoleModel> filterPortalConfiguration(List<RoleModel> roleModelList, boolean hideAssistant){
        //如果是隐藏智能体没必要使用门户方法过滤，理论使用所有智能体
        if (hideAssistant){
            return roleModelList;
        }
        //判断使用配置
        List<SysPreference> sysPreferences =  aiMapper.getSysPreferencesByRefId(UISchemeService.getInstance().getUIScheme().getId());

        List<SysPreference> unSysPreferences =  aiMapper.getUnSysPreferencesByRefId(UISchemeService.getInstance().getUIScheme().getId());
        roleModelList = filterPortalPreference(sysPreferences, roleModelList);
        roleModelList =  filterUnPortalPreference(unSysPreferences, roleModelList);
        return roleModelList;
    }

    /**
     * 过滤门户偏好
     * @param sysPreferences
     * @param roleModelList
     * @return
     */
    private List<RoleModel> filterPortalPreference(List<SysPreference> sysPreferences, List<RoleModel> roleModelList){
        if (sysPreferences == null || sysPreferences.size() == 0 || roleModelList == null || roleModelList.size() == 0){
            return roleModelList;
        }
        List<String> roleModels = new LinkedList<>();
        for (SysPreference sysPreference : sysPreferences){
            if (Util.isEmpty(sysPreference.getValue())){
                continue;
            }
            roleModels.addAll(Arrays.asList(sysPreference.getValue().split(";")));
        }
        if (roleModels.size() == 0){
            return roleModelList;
        }
        List<RoleModel> roleModelLinkList = new LinkedList<>();
        for (RoleModel roleModel : roleModelList){
            if (!roleModels.contains(roleModel.getId())){
                continue;
            }
            roleModelLinkList.add(roleModel);
        }
        return roleModelLinkList;
    }
    /**
     * 过滤门户偏好
     * @param sysPreferences
     * @param roleModelList
     * @return
     */
    private List<RoleModel> filterUnPortalPreference(List<SysPreference> sysPreferences, List<RoleModel> roleModelList){
        if (sysPreferences == null || sysPreferences.size() == 0 || roleModelList == null || roleModelList.size() == 0){
            return roleModelList;
        }
        List<String> roleModels = new LinkedList<>();
        for (SysPreference sysPreference : sysPreferences){
            if (Util.isEmpty(sysPreference.getValue())){
                continue;
            }
            roleModels.addAll(Arrays.asList(sysPreference.getValue().split(";")));
        }
        if (roleModels.size() == 0){
            return roleModelList;
        }
        List<RoleModel> roleModelLinkList = new LinkedList<>();
        for (RoleModel roleModel : roleModelList){
            if (roleModels.contains(roleModel.getId())){
                continue;
            }
            roleModelLinkList.add(roleModel);
        }
        return roleModelLinkList;
    }

    /**
     * 操作记录
     * @param user
     * @param id
     * @param title
     * @param operate
     * @return
     */
    public Response operateRecord(HttpServletRequest request, HttpServletResponse response, User user, String id, String title, String operate){
        String agent = request.getParameter(AIConstant.PARAM_AGENT);
        OperateType operateType = OperateType.formValue(operate);
        switch (operateType){
            case CONFIRM:
                return confirmRecordData(user, id);
            case UPDATE:
                return updateRecordTitle(user, id, title);
            case DELETE:
                return deleteRecord(user, id);
            case LIST:
                return Response.ofSuccess(buildRecordList(user, id, 0, agent, null));
        }
        return Response.ofFail("操作失败");
    }


    /**
     * 构建记录列表
     * @param user
     * @param messageId
     * @param type
     * @return
     */
    private SessionRecord buildRecordList(User user, String messageId, int type, String agent, String operate){
        RoleResponse response = buildRoleResponse(user, agent, false, operate);
        List<String> agentList = new LinkedList<>();

        for (RoleModel roleModel : response.getRoleModels()){
            agentList.add(roleModel.getId());
        }

        List<SessionRecord> sessionRecords = aiMapper.getMessageRecordByAgents(user.getId(), agentList,type);
//        List<SessionRecord> sessionRecords = aiMapper.getMessageRecordByUser(user.getId(), type);

        SessionRecord sessionRecord = aiMapper.getRecordByMessageId(messageId);
        if (sessionRecord == null){
            sessionRecord = new SessionRecord();
        }

        sessionRecord.setSessionRecordList(sessionRecords);
        return sessionRecord;
    }
    /**
     * 选中数据
     * @param user
     * @param id
     * @return
     * @throws Exception
     */
    public Response confirmRecordData(User user, String id) {
        SessionRecord sessionRecord = aiMapper.getMessageRecord(id);
        if(Util.isEmpty(sessionRecord.getAgent())){
            sessionRecord.setAgent(AIConstant.PARAM_OA_CODE);
        }
        user.getPreferences().setProperty(AIConstant.PREFERENCE_UI_RECORD_ID, id);
        user.getPreferences().setProperty(AIConstant.PREFERENCE_UI_AI_ID, sessionRecord.getAgent());
        user.savePreferences();
        List<SessionRecordData> sessionRecordData = aiMapper.getShowMessageRecordData(sessionRecord.getId());

        AgentModel agentModel = AIFactory.getInstance().buildAgentModel(sessionRecord.getAgent());

        //设置附件和功能
        List<SessionRecordModel>  sessionRecordModelList = new LinkedList<>();
        //判断是否是第一个数据，第一个数据无需设置导出按钮
        boolean isFirst = true;
        for (SessionRecordData sessionRecordData1 : sessionRecordData){
            SessionRecordModel sessionRecordModel = new SessionRecordModel(sessionRecordData1);
            try {
                if (!Util.isEmpty(sessionRecordData1.getAttachment())){
                    SessionDocumentInfo multiDocumentInfo = buildSessionDocumentInfo(sessionRecordData1.getAttachment());
                    List<SessionRecordAttachment> attachments = new LinkedList<>();
                    for (DocEntry docEntry : multiDocumentInfo.getEntries()){
                        SessionRecordAttachment sessionRecordAttachment = new SessionRecordAttachment(Base64ImageUtils.getFileTypeFlag(docEntry.getFilename()), docEntry.getFilename());

                        sessionRecordAttachment.setUrl(buildAttachmentUrl(docEntry, sessionRecordData1, sessionRecordAttachment.getType()));
                        attachments.add(sessionRecordAttachment);
                    }
                    sessionRecordModel.setAttachments(attachments);
                }
            } catch (Exception e) {
                logger.error(e,e);
                e.printStackTrace();
            }
            //设置功能
            if (F.toInt(agentModel.getPdfExport()) == 1
                    && sessionRecordModel.getType() == 1
                    && !isFirst){
                sessionRecordModel.setMessage(sessionRecordModel.getMessage() + buildExportPath(sessionRecordData1.getId()));
            }
            isFirst = false;
            sessionRecordModel.setStep(sessionRecordData1.getStep());
            sessionRecordModelList.add(sessionRecordModel);
        }
        sessionRecord.setData(sessionRecordModelList);
        return Response.ofSuccess(sessionRecord);
    }
    /**
     *
     * @param attachment
     * @return
     * @throws Exception
     */
    private SessionDocumentInfo buildSessionDocumentInfo(String attachment) throws Exception {
        SessionDocumentInfo sessionDocumentInfo = JsonObjectUtil.toObject(attachment, SessionDocumentInfo.class);
        List<DocEntry> entries = new LinkedList<>();
        for (List<String> list : sessionDocumentInfo.getItems()){
            entries.add(new DocEntry(list.get(0), list.get(1)));
        }
        sessionDocumentInfo.setEntries(entries);
        return sessionDocumentInfo;
    }

    /**
     *
     * @return
     */
    private String buildAttachmentUrl(DocEntry docEntry, SessionRecordData sessionRecordData1, int type){
        String url = null;
        switch (type){
//            case AIConstant.TYPE_IMAGE:
//                url = LBUtil.getImageLink(AIConstant.PARAM_SESSION_SHOW, AIConstant.PARAM_ATTACHMENT, sessionRecordData1.getId(), Integer.parseInt(docEntry.getId()), null);
//                break;
//            case AIConstant.TYPE_VIDEO:
//                url = LBUtil.getFileViewLink(AIConstant.PARAM_SESSION_SHOW, AIConstant.PARAM_ATTACHMENT, sessionRecordData1.getId(), docEntry.getId());
            default:
                url = LBUtil.getFileViewLink(AIConstant.PARAM_SESSION_SHOW, AIConstant.PARAM_ATTACHMENT, sessionRecordData1.getId(), docEntry.getId());
                break;

        }
        return url;
    }
    /**
     * 更新标题
     * @param user
     * @param id
     * @param title
     * @return
     */
    public Response updateRecordTitle(User user, String id, String title){
        if (aiMapper.updateMessageRecordTitle(id, title)){
            return Response.ofSuccess();
        }
        return Response.ofFail("未找到记录");
    }
    /**
     * 删除记录
     * @param user
     * @param id
     * @return
     */
    public Response deleteRecord(User user, String id){
        if (aiMapper.deleteRecord(id) && aiMapper.deleteRecordData(id)){
            return Response.ofSuccess();
        }
        return Response.ofFail("未找到记录");
    }

    /**
     *
     * @param id
     * @param roleModels
     * @return
     */
    private RoleModel buildRole(User user, String id, List<RoleModel> roleModels){

        for (RoleModel roleModel : roleModels){
            if (Objects.equals(roleModel.getId(), id)){
                return roleModel;
            }
        }
        for (RoleModel roleModel : roleModels){
            return roleModel;
        }
        return null;
    }
    /**
     * 构建标题
     * @param user
     * @param messageId
     * @return
     */
    public TitleModel buildTitle(User user, String messageId){
        SessionRecord sessionRecord = aiMapper.getMessageRecord(user.getId(), messageId);
        if (sessionRecord == null){
            return new TitleModel("新对话");
        }
        return new TitleModel(sessionRecord.getTitle());
    }

    /**
     * 构建封装数据
     * @param user
     * @param message
     * @param messageId
     * @param agentCode
     * @return
     * @throws JsonProcessingException
     */
    private RequestBodyModel buildSessionRecordData(User user, String message, String messageId, String agentCode) throws Exception {
        List<String> rag = new LinkedList<>();
        List<SessionRecordData> sessionRecordData = buildModelRecordData(user, messageId);
        RoleModel roleModel = null;
        //如果智能体为空或者为综合，就默认使用使用本地构建
        if (Util.isEmpty(agentCode) || Objects.equals(agentCode, "0")){
            roleModel = buildRoleModel();
        }
        if (roleModel == null){
            AgentModel agentModel = AIFactory.getInstance().buildAgentModel(agentCode);
            if (agentModel != null){
                roleModel = new RoleModel(agentModel);
                rag.addAll(AIFactory.getInstance().buildRagInfo(user, agentCode));
            }
        }
        if (roleModel == null){
            roleModel = buildRoleModel();
        }
        com.apexinfo.livecloud.server.common.UserInfo userInfo1 = LBUtil.getUserInfo(user);
        UserInfo userInfo = new UserInfo(userInfo1);
        String appId = null;
        try {
            appId = ClientService.getInstance().getAppId();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }

        RequestBodyModel requestBodyModel = new RequestBodyModel(sessionRecordData, message, messageId, null, roleModel, userInfo);
        requestBodyModel.setKnowledge(rag);
        requestBodyModel.setAppid(appId);
        return requestBodyModel;
    }

    /**
     * 获取模型配置
     * @param agentCode
     * @return
     */
    public RoleModel buildAgentModel(User user, String agentCode){
//       return AIFactory.getInstance().buildAgentModels(user, agentCode);
        return buildAgentModel(agentCode);
    }

    /**
     * 获取模型配置
     * @param agentCode
     * @return
     */
    public RoleModel buildAgentModel(String agentCode){
        RoleModel roleModel = new RoleModel();
        String url = buildAgent();
        try {
            AgentControlModel agentControlModel = new AgentControlModel(agentCode,  ClientService.getInstance().getAppId());
            // 发送 POST 请求
            String response = HttpUtils.post(url, JsonObjectUtil.toJson(agentControlModel), 10000);
            if (response == null){
                return null;
            }
            Response<RoleModel> resp = JsonObjectUtil.toObject(response, Response.class);
            roleModel = JsonObjectUtil.toObject(JsonObjectUtil.mapper.writeValueAsString(resp.getData()), RoleModel.class);
        } catch (Exception e) {
            logger.error(e,e);
        }
        return roleModel;
    }
    /**
     * 聊天方法
     * @param user
     * @param message
     * @param messageId
     * @return
     * @throws Exception
     */
    public Flux<ServerSentEvent<EventModel>> process(User user, String message, String messageId, String agentCode) throws Exception {
        return chat(user, message, messageId, agentCode, null, true);
    }
    /**
     * 聊天方法
     * @param messageModel
     * @return
     * @throws Exception
     */
    public Flux<ServerSentEvent<EventModel>> process(MessageModel messageModel, User user) throws Exception {

        List<ContentItem> contentItems = processFile(messageModel);
        AIProcessService aiProcessService = AIFactory.getInstance().buildProcessService(messageModel.buildEvent());
        boolean chat = true;
        if (aiProcessService != null){
            return aiProcessService.process(messageModel, user);
        }
        if (Utils.isEmpty(messageModel.getRoleId())) {
            return Flux.just(createErrorEvent(messageModel.getMessageId(), AIConstant.I18N_AGENT_EMPTY));
        }
        if (Utils.isEmpty(messageModel.getMessageId())) {
            return Flux.just(createErrorEvent(messageModel.getMessageId(), AIConstant.I18N_SESSION_EMPTY));
        }
        chat = AIFactory.getInstance().buildAgentChat(messageModel.getRoleId());
        return chat(user, messageModel.getMessage(), messageModel.getMessageId()
                , messageModel.getRoleId(), messageModel.getBonusData(), contentItems, messageModel.getFileList(), chat);
    }
    /**
     * 构建响应
     * @param token
     * @param agent
     * @return
     */
    public Response buildResponse(String token, String agent){
        try {
            User user = ContextUtil.getUser();
            String service = AIFactory.getInstance().buildInitAgentService(user, agent);
            AgentService agentService = ObjectUtil.loadObject(service, AgentService.class);
            agentService.parseAIMessage(user, JsonObjectUtil.toJson(getCacheStorage(token)));
            return Response.ofSuccess();
        } catch (Exception e) {
            return Response.ofFail(e.getMessage());
        }
    }

    /**
     * 放入缓存
     * @param token
     * @param value
     */
    public void putCacheStorage(String token, Object value){
        cacheStorage.put(token, value, AIConstant.CACHE_TIME_UNITS);
    }

    /**
     * 获取缓存
     * @param token
     * @return
     */
    public Object getCacheStorage(String token){
        return cacheStorage.get(token);
    }

    /**
     * 处理文件流
     * @param aiAgent
     * @throws SQLException
     */
    public void processDocumentEntry(AIAgent aiAgent) throws SQLException {
        if (aiAgent == null || aiAgent.getObjectTableList() == null || aiAgent.getObjectTableList().size() == 0) {
            return;
        }
        for (AIObjectTable aiObjectTable : aiAgent.getObjectTableList()) {
            if (aiObjectTable.getParams() == null || aiObjectTable.getParams().size() == 0){
                continue;
            }
            FormBuilder formBuilder = FormBuilder.create(aiObjectTable.getTable());
            FormObject formObject = formBuilder.getFormObject(aiObjectTable.getId().toString());
            for (AIAgentParam aiAgentParam : aiObjectTable.getParams()) {
                Column fileCol = formObject.getColumn(aiAgentParam.getName());
                //子表方法
                if (fileCol.getDataType() == Column.TYPE_HYPOOBJ && aiAgentParam.getSubTable() != null && aiAgentParam.getSubTable().getParams().size() > 0){
                    FormObject formObject1 = fileCol.getRefObj();

                    long id = aiMapper.getTableNextId(formObject1.getTableName());
                    Column idCol = formObject1.getColumn(aiAgentParam.getSubTable().getIdField());
                    idCol.setValue(String.valueOf(id));

                    Column refIdCol = formObject1.getColumn(formObject.getTableName() + "_" + aiObjectTable.getIdField());
                    refIdCol.setValue(aiObjectTable.getId().toString());

                    for (AIAgentParam aiAgentParam1 : aiAgentParam.getSubTable().getParams()){
                        Column column = formObject1.getColumn(aiAgentParam1.getName());
                        column.setValue(aiAgentParam1.getValue());
                    }
                    formObject1.setOperate(FormConstant.OP_ADD);
                    formBuilder.doOperate(formObject1);
                }
                fileCol.setValue(aiAgentParam.getValue());
            }
            formObject.setOperate(FormConstant.OP_UPDATE);
            formBuilder.doOperate(formObject);
        }
    }


    /**
     * 处理文件流
     * @param messageModel
     */
    private List<ContentItem> processFile(MessageModel messageModel) {
        List<ContentItem> contentItems = new LinkedList<>();
        List<String> fileList = messageModel.getFileList();
        if (fileList == null || fileList.size() == 0) {
            return contentItems;
        }

        FormBuilder fb = FormBuilder.create(AIConstant.PARAM_AGENT_ATTACHMENT);
        for (String fileId : fileList){
            try {
                FormObject object = fb.getFormObject(fileId);
                Column column = object.getColumn(AIConstant.PARAM_ATTACHMENT);
                DocumentInfo documentInfo = column.loadDocument(true);
                MultiDocumentInfo mulInfo = (MultiDocumentInfo) documentInfo;
                List<DocEntry> entries = mulInfo.getEntries();
                for (DocEntry entry : entries) {
                    String data = processDocumentEntry(entry);
                    if (Util.isEmpty(data)) {
                        continue;
                    }
                    contentItems.add(buildContentItem(entry.getFilename(), data));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return contentItems;
    }

    /**
     * 构建内容项
     * @param fileName
     * @param data
     * @return
     */
    public ContentItem buildContentItem(String fileName, String data){
        ContentItem contentItem = new ContentItem();
        contentItem.setContent(data);
        contentItem.setType(Base64ImageUtils.getMediaTypeByExt(Base64ImageUtils.getFileExtension(fileName)));
        contentItem.setFileName(fileName);
        return contentItem;
    }
    /**
     *
     * @param entry
     */
    public String processDocumentEntry(DocEntry entry) {
        try (InputStream inputStream = entry.getDocument().getInputStream()) {
            if (inputStream != null) {
                return Base64ImageUtils.inputStreamToBase64(inputStream, entry.getFilename());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    /**
     * 聊天方法
     * @param user
     * @param message
     * @param messageId
     * @param agentCode
     * @param bonusData
     * @param chat
     * @return
     * @throws Exception
     */
    public Flux<ServerSentEvent<EventModel>> chat(User user, String message, String messageId, String agentCode, String bonusData, boolean chat) throws Exception {
        return chat(user, message, messageId, agentCode, bonusData, null ,chat);
    }

    /**
     * 聊天方法
     * @param user
     * @param message
     * @param messageId
     * @param agentCode
     * @param bonusData
     * @param attachContent
     * @param chat
     * @return
     * @throws Exception
     */
    public Flux<ServerSentEvent<EventModel>> chat(User user, String message, String messageId, String agentCode, String bonusData, List<ContentItem> attachContent, boolean chat) throws Exception {
        return chat(user, message, messageId, agentCode, bonusData, attachContent, null, chat);
    }
    /**
     * 聊天方法
     * @param user
     * @param message
     * @param messageId
     * @return
     * @throws Exception
     */
    public Flux<ServerSentEvent<EventModel>> chat(User user, String message, String messageId, String agentCode, String bonusData
            , List<ContentItem> attachContent, List<String> fileList, boolean chat) throws Exception {
        //检测中台是否能够使用
        String url = buildServiceUrl();
        if (Util.isEmpty(url)){
            return Flux.error(new Exception(Core.i18n().getValue(AIConstant.I18N_AI_SERVICE_NO_CONFIGURATION)));
        }
        if (Util.isEmpty(messageId)){
            messageId = ContextUtil.getRequest().getSession().getId();
        }
        int type = 1;
        if (chat){
            type = 0;
        }
        RequestBodyModel requestBody = buildSessionRecordData(user, message, messageId, agentCode);
        requestBody.setAttachContent(attachContent);

        // 构建提示词
        requestBody.getRoleModel().setDescription(AIFactory.getInstance().buildPromptWord(user, message, requestBody.getRoleModel().getDescription()));
        // 用 AtomicReference 包装 service，使其在 lambda 中可被重新赋值
        final AtomicReference<String> serviceRef = new AtomicReference<>(AIFactory.getInstance().buildAgentService(user, agentCode));
        ParseContext context = null;
        //执行前置服务
        if (!Util.isEmpty(serviceRef.get())){
            AgentService agentService = ObjectUtil.loadObject(serviceRef.get(), AgentService.class);
            agentService.preprocessing(requestBody, user);
            //设置提示词关键词
            requestBody.setPromptWordKey(agentService.initPromptMap(user, bonusData));
            //初始化用户消息
            String buildMessage = agentService.initMessage(message);
            if (Util.isEmpty(message)){
                message = buildMessage;
                requestBody.setMessage(message);
            }
            //附件提取
            List<ContentItem> attach = agentService.buildAttachContent(user, message);
            if (attach != null){
                requestBody.setAttachContent(attach);
            }
        }
        //用户配置后置服务
        String parseContextService = AIFactory.getInstance().buildParse(user, agentCode);
        if (!Util.isEmpty(parseContextService)){
            context = ObjectUtil.loadObject(parseContextService, ParseContext.class);
        }
        if (context == null){
            context = new CommonParseContext();
        }
        //获取智能体配置
        AgentModel agentModel = AIFactory.getInstance().buildAgentModel(agentCode);

        // 判断标题是否存在, 不存在就生成新标题
        SessionRecord sessionRecord = buildTitleRecord(user, requestBody, attachContent, type,  agentModel);
        AtomicReference<StringBuilder> dataAccumulator = new AtomicReference<>(new StringBuilder());
        AtomicReference<StringBuilder> accumulator = new AtomicReference<>(new StringBuilder());
        HttpServletRequest request = ContextUtil.getRequest();
        Mono<ClientResponse> responseMono = buildRequestMono(requestBody, url);
        ParseContext finalContext = context;
        String finalMessageId = messageId;

        List<EventStepShowModel> eventStepShowModels = new LinkedList<>();
        return responseMono.flatMapMany(responseObj ->
                responseObj.body(BodyExtractors.toFlux(String.class))
                        .transform(flux -> flux.concatMap((String chunk) -> {
                             // 处理 chunk 并生成事件
                            if (chunk.startsWith(AIConstant.PARAM_FLUX_DATA)) {
                                chunk = chunk.substring(AIConstant.PARAM_FLUX_DATA.length());
                            }
                            EventModel eventModel = null;
                            if (!Util.isEmpty(chunk)){
                                try {
                                    eventModel = JsonObjectUtil.toObject(chunk, EventModel.class);
                                    chunk = eventModel.getText();
                                } catch (Exception e) {
                                    logger.error(e,e);
                                    e.printStackTrace();
                                }
                            }
                            // chunk 为空时跳过，返回空 Flux，不影响后续输出
                            if (Util.isEmpty(chunk)) {
                                return Flux.empty();
                            }
                            if (eventModel != null && eventModel.getType() == -1){
                                // 通过 AtomicReference 切换 service，后续 chunk 会使用新的 service
                                serviceRef.set(AIFactory.getInstance().buildAgentService(user, chunk));
                                return Flux.empty();
                            }
                            try {
                                if (UserContext.getContext().getRequest() == null || UserContext.getContext().getRequest().getSession() == null){
                                    UserContext.getContext().setRequest(request);
                                }
                            } catch (Exception e) {
                                UserContext.getContext().setRequest(request);
                            }
                            // 使用 concatMap 保证 SSE 事件顺序
                            return finalContext.processChunk(serviceRef.get(), finalMessageId, chunk, user, accumulator, eventModel, fileList);
                        }))
                        .doOnNext(data -> {
                            try {
                                if (data != null &&  data.data() != null && data.data().getType() != 2 && data.data().getType() !=3) {
                                    dataAccumulator.get().append(data.data().getText());
                                }else if (data != null &&  data.data() != null && data.data().getType() == 3){
                                    EventStepShowModel eventStepShowModel = new EventStepShowModel(data.data().getText(), data.data().getStep());
                                    int status = eventStepShowModel.getStatus();
                                    String stepId = eventStepShowModel.getId();
                                    //确保同一条步骤数据在状态从1变为2或3时
                                    if ((status == 2 || status == 3) && !Util.isEmpty(stepId)) {
                                        eventStepShowModels.removeIf(m -> stepId.equals(m.getId()) && m.getStatus() == 1);
                                    }
                                    eventStepShowModels.add(eventStepShowModel);
                                }
                            } catch (Exception e) {
                                logger.error(e,e);
                                e.printStackTrace();
                            }
                        })
                        // 根据type判断是否需要添加额外输出
                        .concatWith(Flux.defer(() -> {
                            if (F.toInt(agentModel.getPdfExport()) == 1){
                                // 创建额外的输出事件
                                EventModel additionalEvent = new EventModel(finalMessageId, buildExportPath(null), 0);
                                return Flux.just(ServerSentEvent.<EventModel>builder()
                                        .data(additionalEvent)
                                        .build());
                            }
                            return Flux.empty();
                        }))
                        .onErrorResume(e -> Flux.just(ServerSentEvent.<EventModel>builder()
                                .data(new EventModel(finalMessageId, "错误: " + e.getMessage(), 0))
                                .build()))
                        .doOnCancel(() -> {
                            // SSE 流被前端关闭：主动释放 ClientResponse，关闭 WebClient 底层连接
                            try {
                                if (responseObj != null) {
                                    responseObj.releaseBody().subscribe(
                                            null,
                                            ex -> logger.error("releaseBody on cancel error", ex)
                                    );
                                }
                            } catch (Exception ex) {
                                logger.error(ex, ex);
                            }
                        })
                        .doFinally(signalType -> {
                            // 兜底：doFinally 收到 CANCEL 信号时也释放一次（避免 doOnCancel 失效的情况）
                            if (signalType == SignalType.CANCEL) {
                                try {
                                    if (responseObj != null) {
                                        responseObj.releaseBody().subscribe(
                                                null,
                                                ex -> logger.error("releaseBody on cancel(error) error", ex)
                                        );
                                    }
                                } catch (Exception ex) {
                                    logger.error(ex, ex);
                                }
                            }
                            // 主动中断（前端 abort）时不保存半截的 AI 输出，避免污染历史会话；
                            // 但仍调用 addMessageRecordData 记录一次"中断"事件，方便回溯
                            if (signalType != SignalType.CANCEL) {
                                try {
                                    aiMapper.addShowMessageRecordData(F.toInt(sessionRecord.getId()), 1, dataAccumulator.get().toString(), JsonObjectUtil.toJson(eventStepShowModels));
                                } catch (Exception e) {
                                    logger.error(e, e);
                                    e.printStackTrace();
                                }
                            } else {
                                logger.info("========== AI 生成被前端中断，丢弃半截输出(messageId=" + finalMessageId + ") ==========");
                            }
                            aiMapper.addMessageRecordData(F.toInt(sessionRecord.getId()), 1, accumulator.get().toString());
                        })
        );
    }

    /**
     * 更新方法
     * @param formBuilder
     * @param formObject
     * @param colName
     * @return
     * @throws SQLException
     */
    private static int updateFile(MultiDocumentInfo multiDocumentInfo, FormBuilder formBuilder, FormObject formObject, String colName) throws SQLException {
        Column fileCol = formObject.getColumn(colName);
        fileCol.setValue(multiDocumentInfo.toDocumentString());
        fileCol.setDocument(multiDocumentInfo);
        fileCol.setTransientDirty(true);
        formObject.setOperate(FormConstant.OP_UPDATE);
        return formBuilder.doOperate(formObject);
    }

    /**
     * 构建GeneralDocument
     * @param imageStreamInfo
     * @return
     */
    private static DocEntry getDocEntry(ImageStreamInfo imageStreamInfo, String sequence) {
        DocEntry docEntry = new DocEntry(sequence, imageStreamInfo.getFileName());
        GeneralDocument generalDocument = new GeneralDocument();
        generalDocument.setFilename(imageStreamInfo.getFileName());
        generalDocument.setInputStream(imageStreamInfo.getInputStream());
        generalDocument.setLength(imageStreamInfo.getFileSize());
        docEntry.setDocument(generalDocument);

        return docEntry;
    }


    /**
     * 构建pdf数据
     * @param recordId
     * @return
     */
    public FileDownModel buildContent(String recordId)  {
        FileDownModel fileModel = new FileDownModel();
        String content = aiMapper.getShowMessage(recordId);
        MarkdownToPdfConverter markdownToPdfConverter = new MarkdownToPdfConverter();
        try {
            fileModel.setContent(markdownToPdfConverter.convertMarkdownToPdfBytes(removeOutputMarkers(content)));
            String title = extractFirstLevelTitle(content);
            if (Util.isEmpty(title)){
                title = "AI会话.pdf";
            }else{
                title = extractFirstLevelTitle(content) + ".pdf";
            }
            fileModel.setFileName(title);
            return fileModel;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String extractFirstLevelTitle(String content) {
        if (Util.isEmpty(content)) {
            return "";
        }

        // 正则表达式：匹配以 # 开头，后面跟一个空格，然后捕获标题内容
        String regex = "^#\\s(.+?)(\\n|$)";
        Pattern pattern = Pattern.compile(regex, Pattern.MULTILINE);
        Matcher matcher = pattern.matcher(content);

        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        return "";
    }
    /**
     * 聊天方法
     * @param user
     * @param message
     * @return
     * @throws Exception
     */
    public Flux<ServerSentEvent<EventModel>> message(User user, String message) throws Exception {
        return chat(user, message, null, null, null, false);
    }

    /**
     * 聊天方法
     * @param user
     * @param message
     * @param messageId
     * @param agentCode
     * @return
     * @throws Exception
     */
    public Flux<ServerSentEvent<EventModel>> message(User user, String message, String messageId, String agentCode) throws Exception {
        return chat(user, message, messageId, agentCode, null, false);
    }
    /**
     * 聊天方法
     * @param user
     * @param message
     * @param messageId
     * @param agentCode
     * @return
     * @throws Exception
     */
    public Flux<ServerSentEvent<EventModel>> message(User user, String message, String messageId, String agentCode, String bonusData) throws Exception {
        return chat(user, message, messageId, agentCode, bonusData, false);
    }

    /**
     * 构建会话记录
     * @param user
     * @param requestBody
     * @return
     * @throws Exception
     */
    protected SessionRecord buildTitleRecord(User user, RequestBodyModel requestBody, List<ContentItem> attachContent, int type, AgentModel agentModel) throws Exception {

        RoleModel roleModel = new RoleModel(agentModel);
        SessionRecord sessionRecord = aiMapper.getMessageRecord(user.getId(), requestBody.getMessageId());
        if (sessionRecord == null){
            int recordId = 0;
            String title = requestBody.getMessage();

            if (title.length() > 20){
                title = title.substring(0, 20) + "...";
            }

            if (attachContent != null && attachContent.size() > 0){
                recordId = aiMapper.addMessageRecord(user.getId(), requestBody.getMessageId(), title + "(" + attachContent.size() + "个附件)", type, agentModel.getCode());
            }else{
                recordId = aiMapper.addMessageRecord(user.getId(), requestBody.getMessageId(), title, type, agentModel.getCode());
            }

            buildSessionTitleAsync(agentModel, recordId, requestBody.getMessage());

            aiMapper.addMessageRecordData(recordId, 1, roleModel.getOpeningRemarks());
            aiMapper.addMessageRecordData(recordId, 0, requestBody.getMessage());
            aiMapper.addShowMessageRecordData(recordId, 1, roleModel.getOpeningRemarks(), null);
            int showId =  aiMapper.addShowMessageRecordData(recordId, 0, requestBody.getMessage(), null);
            //附件记录保存
            if (attachContent != null && attachContent.size() > 0){
                try {
                    MultiDocumentInfo multiDocumentInfo = new MultiDocumentInfo();
                    List<DocEntry> entries = new LinkedList<>();
                    int sequence = -1;
                    for (ContentItem contentItem : attachContent){
                        sequence++;
                        ImageStreamInfo imageStreamInfo =  Base64ImageUtils.getImageStreamInfo(contentItem.getContent(), contentItem.getFileName());
                        DocEntry docEntry =  getDocEntry(imageStreamInfo, String.valueOf(sequence));
                        entries.add(docEntry);
                    }
                    multiDocumentInfo.setNextId(sequence);
                    multiDocumentInfo.setEntries(entries);
                    FormBuilder formBuilder = FormBuilder.create(AIConstant.PARAM_SESSION_SHOW);
                    FormObject formObject = formBuilder.getFormObject(String.valueOf(showId));
                    updateFile(multiDocumentInfo, formBuilder, formObject, AIConstant.PARAM_ATTACHMENT);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return aiMapper.getMessageRecord(user.getId(), requestBody.getMessageId());
        }else {
            aiMapper.addMessageRecordData(F.toInt(sessionRecord.getId()), 0, requestBody.getMessage());
            int showId =  aiMapper.addShowMessageRecordData(F.toInt(sessionRecord.getId()), 0, requestBody.getMessage(), null);
            if (attachContent != null && attachContent.size() > 0){
                try {
                    MultiDocumentInfo multiDocumentInfo = new MultiDocumentInfo();
                    List<DocEntry> entries = new LinkedList<>();
                    int sequence = -1;
                    for (ContentItem contentItem : attachContent){
                        sequence++;
                        ImageStreamInfo imageStreamInfo =  Base64ImageUtils.getImageStreamInfo(contentItem.getContent(), contentItem.getFileName());
                        DocEntry docEntry =  getDocEntry(imageStreamInfo, String.valueOf(sequence));
                        entries.add(docEntry);
                    }
                    multiDocumentInfo.setNextId(sequence);
                    multiDocumentInfo.setEntries(entries);
                    FormBuilder formBuilder = FormBuilder.create(AIConstant.PARAM_SESSION_SHOW);
                    FormObject formObject = formBuilder.getFormObject(String.valueOf(showId));
                    updateFile(multiDocumentInfo, formBuilder, formObject, AIConstant.PARAM_ATTACHMENT);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return sessionRecord;
    }

    public void buildSessionTitle(AgentModel agentModel, int recordId, String message) throws Exception {
        RequestBodyChatModel requestBody = new RequestBodyChatModel();
//        User user = ContextUtil.getUser();
//        requestBody.setUserId(user.getUserID());
//        requestBody.setUserName(user.getUserName());
        requestBody.setAppId(ClientService.getInstance().getAppId());
        requestBody.setMessage(message);
        requestBody.setAgentCode(agentModel.getCode());
        String url = buildTitleUrl();

        // 发送 POST 请求
        String response = HttpUtils.post(url, JsonObjectUtil.toJson(requestBody), 10000);
        if (response == null){
            return;
        }

        aiMapper.updateMessageRecordTitle(String.valueOf(recordId), response);
    }

    /**
     * 异步构建会话标题，避免 HTTP 请求阻塞主调用线程
     * @param agentModel
     * @param recordId
     * @param message
     */
    public void buildSessionTitleAsync(AgentModel agentModel, int recordId, String message) {
        executorService.submit(() -> {
            try {
                buildSessionTitle(agentModel, recordId, message);
            } catch (Exception e) {
                logger.error(e, e);
            }
        });
    }


    /**
     * 构建服务地址
     * @return
     */
    private String buildTitleUrl(){
        String url = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_CONNECT_URL, "", String.class);
        if (Util.isEmpty(url)){
            return url;
        }
        url = url + AIConstant.PARAM_AI_BUILD_TITLE;
        return url.replaceAll("(?<!:)/+", "/");
    }
    /**
     * 构建服务地址
     * @return
     */
    private String buildAgent(){
        String url = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_CONNECT_URL, "", String.class);
        if (Util.isEmpty(url)){
            return url;
        }
        url = url + AIConstant.PARAM_AI_AGENT_BUILD_MODEL;
        return url.replaceAll("(?<!:)/+", "/");
    }

    /**
     * 构建记录数据
     * @param user
     * @param code
     * @return
     */
    private List<SessionRecordData> buildRecordData(User user, String code){
        try {
            SessionRecord sessionRecord = aiMapper.getMessageRecord(user.getId(), code);
            return aiMapper.getShowMessageRecordData(sessionRecord.getId());
        } catch (Exception e) {
            return new LinkedList<>();
        }
    }
    /**
     * 构建记录数据
     * @param user
     * @param code
     * @return
     */
    protected List<SessionRecordData> buildModelRecordData(User user, String code){
        try {
            SessionRecord sessionRecord = aiMapper.getMessageRecord(user.getId(), code);
            if (sessionRecord == null){
                return new LinkedList<>();
            }
            return aiMapper.getMessageRecordData(sessionRecord.getId());
        } catch (Exception e) {
            return new LinkedList<>();
        }
    }

    /**
     * 返回错误的数据
     * @param messageId
     * @param errorCode
     * @return
     */
    protected ServerSentEvent<EventModel> createErrorEvent(String messageId, String errorCode) {
        return ServerSentEvent.<EventModel>builder()
                .data(new EventModel(messageId, Core.i18n().getValue(errorCode), 0))
                .build();
    }


}