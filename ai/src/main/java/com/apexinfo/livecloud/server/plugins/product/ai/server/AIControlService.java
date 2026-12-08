package com.apexinfo.livecloud.server.plugins.product.ai.server;

import com.apex.form.*;
import com.apexinfo.livecloud.common.util.JsonObjectUtil;
import com.apexinfo.livecloud.common.util.ObjectUtil;
import com.apexinfo.livecloud.common.util.Util;
import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.common.LBUtil;
import com.apexinfo.livecloud.server.core.Core;
import com.apexinfo.livecloud.server.core.cache.CacheStorage;
import com.apexinfo.livecloud.server.core.cache.CacheStorageManager;
import com.apexinfo.livecloud.server.core.livebos.data.model.ObjectInfo;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.AgentService;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.RoleModel;
import com.apexinfo.livecloud.server.plugins.product.ai.knowledge.model.Knowledge;
import com.apexinfo.livecloud.server.plugins.product.ai.knowledge.model.KnowledgeConfig;
import com.apexinfo.livecloud.server.plugins.product.ai.mapper.AIMapper;
import com.apexinfo.livecloud.server.plugins.product.ai.model.*;
import com.apexinfo.livecloud.server.plugins.product.ai.parse.ParseContext;
import com.apexinfo.livecloud.server.plugins.product.ai.parse.service.CommonParseContext;
import com.apexinfo.livecloud.server.plugins.product.search.util.Utils;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.log4j.Logger;
import org.springframework.http.HttpHeaders;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.reactive.function.BodyExtractors;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.SignalType;
import reactor.netty.http.client.HttpClient;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIService
 * @date 2025/2/17 12:01
 * @Description: AI控制台服务
 */
public class AIControlService extends AIService{
    private static AIControlService instance = null;
    //    private IForgetPasswordMapper dao;
    protected AIMapper aiMapper;
    private static final Logger logger = Logger.getLogger(AIControlService.class);
    public static final Long CACHE_TIME = 3600000L;
    private WebClient webClient = null;
    private HttpClient httpClient = null;
    private HttpHeaders headers = null;
    private static final String FILE_TABLE_AI_ROLE = "T_Sys_AIRole";
    private static final String FILE_FIELD_AI_ROLE = "FPicture";
    private CacheStorage cacheStorage = CacheStorageManager.INSTANCE.getCacheStorage();


    public static AIControlService getInstance() {
        if (instance == null) {
            instance = new AIControlService();
        }
        return instance;
    }

    protected AIControlService() {
        super();
    }
    /**
     * 聊天方法
     * @param user
     * @param message
     * @param messageId
     * @return
     * @throws Exception
     */
    public Flux<ServerSentEvent<EventModel>> chatAIControl(User user, String message, String messageId, String agentCode, String model, RequestBodyModel requestBodyModel) throws Exception {
        return chatAIControl(user, message, messageId, agentCode, model, requestBodyModel, false);
    }
    /**
     * 聊天方法
     * @param user
     * @param message
     * @param messageId
     * @return
     * @throws Exception
     */
    public Flux<ServerSentEvent<EventModel>> chatAIControl(User user, String message, String messageId, String agentCode, String model, RequestBodyModel requestBodyModel, boolean enabledOnlineSearch) throws Exception {
        //检测中台是否能够使用
        String url = buildServiceUrl();
        if (Util.isEmpty(url)){
            return Flux.error(new Exception(Core.i18n().getValue(AIConstant.I18N_AI_SERVICE_NO_CONFIGURATION)));
        }
        if (Util.isEmpty(messageId)){
            messageId = ContextUtil.getRequest().getSession().getId();
        }
        RequestBodyModel requestBody = buildSessionRecordData(user, message, messageId, agentCode, model, requestBodyModel);
        requestBody.setManageParameters(requestBodyModel.getManageParameters());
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
            requestBody.setPromptWordKey(agentService.initPromptMap(user, null));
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
//        String service = AIFactory.getInstance().buildInitAgentService(user, agentCode);
//        ParseContext context = null;
//        //执行前置服务
//        if (!Util.isEmpty(service)){
//            AgentService agentService = ObjectUtil.loadObject(service, AgentService.class);
//            agentService.preprocessing(requestBody, user);
//            //执行构建提示词构建
//            requestBody.setPromptWordKey(agentService.initPromptMap(user, null));
//            //初始化用户消息
//            agentService.initMessage(message);
//        }
        //用户配置后置服务
        String parseContextService = AIFactory.getInstance().buildInitParse(user, agentCode);
        if (!Util.isEmpty(parseContextService)){
            context = ObjectUtil.loadObject(parseContextService, ParseContext.class);
        }
        if (context == null){
            context = new CommonParseContext();
        }

        AtomicReference<StringBuilder> accumulator = new AtomicReference<>(new StringBuilder());
        HttpServletRequest request = ContextUtil.getRequest();
        requestBody.setEnableOnlineSearch(enabledOnlineSearch);
        Mono<ClientResponse> responseMono = buildRequestMono(requestBody, url);
        ParseContext finalContext = context;
        String finalMessageId = messageId;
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
                            return finalContext.processChunk(serviceRef.get(), finalMessageId, chunk, user, accumulator, eventModel, new LinkedList<>());
                        }))
                        .onErrorResume(e -> Flux.just(ServerSentEvent.<EventModel>builder()
                                .data(new EventModel(finalMessageId,  e.getMessage(), 0))
                                .build()))
                        // SSE 流被前端关闭：主动释放 ClientResponse，关闭 WebClient 底层连接
                        .doOnCancel(() -> {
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
                            // 兜底：CANCEL 信号时也释放一次（避免 doOnCancel 失效的情况）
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
                        })
        );
    }

    /**
     * 构建封装数据
     * @param user
     * @param message
     * @param messageId
     * @param agentCode
     * @param model
     * @return
     * @throws JsonProcessingException
     */
    private RequestBodyModel buildSessionRecordData(User user, String message, String messageId, String agentCode, String model, RequestBodyModel requestBodyModel) throws Exception {
        List<String> rag = new LinkedList<>();
        List<SessionRecordData> sessionRecordData = requestBodyModel.getData();
//        List<SessionRecordData> sessionRecordData = buildModelRecordData(user, messageId);
        RoleModel roleModel = requestBodyModel.getRoleModel();
        com.apexinfo.livecloud.server.common.UserInfo userInfo1 = LBUtil.getUserInfo(user);
        UserInfo userInfo = new UserInfo(userInfo1);
        requestBodyModel = new RequestBodyModel(sessionRecordData, message, messageId, model, roleModel, userInfo);
        requestBodyModel.setKnowledge(rag);
        return requestBodyModel;
    }

    /**
     * 构建知识库
     * @param knowledgeConfig
     * @return
     * @throws Exception
     */
    public List<Knowledge> buildKnowledge(KnowledgeConfig knowledgeConfig) throws Exception {
        List<Knowledge> knowledgeList = new LinkedList<>();
        FormBuilder fb = FormBuilder.create(knowledgeConfig.getObject());
        ObjectInfo objectInfo = Utils.buildObjectInfo(knowledgeConfig.getObject(), true, true);
        objectInfo.setRef(true);
        List<HashMap> mapList = LBUtil.getBridger().getObjectDataService().getObjects(objectInfo, HashMap.class, 1, Integer.MAX_VALUE);
        for (HashMap hashMap : mapList) {
            String id = (String) hashMap.get("ID");
            FormObject object = fb.getFormObject(id);
            StringBuilder content = new StringBuilder();
            for (Column column1 : object.getAllColumns()) {
                content.append(column1.getLabel()).append("：").append(column1.getDisplay()).append("\n");
            }
            Knowledge knowledge = new Knowledge();
            knowledge.setName(object.getDisplayColumn().getDisplay());
            knowledge.setContent(content.toString());
            knowledgeList.add(knowledge);
        }
        return knowledgeList;
    }
}
