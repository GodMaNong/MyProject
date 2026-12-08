package com.apexinfo.livecloud.server.plugins.product.ai.agent.service;

import com.apex.form.User;
import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.AbstractAgentService;
import com.apexinfo.livecloud.server.plugins.product.ai.model.AgentModel;

import java.util.concurrent.atomic.AtomicReference;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName IntelligentAssistantService
 * @date 2025/4/2 12:00
 * @Description: todo
 */
public class IntelligentAssistantService extends AbstractAgentService {

    @Override
    public AgentModel buildAgentModel() {
        return new AgentModel(AIConstant.PARAM_INTELLIGENT_CODE
                , AIConstant.I18N_INTELLIGENT_ASSISTANT
                , "综合助手"
                , ContextUtil.getContextPath() + AIConstant.PARAM_AI_DEFAULT_AI);
    }
    @Override
    public String processFunction(String function, User user, AtomicReference<StringBuilder> dataAccumulator) throws Exception {
        return null;
    }
}
