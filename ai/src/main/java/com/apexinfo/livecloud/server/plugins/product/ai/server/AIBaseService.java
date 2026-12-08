package com.apexinfo.livecloud.server.plugins.product.ai.server;

import com.apex.form.*;
import com.apexinfo.livecloud.common.util.JsonObjectUtil;
import com.apexinfo.livecloud.common.util.ObjectUtil;
import com.apexinfo.livecloud.common.util.Util;
import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.common.HttpParam;
import com.apexinfo.livecloud.server.common.HttpUrl;
import com.apexinfo.livecloud.server.core.cache.CacheStorage;
import com.apexinfo.livecloud.server.core.cache.CacheStorageManager;
import com.apexinfo.livecloud.server.core.param.ParamConfig;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.Util.Base64ImageUtils;
import com.apexinfo.livecloud.server.plugins.product.ai.Util.HttpUtils;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.AgentService;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.FileModel;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.RoleModel;
import com.apexinfo.livecloud.server.plugins.product.ai.mapper.AIMapper;
import com.apexinfo.livecloud.server.plugins.product.ai.mapper.impl.AIMapperImpl;
import com.apexinfo.livecloud.server.plugins.product.ai.model.ContentItem;
import com.apexinfo.livecloud.server.plugins.product.ai.model.RequestBodyChatModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.RequestBodyModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.SessionRecordData;
import com.apexinfo.livecloud.server.plugins.product.ai.model.studio.AIAgent;
import com.apexinfo.livecloud.server.plugins.product.ai.model.studio.AIObjectTable;
import com.apexinfo.livecloud.server.plugins.product.unify.config.service.ClientService;
import org.apache.log4j.Logger;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import javax.servlet.http.HttpServletRequest;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIService
 * @date 2025/2/17 12:01
 * @Description: AI服务控制类
 */
public class AIBaseService {
    private static AIBaseService instance = null;
    //    private IForgetPasswordMapper dao;
    protected AIMapper aiMapper;
    private static final Logger logger = Logger.getLogger(AIBaseService.class);
    public static final Long CACHE_TIME = 3600000L;
    private WebClient webClient = null;
    protected HttpHeaders headers = null;
    private static final String FILE_TABLE_AI_ROLE = "T_Sys_AIRole";
    private static final String FILE_FIELD_AI_ROLE = "FPicture";
    private CacheStorage cacheStorage = CacheStorageManager.INSTANCE.getCacheStorage();
    private static final ExecutorService executorService = Executors.newFixedThreadPool(10);


    public static AIBaseService getInstance() {
        if (instance == null) {
            instance = new AIBaseService();
        }
        return instance;
    }

    protected AIBaseService() {
        init();
    }

    private void init() {
        aiMapper = new AIMapperImpl();
        initHeaders();
        initWebClient();
    }
    /**
     * 初始化请求头
     * @return
     */
    public HttpHeaders initHeaders(){
        if (headers == null){
            // 设置请求头，确保使用 UTF-8 编码
            headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/json; charset=UTF-8"));
            headers.setAcceptCharset(Collections.singletonList(StandardCharsets.UTF_8)); // 请求体编码为 UTF-8
            headers.setAccept(Collections.singletonList(MediaType.TEXT_EVENT_STREAM)); // 关键：接受流式响应
            headers.setCacheControl("no-cache"); // 禁用缓存
        }
        return headers;
    }

    /**
     * 初始化连接
     * @return
     */
    public WebClient initWebClient(){
        if (webClient == null){
            // 自定义 HttpClient 配置
            HttpClient httpClient = HttpClient.create()
                    .httpResponseDecoder(spec -> {
                        spec.maxHeaderSize(65536); // 设置最大头部大小
                        spec.maxChunkSize(262144);  // 设置最大块大小
                        return spec;
                    });

            // 创建一个自定义的 WebClient，并添加过滤器处理编码
            webClient = WebClient.builder()
                    .clientConnector(new ReactorClientHttpConnector(httpClient))
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, "application/json; charset=UTF-8")
                    .defaultHeader(HttpHeaders.ACCEPT_CHARSET, "UTF-8")
                    .filter(forceUtf8Encoding())  // 确保请求体编码为 UTF-8
                    .filter((req, next) -> next.exchange(req))  // 继续处理请求
                    .build();
        }
        return webClient;
    }
    /**
     * 自定义 ExchangeFilterFunction 来强制使用 UTF-8 编码
     * @return
     */
    private static ExchangeFilterFunction forceUtf8Encoding() {
        return ExchangeFilterFunction.ofResponseProcessor(clientResponse -> {
            try {
                // 获取原始响应头
                HttpHeaders originalHeaders = clientResponse.headers().asHttpHeaders();
                // 创建一个新的可写的 HttpHeaders 对象，并复制原始头信息
                HttpHeaders newHeaders = new HttpHeaders();
                newHeaders.putAll(originalHeaders);
                // 设置 Content-Type 为 application/json;charset=UTF-8
                newHeaders.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8");
                // 创建一个新的响应，设置修改后的响应头
                ClientResponse newResponse = clientResponse.mutate()
                        .headers(h -> h.putAll(newHeaders))
                        .build();
                return Mono.just(newResponse);
            } catch (UnsupportedOperationException e) {
                e.printStackTrace();
                throw e;
            }
        });
    }

    /**
     * 发送AI的方法
     * @param aiAgent
     * @return
     * @throws Exception
     */
    public String sendMessage(AIAgent aiAgent) throws Exception {
        List<ContentItem> contentItemList = buildAttachContent(aiAgent);
        return buildAIMessage(aiAgent.getMessage(), aiAgent.getCode(), contentItemList, aiAgent.getParams());
    }

    /**
     * AI文件提取
     * @param aiAgent
     */
    public void buildAIFileExtraction(AIAgent aiAgent) {
        User user = UserContext.getContext().getUser();
        HttpServletRequest request = ContextUtil.getRequest();
        // 使用线程池提交异步任务
        executorService.submit(() -> {
            try {
                UserContext.getContext().setUser(user);
                UserContext.getContext().setRequest(request);
                String service = AIFactory.getInstance().buildInitAgentService(user, aiAgent.getCode());
                AgentService agentService = ObjectUtil.loadObject(service, AgentService.class);
                List<ContentItem> contentItemList = agentService.buildAttachContent(user, JsonObjectUtil.toJson(aiAgent));
                String message = agentService.initMessage(JsonObjectUtil.toJson(aiAgent));
                //提示词
                Map<String, String> promptWordKey = agentService.initPromptMap(user, JsonObjectUtil.toJson(aiAgent));

                String result = buildAIMessage(message, aiAgent.getCode(), contentItemList, promptWordKey);
                result = removeMarkdownJsonIdentifiers(result);
                result = removeFunctionIdentifiers(result);
                agentService.parseAIMessage(user, result);
            } catch (Exception e) {
                logger.error("AI文件提取任务执行失败", e);
                e.printStackTrace();
            }
        });
        logger.info("AI文件提取任务已提交到线程池");
    }
    /**
     *
     * @param message 消息
     * @param agentCode 智能体编码
     * @param contentItemList 附件内容列表
     * @param promptWordKey 提示词
     * @return
     */
    public String buildAIMessage(String message, String agentCode, List<ContentItem> contentItemList, Map<String, String> promptWordKey){
        try {
            // 构建AI请求
            RequestBodyChatModel requestModel = new RequestBodyChatModel();
            // 根据文件信息构建提示词
            requestModel.setMessage(message);
            requestModel.setAgentCode(agentCode);
            requestModel.setAppId(ClientService.getInstance().getAppId());
            requestModel.setAttachContent(contentItemList);
            requestModel.setPromptWordKey(promptWordKey);
            // 调用AI接口
            String fullUrl = buildMessageUrl();
            String result = HttpUtils.post(fullUrl, JsonObjectUtil.toJson(requestModel), 1000000);
            result = removeMarkdownJsonIdentifiers(result);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }


    /**
     * 添加初始化数据
     * @return
     */
    protected RoleModel buildRoleModel(){
        RoleModel roleModel = new RoleModel();
        roleModel.setId("0");
        roleModel.setName("智能助手");
        roleModel.setDescription("你是一个人工智能助手，能够帮助用户解决遇到的各种问题，在需要时提供相关信息和建议。");
        roleModel.setPicture(ContextUtil.getContextPath() + AIConstant.PARAM_AI_DEFAULT_AI);
        roleModel.setSystem(true);
        return roleModel;
    }

    /**
     * 添加初始化数据
     * @return
     */
    protected RoleModel buildRoleModel(String agentCode){
        RoleModel roleModel = new RoleModel();
        roleModel.setId(agentCode);
        roleModel.setName("智能助手");
        roleModel.setDescription("你是一个人工智能助手，能够帮助用户解决遇到的各种问题，在需要时提供相关信息和建议。");
        roleModel.setPicture(ContextUtil.getContextPath() + AIConstant.PARAM_AI_DEFAULT_AI);
        roleModel.setSystem(true);
        return roleModel;
    }

    /**
     * 处理文件流
     * @param fileModelList
     */
    public void processDocumentEntry(List<FileModel> fileModelList) throws SQLException {
        // 提取table和ID的值
        String tableName = null;
        String id = null;
        if (fileModelList == null || fileModelList.size() ==0) {
            return;
        }
        for (FileModel model : fileModelList) {
            if ( model.getValue() == null){
                continue;
            }
            if (Objects.equals(model.getName(), "table") ) {
                tableName = (String) model.getValue();
            } else if ("ID".equals(model.getName())) {
                id = (String) model.getValue();
            }
        }
        if (Util.isEmpty(tableName)  || Util.isEmpty(id)) {
            return;
        }
        FormBuilder formBuilder = FormBuilder.create(tableName);
        FormObject formObject = formBuilder.getFormObject(id);
        for (FileModel model : fileModelList) {
            if (Util.isEmpty(model.getName())){
                continue;
            }
            if (Objects.equals(model.getName(), "table") || Objects.equals(model.getName(), "ID")){
                continue;
            }
            Column fileCol = formObject.getColumn(model.getName());
            fileCol.setValue(model.getValue().toString());
        }
        formObject.setOperate(FormConstant.OP_UPDATE);
        formBuilder.doOperate(formObject);
    }

    /**
     * 使用 ===HTML_START=== 和 ===HTML_END=== 包裹字符串
     * @param content 需要包裹的字符串
     * @return 包裹后的字符串
     */
    protected String wrapWithHtmlTags(String content) {
        return "  ===FUNCTION_START=== ===HTML_START=== " + content + " ===HTML_END=== ===FUNCTION_END=== ";
    }

    /**
     *
     * @return
     */
    protected String buildExportPath(String id) {
        if (Util.isEmpty(id)){
            id = aiMapper.getMaxIdMessage();
        }
        String url = HttpUrl.build()
                .setUri(AIConstant.CONTROLLER_PDF_EXPORT)
                .setParams(new HttpParam("id", String.valueOf(id)))
                .toUrl();

        return wrapWithHtmlTags("\n" +
                "            \n" +
                "<div class=\"hint\" style=\"\n" +
                "    width: 100%;\n" +
                "    display: flex;\n" +
                "    justify-content: flex-end;\n" +
                "\">" +
                "<button onclick=\"window.location.href ='"+ url + "'\" class=\"link\" style=\"border: none;margin-right: 10px;cursor: pointer;color: var(--dark-screen-hover-text,#fff);background: var(--dark-screen-btn-bg,var(--primary-main));border-radius: 4px;padding: .5rem;\">导出pdf</button> </div>" +
                "                 ");
    }
    /**
     * 去除AI输出中的标识符
     * @param content 原始内容
     * @return 去除标识符后的内容
     */
    public static String removeOutputMarkers(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        return content.replace("===HTML_START===", "")
                .replace("===HTML_END===", "")
                .replace("===FUNCTION_START===", "")
                .replace("===FUNCTION_END===", "")
                .replace("===TEMPLATE_START===", "")
                .replace("===TEMPLATE_END===", "");
    }

    /**
     * 构建AI服务URL
     * @return 完整的AI服务URL
     */
    protected String buildMessageUrl() {
        String url = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_CONNECT_URL);
        String fullUrl = url.endsWith("/") ? url + "api/getMessage" : url + "/api/getMessage";
        return fullUrl.replaceAll("(?<!:)/+", "/");
    }

    /**
     * 去除JSON字符串中的Markdown标识符
     * @param jsonString JSON字符串
     * @return 清理后的JSON字符串
     */
    protected String removeMarkdownJsonIdentifiers(String jsonString) {
        String regex = "(?s)```json(.*?)```";
        return jsonString.replaceAll(regex, "$1").trim();
    }

    /**
     * 去除JSON字符串中的函数标识符
     * @param jsonString JSON字符串
     * @return 清理后的JSON字符串
     */
    protected String removeFunctionIdentifiers(String jsonString) {
        if (Util.isEmpty(jsonString)) {
            return jsonString;
        }
        return jsonString.replace("===FUNCTION_START===", "")
                .replace("===FUNCTION_END===", "")
                .trim();
    }

    /**
     * AI调用API发送内容
     * @param code
     * @param message
     * @return
     * @throws Exception
     */
    public String buildSendContent(String code, String message, List<SessionRecordData> data) throws Exception {
        return buildSendContent(code, message, ClientService.getInstance().getAppId(), data);
    }
    /**
     * AI调用API发送内容
     * @param code
     * @param message
     * @param appId
     * @return
     * @throws Exception
     */
    public String buildSendContent(String code, String message, String appId, List<SessionRecordData> data) throws Exception {
        RequestBodyChatModel requestModel = new RequestBodyChatModel(message, null, null, code, appId);
        requestModel.setData(data);
        String url = buildSendApiUrl();
        return HttpUtils.post(url, JsonObjectUtil.toJson(requestModel), 1000000);
    }

    /**
     * 构建发送API地址
     * @return
     */
    protected String buildSendApiUrl() {
        String url = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_CONNECT_URL, "", String.class);
        // 基于配置的 serviceUrl 拼接路径
        String fullUrl = url.endsWith("/") ? url + "api/getMessage" : url + "/api/getMessage";
        return fullUrl.replaceAll("(?<!:)/+", "/");
    }
    /**
     * 构建服务地址
     * @return
     */
    protected String buildServiceUrl(){
        String url = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_CONNECT_URL, "", String.class);
        if (Util.isEmpty(url)){
            return null;
        }
        url = url + "/api/chat";
        return url.replaceAll("(?<!:)/+", "/");
    }
    /**
     * 构建请求体
     * @param requestBody
     * @param url
     * @return
     * @throws Exception
     */
    protected Mono<ClientResponse> buildRequestMono(RequestBodyModel requestBody, String url) throws Exception {
        WebClient webClient = initWebClient();
//        // 设置请求头，确保使用 UTF-8 编码
        HttpHeaders headers = initHeaders();
        return webClient.post()
                .uri(url)
                .headers(httpHeaders -> httpHeaders.addAll(headers))
                .bodyValue(JsonObjectUtil.toJson(requestBody))
                .exchange();
    }

    /**
     * 判断当前用户能否使用AI
     * @param user
     * @return
     */
    public boolean isAIEnable(User user) {
        boolean enable = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_ENABLED, Boolean.FALSE.toString(), Boolean.class);
        return enable && AIService.getInstance().isEnableDisplayPosition(AIConstant.PARAM_TOOLBAR) && ContextUtil.getUser().hasRight(AIConstant.PARAM_AI) && AIFactory.getInstance().buildAgentModels(user, false).size() > 0;
    }
    public boolean isAIEnable() {
        User user = ContextUtil.getUser();
        return isAIEnable(user);
    }

    /**
     * 提取附件
     * @param aiAgent
     * @return
     */
    public List<ContentItem> buildAttachContent(AIAgent aiAgent){

        List<ContentItem> contentItemList = new LinkedList<>();
        if (aiAgent == null || aiAgent.getObjectTableList() == null){
            return null;
        }
        for(AIObjectTable aiObjectTable : aiAgent.getObjectTableList()){
            if (aiObjectTable.getFiles() == null || aiObjectTable.getFiles().size() == 0){
                continue;
            }
            try {
                FormBuilder fb = FormBuilder.create(aiObjectTable.getTable());
                FormObject object = fb.getFormObject(aiObjectTable.getId().toString());
                for (String file : aiObjectTable.getFiles()){
                    Column column = object.getColumn(file);
                    if (column == null || !column.isDocument()){
                        continue;
                    }
                    DocumentInfo documentInfo = column.loadDocument(true);
                    if (documentInfo instanceof MultiDocumentInfo) {
                        MultiDocumentInfo mulInfo = (MultiDocumentInfo) documentInfo;
                        List<DocEntry> entries = mulInfo.getEntries();
                        for (DocEntry entry : entries) {
                            String data = AIService.getInstance().processDocumentEntry(entry);
                            if (Util.isEmpty(data)) {
                                continue;
                            }
                            contentItemList.add(AIService.getInstance().buildContentItem(entry.getFilename(), data));
                        }
                    } else {
                        String data = processSingleDocument(documentInfo);
                        contentItemList.add(AIService.getInstance().buildContentItem(documentInfo.getFilename(), data));
                    }
                }
            } catch (SQLException e) {
                logger.error(e,e);
                e.printStackTrace();
            }
        }
        return contentItemList;
    }

    /**
     * 处理单附件的方法
     * @param documentInfo
     */
    private String processSingleDocument(DocumentInfo documentInfo) {
        try (InputStream inputStream = documentInfo.getInputStream()) {
            if (inputStream != null) {
                return Base64ImageUtils.inputStreamToBase64(inputStream, documentInfo.getFilename());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}