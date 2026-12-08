package com.apexinfo.livecloud.server.plugins.product.ai;

import com.apexinfo.livecloud.server.core.Constants;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIConstant
 * @date 2023/02/02 15:29
 * @Description: AI常量类
 */
public class AIConstant extends Constants {
    public static final String COMPONENT_PLUGIN_TYPE_WELCOME = "livecloud.welcome";
    public static final String PLUGIN_NAME_PARAM = "livecloud.server.plugins.product.ai";
    public static final String CONTROLLER_INDEX = "/livecloud/ai/index.pagex";
    public static final String CONTROLLER_CONFIG = "/livecloud/ai/config.pagex";
    public static final String CONTROLLER_UPLOAD = "/livecloud/ai/upload.pagex";
    public static final String CONTROLLER_MODEL = "/livecloud/ai/model.pagex";
    public static final String CONTROLLER_MESSAGE = "/livecloud/ai/message.pagex";
    public static final String CONTROLLER_MESSAGE_AI = "/livecloud/ai/message.ai";
    public static final String CONTROLLER_BUILD_TITLE = "/livecloud/ai/buildTitle.pagex";
    public static final String CONTROLLER_ROLE_OPERATE = "/livecloud/ai/role/operate.pagex";
    public static final String CONTROLLER_RECORD_OPERATE = "/livecloud/ai/record/operate.pagex";
    public static final String CONTROLLER_PDF_EXPORT = "/livecloud/ai/pdf/export.pagex";
    public static final String CONTROLLER_AI_EXPORT_UI = "/livecloud/ai/data/export.ui.pagex";
    public static final String CONTROLLER_AI_EXPORT = "/livecloud/ai/data/export.pagex";
    public static final String PARAM_MESSAGE_ID = "messageId";
    public static final String PARAM_SIGNATURE = "signature";
    public static final String PARAM_NAME = "name";
    public static final String PARAM_TITLE = "title";
    public static final String PARAM_ID = "id";
    public static final String PARAM_DESCRIPTION = "description";
    public static final String PARAM_OPERATE = "operate";
    public static final String PARAM_ENABLE = "enable";
    public static final String PARAM_TOKEN = "token";
    public static final String PARAM_MODE = "mode";
    public static final String PARAM_TYPE = "type";
    public static final String PARAM_HIDE_ASSISTANT = "hideAssistant";
    public static final String PARAM_HIDE_RECORD = "hideRecord";
    public static final String PARAM_HIDE_CREATE = "hideCreate";
    public static final String PARAM_AGENT = "agent";
//    public static final String PARAM_WINDOW ="window";
    public static final String PARAM_SIDEBAR ="sidebar";

    public static final String PARAM_KEYWORD = "keyword";
    public static final String PARAM_LABEL = "label";
    public static final String COLUMN_TITLE = "title";

    public static final String PARAM_TOOLBAR = "toolbar";
//    public static final String PARAM_SIDEBAR = "sidebar";
    public static final String PARAM_WINDOW = "window";
    public static final String PROMPT_PARAM_NAME = "用户名称";
    public static final String PROMPT_PARAM_TIME = "当前时间";
    public static final String PROMPT_HIDE_MODEL = "hideModel";
    public static final String PREFERENCE_UI_AI_ID = "livecloud.ui.ai.role.id";//保存角色id
    public static final String PREFERENCE_UI_RECORD_ID = "livecloud.ui.ai.record.id";//保存角色id
    public static final String PREFERENCE_UI_AI_MODEL = "livecloud.ui.ai.model";//模型id
    public static final String PARAM_URL_OPERATE ="/livecloud/operate.pagex";
    public static final String PARAM_EVENT = "event";
    public static final String PARAM_UPDATE_CONFIG ="ai.updateConfig";
    public static final String PARAM_IMAGE = "image";

    public static final String PARAM_DEFAULT_MODEL = "Qwen";
    public static final String PARAM_PLUGIN_AI = "livecloud.server.plugins.product.ai";
    public static final String PARAM_FUNCTION_START = "===FUNCTION_START===";
    public static final String PARAM_FUNCTION_END = "===FUNCTION_END===";
    public static final String PARAM_FLUX_DATA ="data:";
    public static final String PARAM_LOGIN_USER_PASSWORD ="LiveCloud_chat_Token";
    public static final String PARAM_FILE = "file";
    public static final String PARAM_AI_API = "/api/check"; //AI测试地址
    public static final String PARAM_AI_CHAT = "/api/chat"; //AI聊天地址
    public static final String PARAM_AI_BUILD_TITLE = "/api/buildTitle"; //AI聊天地址
    public static final String PARAM_AI_MESSAGE = "/api/message"; //AI简要聊天
    public static final String PARAM_AI_SSE_MESSAGE = "/api/chatMessage"; //AI简要聊天
    public static final String PARAM_AI_BUILD_MODEL = "/api/mode/config"; //AI模型地址
    public static final String PARAM_AI_AGENT_BUILD_MODEL = "/api/agent/buildModel"; //AI模型地址

    public static final String PARAM_AI_ENABLED = "livecloud.param.ai.enabled"; //启用AI智能助手
    public static final String PARAM_AI_CONNECT_URL = "livecloud.param.ai.connect.url"; //AI连接地址

    public static final String PARAM_AI_CONNECT_DISPLAY_POSITION ="livecloud.param.ai.display.position";//工具栏显示位置
    public static final String PARAM_AI_DEFAULT_AI = "/plug-in/livecloud/static/AI/picture/AI.png"; //AI连接地址

    public static final String I18N_AI_SERVICE_NO_CONFIGURATION = "livecloud.ai.message.service.no.configuration";
    public static final String I18N_SESSION_EMPTY = "livecloud.ai.message.session.cannot.empty";
    public static final String I18N_AGENT_EMPTY = "livecloud.ai.message.agentModel.cannot.empty";
    public static final String I18N_INTELLIGENT_ASSISTANT = "livecloud.ai.page.intelligent.assistant";

    public static final String I18N_MESSAGE_WELCOME = "您好，我是您的智能助理，很高兴为您服务。  ";

    public static final String PARAM_LIVECLOUD_AI_CONFIG = "livecloud.ai.config";

    public static final String PARAM_INTELLIGENT_CODE = "IntelligentAssistantService";
    public static final String PARAM_TOOLBAR_CODE = "livecloud/server/plugins/product/toolbar/ai";
    public static final String PARAM_OA_CODE = "AI_OAAssistant";
    public static final String PARAM_AI_FULL = "AIFull";

    public static final String PARAM_FILE_COMPARISON_CODE = "AI_FileComparisonAssistant";
    public static final String PARAM_FILE_CODE = "AI_FileExtractionAssistant";
    public static final String PARAM_MEET_CODE = "AI_MeetingAssistant";
    public static final String PARAM_SEARCH_CODE = "AI_SearchAssistant";
    public static final String PARAM_SESSION_SHOW = "T_Sys_SessionRecord_FShow";
    public static final String PARAM_ATTACHMENT = "FAttachment";
    public static final String PARAM_AGENT_ATTACHMENT = "T_AI_AgentAttachment";
    public static final String PARAM_TRUE ="true";


    public static final String TOPIC_NAME = "livecloud.core.event.listener.system.menu.refresh";
    public static final String PARAM_AI_CONFIG_TOKEN = "LiveCloud_ai_chat_Token";
    public static final String PARAM_EVENT_AI = "ai.ui";
    public static final String PARAM_EVENT_AI_POPUP = "ai.popup";
    public static final String PARAM_AI = "AI";
    public static final String PARAM_I18N = "i18n";
    public static final String I18N_OA_ASSISTANT = "livecloud.ai.message.oa.assistant";
    public static final String I18N_MEET_ASSISTANT = "livecloud.ai.message.meet.assistant";
    public static final String I18N_SEARCH_ASSISTANT = "livecloud.ai.message.search.assistant";
    public static final String I18N_OA_ASSISTANT_DESCRIPTION = "livecloud.ai.message.oa.assistant.description";
    public static final String I18N_MEET_ASSISTANT_DESCRIPTION = "livecloud.ai.message.meet.assistant.description";
    public static final String I18N_SEARCH_ASSISTANT_DESCRIPTION = "livecloud.ai.message.search.assistant.description";
    public static final String I18N_MESSAGE_INEFFECTIVE_AGENT = "livecloud.ai.message.ineffective.agent";//无效的智能体


    //参数
    public static final String PARAM_AI_SHOW_MODE = "livecloud.param.ai.show.Mode";//AI显示模式
    public static final String PARAM_AI_OPERATION_DISPLAYS_LOCATION = "livecloud.param.ai.operation.displays.location";//AI操作栏显示位置
    public static final String PARAM_AI_DEFAULT_PROFILE_PICTURE_URL = "livecloud.param.ai.default.profile.picture.url";//AI智能体默认头像地址
    public static final String PARAM_AI_INTERFACE_DEFAULT_PROFILE_PICTURE_URL = "livecloud.param.interface.welcome.message.picture.url";//AI炫彩界面AI图片
    public static final String PARAM_AI_DEFAULT_PROFILE_PICTURE_SLOGAN = "livecloud.param.interface.welcome.message.slogan";//AI炫彩界面欢迎语

    public static final String DEFAULT_MODE = "1";
    public static final int TYPE_IMAGE = 1;
    public static final int TYPE_VIDEO = 2;
    public static final int TYPE_DOC = 3;
    public static final int TYPE_DEFAULT = 0;

    //缓存时间 10分钟
    public static final Long CACHE_TIME_UNITS = 600000L;
}


