package com.apexinfo.livecloud.server.plugins.product.ai.agent;

import com.apex.form.User;
import com.apex.form.UserContext;
import com.apex.util.F;
import com.apexinfo.livecloud.common.util.JsonObjectUtil;
import com.apexinfo.livecloud.common.util.Util;
import com.apexinfo.livecloud.server.core.param.ParamConfig;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.Util.FunctionUtil;
import com.apexinfo.livecloud.server.plugins.product.ai.Util.HttpUtils;
import com.apexinfo.livecloud.server.plugins.product.ai.model.*;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIFactory;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIService;
import com.apexinfo.livecloud.server.plugins.product.unify.config.exception.UnifyConfigException;
import com.apexinfo.livecloud.server.plugins.product.unify.config.service.ClientService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import reactor.core.publisher.SynchronousSink;

import javax.servlet.http.HttpServletRequest;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AbstractPromptService
 * @date 2025/3/19 9:34
 * @Description: todo
 */
public abstract class AbstractAgentService implements AgentService {
    protected SynchronousSink<ServerSentEvent<EventModel>> sink;
    protected Sinks.Many<ServerSentEvent<EventModel>> manySink;
    protected String messageId;
    protected List<String> fileList;

    /**
     * 前置处理服务
     * @param requestBody
     * @param user
     */
    @Override
    public void preprocessing(RequestBodyModel requestBody, User user){
//        com.apexinfo.livecloud.server.plugins.product.password.SM3PasswordDecrypt
    }
    /**
     * 注册方法
     * @return
     */
    @Override
    public List<VectorQuantity> register() {
        return null;
    }
//    @Override
//    public String initPrompt(User user, String prompt) {
//        Map<String, String> promptMap = initPromptMap(user);
//        if (promptMap != null && !promptMap.isEmpty()){
//           for (String key : promptMap.keySet()){
//               prompt = prompt.replace("${"+key+"}", promptMap.get(key));
//           }
//        }
//        return prompt;
//    }

    @Override
    public String initMessage(String message) {
        return message;
    }

    /**
     * 可以根据用户信息，初始化提示词
     * @param user
     * @return
     */
    @Override
    public Map<String, String> initPromptMap(User user, String bonusData) {
        return null;
    }
    /**
     * 构建服务地址
     * @return
     */
    protected String buildServiceUrl(){
        String url = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_CONNECT_URL, "", String.class);
        if (Util.isEmpty(url)){
            return url;
        }
        url = url + AIConstant.PARAM_AI_MESSAGE;
        return url.replaceAll("(?<!:)/+", "/");
    }
    /**
     * 构建服务地址
     * @return
     */
    protected String buildSseServiceUrl(){
        String url = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_CONNECT_URL, "", String.class);
        if (Util.isEmpty(url)){
            return url;
        }
        url = url + AIConstant.PARAM_AI_SSE_MESSAGE;
        return url.replaceAll("(?<!:)/+", "/");
    }
    /**
     * 构建提示词
     * @param user
     * @param message
     * @param description
     * @return
     */
    private String buildPrompt(User user, String message, String description){
        return AIFactory.getInstance().buildPromptWord(user, message, description);
    }
    /**
     * 构建关键词
     * @return
     */
    private List<String> buildKeyword(){
        return new LinkedList<>();
    }

    @Override
    public List<SessionRecordData> initSessionRecordData(){

        return new LinkedList<>();
    }

    @Override
    public List<ContentItem> buildAttachContent(User user, String message){
        return null;
    }

    @Override
    public void parseAIMessage(User user, String message) {
    }

    /**
     * 发送聊天消息
     * @param message
     * @param prompt
     * @param user
     * @return
     */
    protected String buildSendMessage(String message, String prompt, User user, String agentCode) throws Exception {
        return buildSendMessage(message,  prompt, user, agentCode, null);
    }
    /**
     * 发送聊天消息
     * @param message
     * @param prompt
     * @param user
     * @return
     */
    protected String buildSendMessage(String message, String prompt, User user, String agentCode, String messageId) throws Exception {
        return buildSendMessage(message, prompt, user, agentCode, messageId, null);
    }

    /**
     * 发送聊天消息
     * @param message
     * @param user
     * @param agentCode
     * @param promptWordKey
     * @return
     * @throws Exception
     */
    protected String buildSendMessage(String message, User user, String agentCode, Map<String, String> promptWordKey) throws Exception {
        return buildSendMessage(message, null, user, agentCode, null, promptWordKey);
    }
    /**
     * 发送聊天消息
     * @param message
     * @param user
     * @param agentCode
     * @param messageId
     * @param promptWordKey
     * @return
     * @throws Exception
     */
    protected String buildSendMessage(String message, User user, String agentCode, String messageId, Map<String, String> promptWordKey) throws Exception {
        return buildSendMessage(message, null, user, agentCode, messageId, promptWordKey);
    }
    /**
     * 发送聊天消息
     * @param message
     * @param prompt
     * @param user
     * @return
     */
    protected String buildSendMessage(String message, String prompt, User user, String agentCode, String messageId, Map<String, String> promptWordKey) throws Exception {
        return buildSendMessage(message, prompt, user, agentCode, messageId, promptWordKey, null);
    }
    /**
     * 发送聊天消息
     * @param message
     * @param prompt
     * @param user
     * @return
     */
    protected String buildSendMessage(String message, String prompt, User user, String agentCode, String messageId, Map<String, String> promptWordKey, List<ContentItem> attachContent) throws Exception {
        RequestBodyChatModel requestBodyModel = new RequestBodyChatModel(message, prompt, user.getUserName(), agentCode, ClientService.getInstance().getAppId());
        requestBodyModel.setMessageId(messageId);
        requestBodyModel.setPromptWordKey(promptWordKey);
        requestBodyModel.setAttachContent(attachContent);
        requestBodyModel.setUserId(user.getUserID());
        requestBodyModel.setUserName(user.getUserName());
        String response = HttpUtils.post(buildServiceUrl(), JsonObjectUtil.toJson(requestBodyModel), 1000000);
        String functionJson = FunctionUtil.extractFunctionContent(response);
        if (Util.isEmpty(functionJson)){
            functionJson = extractFunctionContent(response);
        }
        //去掉AI出现//的注释
        functionJson = FunctionUtil.removeSingleLineComments(functionJson);
        return functionJson;
    }


    /**
     * 发送聊天消息
     * @param message
     * @param user
     * @param agentCode
     * @return
     * @throws Exception
     */
    protected String buildSendMessage(String message, User user, String agentCode) throws Exception {
        return buildSendMessage(message, user, agentCode, new HashMap<>());
    }
    /**
     * 发送聊天消息
     * @param message
     * @param user
     * @param agentCode
     * @return
     * @throws Exception
     */
    protected String buildSendMessage(String message, User user, String agentCode, Map<String, String> map, List<ContentItem> contentItems) throws Exception {
        return buildSendMessage(message, null, user, agentCode,null,  map,  contentItems);
    }
    /**
     * 发送聊天消息
     * @param message
     * @param user
     * @param agentCode
     * @return
     * @throws Exception
     */
    protected String buildSendMessage(String message, User user, String agentCode, String messageId) throws Exception {
        RequestBodyChatModel requestBodyModel = new RequestBodyChatModel(message, user.getUserName(), agentCode, ClientService.getInstance().getAppId());
        requestBodyModel.setMessageId(messageId);
        String response = HttpUtils.post(buildServiceUrl(), JsonObjectUtil.toJson(requestBodyModel), 1000000);
        String functionJson = FunctionUtil.extractFunctionContent(response);
        if (Util.isEmpty(functionJson)){
            functionJson = extractFunctionContent(response);
        }
        //去掉AI出现//的注释
        functionJson = FunctionUtil.removeSingleLineComments(functionJson);
        return functionJson;
    }

    /**
     * 发送聊天消息 - SSE流式返回
     * @param message 消息内容
     * @param prompt 提示词
     * @param user 用户
     * @param agentCode 智能体编码
     * @return Flux<ServerSentEvent<EventModel>> SSE流
     */
    protected Flux<ServerSentEvent<EventModel>> buildSendMessageSSE(String message, String prompt, User user, String agentCode) throws UnifyConfigException {
        RequestBodyChatModel requestBodyModel = new RequestBodyChatModel(message, prompt, user.getUserName(), agentCode, ClientService.getInstance().getAppId());
        return buildSendMessageSSE(requestBodyModel);
    }

    /**
     * 发送聊天消息 - SSE流式返回
     * @param message 消息内容
     * @param prompt 提示词
     * @param user 用户
     * @param agentCode 智能体编码
     * @return Flux<ServerSentEvent<EventModel>> SSE流
     */
    protected Flux<ServerSentEvent<EventModel>> buildSendMessageSSE(String message, String prompt, User user, String agentCode, String messageId) throws UnifyConfigException {
        RequestBodyChatModel requestBodyModel = new RequestBodyChatModel(message, prompt, user.getUserName(), agentCode, ClientService.getInstance().getAppId());
        return buildSendMessageSSE(requestBodyModel);
    }
    /**
     * 发送聊天消息 - SSE流式返回
     * @param message 消息内容
     * @param user 用户
     * @param agentCode 智能体编码
     * @return Flux<ServerSentEvent<EventModel>> SSE流
     */
    protected Flux<ServerSentEvent<EventModel>> buildSendMessageSSE(String message, User user, String agentCode, String messageId, Map<String, String> promptWordKey) throws UnifyConfigException {
        RequestBodyChatModel requestBodyModel = new RequestBodyChatModel(message, user.getUserName(), agentCode, ClientService.getInstance().getAppId());
        requestBodyModel.setPromptWordKey(promptWordKey);
        requestBodyModel.setMessageId(messageId);
        return buildSendMessageSSE(requestBodyModel);
    }
    /**
     * 发送聊天消息 - SSE流式返回
     * @param message 消息内容
     * @param user 用户
     * @param agentCode 智能体编码
     * @return Flux<ServerSentEvent<EventModel>> SSE流
     */
    protected Flux<ServerSentEvent<EventModel>> buildSendMessageSSE(String message, User user, String agentCode) throws UnifyConfigException {
        RequestBodyChatModel requestBodyModel = new RequestBodyChatModel(message, user.getUserName(), agentCode, ClientService.getInstance().getAppId());
        return buildSendMessageSSE(requestBodyModel);
    }
    /**
     * 发送聊天消息 - SSE流式返回
     * @param requestBodyModel 请求体
     * @return Flux<ServerSentEvent<EventModel>> SSE流
     */
    protected Flux<ServerSentEvent<EventModel>> buildSendMessageSSE(RequestBodyChatModel requestBodyModel) {
        String url = buildSseServiceUrl();
        if (Util.isEmpty(url)) {
            return Flux.error(new Exception("AI服务地址未配置"));
        }
        WebClient webClient = AIService.getInstance().initWebClient();
        HttpHeaders headers = AIService.getInstance().initHeaders();
        try {
            return webClient.post()
                    .uri(url)
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .bodyValue(JsonObjectUtil.toJson(requestBodyModel))
                    .retrieve()
                    .bodyToFlux(String.class)
                    .map(chunk -> {
                        // 处理 SSE 数据格式
                        String text = chunk;
                        if (chunk.startsWith(AIConstant.PARAM_FLUX_DATA)) {
                            text = chunk.substring(AIConstant.PARAM_FLUX_DATA.length());
                        }
                        if (!Util.isEmpty(text)) {
                            try {
                                EventModel eventModel = JsonObjectUtil.toObject(text, EventModel.class);
                                return ServerSentEvent.<EventModel>builder()
                                        .data(eventModel)
                                        .build();
                            } catch (Exception e) {
                                // 解析失败，返回原始文本
                                return createTextEvent(messageId, text);
                            }
                        }
                        return createTextEvent(messageId, "");
                    })
                    .filter(event -> event.data() != null && !Util.isEmpty(event.data().getText()))
                    .onErrorResume(e -> Flux.just(ServerSentEvent.<EventModel>builder()
                            .data(new EventModel(messageId, "错误: " + e.getMessage(), 0))
                            .build()));
        } catch (Exception e) {
            return Flux.error(e);
        }
    }

    /**
     * 发送聊天消息并实时输出（阻塞等待完成）
     * 每收到一条 SSE 消息，通过 emitProgress 实时推送给前端
     * 等待 SSE 流完成后返回所有消息内容
     * 
     * @param message 消息内容
     * @param user 用户
     * @param agentCode 智能体编码
     * @return SSE 流的所有消息内容拼接结果
     */
    protected String buildSendMessageAndEmit(String message, User user, String agentCode) throws Exception {
        return buildSendMessageAndEmit(message, user, agentCode, true);
    }
    /**
     * 发送聊天消息并实时输出（阻塞等待完成）
     * 每收到一条 SSE 消息，通过 emitProgress 实时推送给前端
     * 等待 SSE 流完成后返回所有消息内容
     *
     * @param message 消息内容
     * @param user 用户
     * @param agentCode 智能体编码
     * @return SSE 流的所有消息内容拼接结果
     */
    protected String buildSendMessageAndEmit(String message, User user, String agentCode, String messageId) throws Exception {
        return buildSendMessageAndEmit(message, user, agentCode, true, messageId);
    }
    /**
     * 发送聊天消息并实时输出（阻塞等待完成）
     * 每收到一条 SSE 消息，通过 emitProgress 实时推送给前端
     * 等待 SSE 流完成后返回所有消息内容
     *
     * @param message 消息内容
     * @param user 用户
     * @param agentCode 智能体编码
     * @return SSE 流的所有消息内容拼接结果
     */
    protected String buildSendMessageAndEmit(String message, User user, String agentCode, String messageId, Map<String, String> promptWordKey) throws Exception {
        return buildSendMessageAndEmit(message, user, agentCode, true, messageId, promptWordKey);
    }

    /**
     * 发送聊天消息并实时输出（阻塞等待完成）
     * 每收到一条 SSE 消息，通过 emitProgress 实时推送给前端
     * 等待 SSE 流完成后返回所有消息内容
     * 
     * @param message 消息内容
     * @param user 用户
     * @param agentCode 智能体编码
     * @param emitProgress 是否通过 emitProgress 输出进度，false 则只收集结果不输出
     * @return SSE 流的所有消息内容拼接结果
     */
    protected String buildSendMessageAndEmit(String message, User user, String agentCode, boolean emitProgress) throws Exception {
        Flux<ServerSentEvent<EventModel>> sseFlux = buildSendMessageSSE(message, user, agentCode);
        return executeSSEAndWait(sseFlux, emitProgress);
    }

    /**
     * 发送聊天消息并实时输出（阻塞等待完成）
     * 每收到一条 SSE 消息，通过 emitProgress 实时推送给前端
     * 等待 SSE 流完成后返回所有消息内容
     *
     * @param message 消息内容
     * @param user 用户
     * @param agentCode 智能体编码
     * @param emitProgress 是否通过 emitProgress 输出进度，false 则只收集结果不输出
     * @return SSE 流的所有消息内容拼接结果
     */
    protected String buildSendMessageAndEmit(String message, User user, String agentCode, boolean emitProgress, String messageId) throws Exception {
        Flux<ServerSentEvent<EventModel>> sseFlux = buildSendMessageSSE(message, user, agentCode, messageId, null);
        return executeSSEAndWait(sseFlux, emitProgress);
    }
    /**
     * 发送聊天消息并实时输出（阻塞等待完成）
     * 每收到一条 SSE 消息，通过 emitProgress 实时推送给前端
     * 等待 SSE 流完成后返回所有消息内容
     *
     * @param message 消息内容
     * @param user 用户
     * @param agentCode 智能体编码
     * @param emitProgress 是否通过 emitProgress 输出进度，false 则只收集结果不输出
     * @return SSE 流的所有消息内容拼接结果
     */
    protected String buildSendMessageAndEmit(String message, User user, String agentCode, boolean emitProgress, String messageId, Map<String, String> promptWordKey) throws Exception {
        Flux<ServerSentEvent<EventModel>> sseFlux = buildSendMessageSSE(message, user, agentCode, messageId, promptWordKey);
        return executeSSEAndWait(sseFlux, emitProgress);
    }
    /**
     * 发送聊天消息并实时输出（阻塞等待完成）
     * 每收到一条 SSE 消息，通过 emitProgress 实时推送给前端
     * 等待 SSE 流完成后返回所有消息内容
     * 
     * @param message 消息内容
     * @param prompt 提示词
     * @param user 用户
     * @param agentCode 智能体编码
     * @return SSE 流的所有消息内容拼接结果
     */
    protected String buildSendMessageAndEmit(String message, String prompt, User user, String agentCode) throws Exception {
        return buildSendMessageAndEmit(message, prompt, user, agentCode, true);
    }

    /**
     * 发送聊天消息并实时输出（阻塞等待完成）
     * 每收到一条 SSE 消息，通过 emitProgress 实时推送给前端
     * 等待 SSE 流完成后返回所有消息内容
     * @param message 消息内容
     * @param prompt 提示词
     * @param user 用户
     * @param agentCode 智能体编码
     * @param messageId
     * @return
     * @throws Exception
     */
    protected String buildSendMessageAndEmit(String message, String prompt, User user, String agentCode, String messageId) throws Exception {
        return buildSendMessageAndEmit(message, prompt, user, agentCode, true, messageId);
    }
    /**
     * 发送聊天消息并实时输出（阻塞等待完成）
     * 
     * @param message 消息内容
     * @param prompt 提示词
     * @param user 用户
     * @param agentCode 智能体编码
     * @param emitProgress 是否通过 emitProgress 输出进度
     * @return SSE 流的所有消息内容拼接结果
     */
    protected String buildSendMessageAndEmit(String message, String prompt, User user, String agentCode, boolean emitProgress) throws Exception {
        Flux<ServerSentEvent<EventModel>> sseFlux = buildSendMessageSSE(message, prompt, user, agentCode);
        return executeSSEAndWait(sseFlux, emitProgress);
    }
    /**
     * 发送聊天消息并实时输出（阻塞等待完成）
     *
     * @param message 消息内容
     * @param prompt 提示词
     * @param user 用户
     * @param agentCode 智能体编码
     * @param emitProgress 是否通过 emitProgress 输出进度
     * @return SSE 流的所有消息内容拼接结果
     */
    protected String buildSendMessageAndEmit(String message, String prompt, User user, String agentCode, boolean emitProgress, String messageId) throws Exception {
        Flux<ServerSentEvent<EventModel>> sseFlux = buildSendMessageSSE(message, prompt, user, agentCode, messageId);
        return executeSSEAndWait(sseFlux, emitProgress);
    }




    /**
     * 执行 SSE 流并等待完成
     * 
     * @param sseFlux SSE 流
     * @param emitProgress 是否通过 emitProgress 输出进度
     * @return 所有消息内容拼接结果
     */
    private String executeSSEAndWait(Flux<ServerSentEvent<EventModel>> sseFlux, boolean emitProgress) throws Exception {
        StringBuilder result = new StringBuilder();
        AtomicReference<Exception> errorRef = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        sseFlux.subscribe(
                event -> {
                    if (event.data() != null) {
                        String text = event.data().getText();
                        result.append(text);
                        manySink.tryEmitNext(event);
//                        messageProgress(text);
                    }
                },
                error -> {
                    if (emitProgress) {
                        emitProgress("SSE 错误: " + error.getMessage());
                    }
                    errorRef.set(new Exception("SSE 流错误: " + error.getMessage(), error));
                    latch.countDown();
                },
                () -> {
                    latch.countDown();
                }
        );

        // 等待 SSE 完成
        latch.await();

        // 检查是否有错误
        if (errorRef.get() != null) {
            throw errorRef.get();
        }

        return result.toString();
    }

    /**
     *
     * @param input
     * @return
     */
    public static String extractFunctionContent(String input) {
        int startIndex = input.lastIndexOf("```json");
        int endIndex = input.lastIndexOf("```");
        if (startIndex != -1 && endIndex != -1 && endIndex >= startIndex) {
            startIndex += "```json".length();
            return input.substring(startIndex, endIndex).trim();
        } else {
            return input;
        }
    }
    /**
     * 判断是否是控制台发送请求
     * @return
     */
    protected boolean isControl() {
        try {
            String signature =  UserContext.getContext().getRequest().getHeader("signature");
            if (!Util.isEmpty(signature)){
                return true;
            }
        } catch (Exception e) {

        }
        return false;
    }

    /**
     * 获取url地址
     * @return
     */
    public String getHttpUrl(){
        HttpServletRequest request = UserContext.getContext().getRequest();
        String url = null;
        try {
            URL urlHttp = new URL(request.getRequestURL().toString());

            String protocol = request.getHeader("X-Forwarded-Proto"); // 获取协议
            if (com.apexinfo.livecloud.common.util.Util.isEmpty(protocol)){
                protocol = request.getScheme(); // 如果没有头部，则获取 request 的 scheme
            }
            String host = urlHttp.getHost(); // 获取主机
            int port = urlHttp.getPort(); // 获取端口号

            String portUrl = request.getHeader("X-Forwarded-Port");//获取端口号
            if(!Util.isEmpty(portUrl)){
                port = F.toInt(portUrl);
            }

            // 如果端口为 -1，判断是否为默认端口，不显示默认端口
            if (((port == 80 ) && "http".equalsIgnoreCase(protocol)) ||
                    (port == 443 && "https".equalsIgnoreCase(protocol))) {
                url = protocol + "://" + host;
            } else {
                url = protocol + "://" + host + (port == -1 ? "" : ":" + port); // 如果不是默认端口则显示端口
            }
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }
        return url + request.getContextPath();
    }

    /**
     * 创建文本事件
     * @param messageId
     * @param text
     * @return
     */
    protected ServerSentEvent<EventModel> createTextEvent(String messageId, String text) {
        return ServerSentEvent.<EventModel>builder()
                .data(new EventModel(messageId, text, 0))
                .build();
    }
    /**
     * 创建文本事件
     * @param messageId
     * @param text
     * @return
     */
    protected ServerSentEvent<EventModel> createTextSysEvent(String messageId, String text) {
        return ServerSentEvent.<EventModel>builder()
                .data(new EventModel(messageId, text, 2))
                .build();
    }
    /**
     * 创建步骤时间
     * @param messageId
     * @param text
     * @return
     */
    protected ServerSentEvent<EventModel> createStepSysEvent(String messageId, String text, String stepId, int stepStatus, String stepMessage, String stepTime) {
        EventModel eventModel = new EventModel(messageId, text, 3, stepId, stepStatus, stepMessage, stepTime);
        return ServerSentEvent.<EventModel>builder()
                .data(eventModel)
                .build();
    }
    public SynchronousSink<ServerSentEvent<EventModel>> getSink() {
        return sink;
    }

    public void setSink(SynchronousSink<ServerSentEvent<EventModel>> sink) {
        this.sink = sink;
    }

    public Sinks.Many<ServerSentEvent<EventModel>> getManySink() {
        return manySink;
    }

    public void setManySink(Sinks.Many<ServerSentEvent<EventModel>> manySink) {
        this.manySink = manySink;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public List<String> getFileList() {
        return fileList;
    }

    public void setFileList(List<String> fileList) {
        this.fileList = fileList;
    }

    /**
     * 发送进度消息（支持多次调用）
     * @param text 消息内容
     */
    protected void emitProgress(String text) {
        if (manySink != null) {
            manySink.tryEmitNext(createTextSysEvent(messageId, text));
        }
    }

    /**
     * 发送进度消息（支持多次调用）
     * @param text 消息内容
     */
    protected void sendStep(String messageId, String text, String stepId, int stepStatus, String stepMessage, String stepTime) {
        if (manySink != null) {
            manySink.tryEmitNext(createStepSysEvent(messageId, text, stepId,  stepStatus, stepMessage, stepTime));
        }
    }
    /**
     * 发送进度消息（支持多次调用）
     * @param text 消息内容
     */
    protected void messageProgress(String text) {
        if (manySink != null) {
            manySink.tryEmitNext(createTextSysEvent(messageId, text));
        }
    }

    /**
     * 使用 ===HTML_START=== 和 ===HTML_END=== 包裹字符串
     * @param content 需要包裹的字符串
     * @return 包裹后的字符串
     */
    protected String wrapWithHtmlTags(String content) {
        return "===HTML_START=== " + content + " ===HTML_END===";
    }
}
