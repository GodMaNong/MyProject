package com.apexinfo.livecloud.server.plugins.product.ai.studio;

import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.common.HttpParam;
import com.apexinfo.livecloud.server.common.HttpUrl;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.model.studio.AIAgent;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIService;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIStudioService;
import com.apexinfo.livecloud.server.plugins.product.studio.script.provider.ScriptProvider;
import org.apache.log4j.Logger;

import javax.servlet.http.HttpServletRequest;

/**
 * @ClassName: reIndexProvider
 * @Description: 索引重建
 * @Author WeiJie Yang
 * @Date 2023/03/13
 * @Version 1.0
 */
public class AIAgentProvider extends ScriptProvider {
    private static final Logger logger = Logger.getLogger(AIAgentProvider.class);


    /**
     * 构建AI智能体
     * @param code
     */
    public AIAgent buildAIAgent(String code) throws Exception{
        AIAgent model =  AIStudioService.getInstance().buildAIAgent(code);
        return model;
    }

    /**
     * AI定时调用模型
     * @param aiAgent
     */
    public String sendMessage(AIAgent aiAgent) throws Exception {
        return AIService.getInstance().sendMessage(aiAgent);
    }
    /**
     * 获取AI字段解析url
     * @param aiAgent
     * @return
     * @throws Exception
     */
    public String getAIFieldParseUrl(AIAgent aiAgent) throws Exception{
        HttpServletRequest request = ContextUtil.getRequest();
        request.getSession().setAttribute(aiAgent.getCode(), aiAgent);
        return HttpUrl.build()
                .setUri(AIConstant.CONTROLLER_UI)
                .setParams(new HttpParam(AIConstant.PARAM_EVENT, AIConstant.PARAM_EVENT_AI_POPUP)
                        , new HttpParam(AIConstant.PARAM_AGENT, aiAgent.getCode())
                        , new HttpParam(AIConstant.PROMPT_HIDE_MODEL, AIConstant.PARAM_TRUE)
                        , new HttpParam(AIConstant.PARAM_HIDE_ASSISTANT, AIConstant.PARAM_TRUE)
                        , new HttpParam(AIConstant.PARAM_TOOLBAR, AIConstant.PARAM_WINDOW))
                .toUrl();
    }
    /**
     * AI定时调用模型
     * @param aiAgent
     */
    public void pushAIMessage(AIAgent aiAgent) {
        AIService.getInstance().buildAIFileExtraction(aiAgent);
    }
}
