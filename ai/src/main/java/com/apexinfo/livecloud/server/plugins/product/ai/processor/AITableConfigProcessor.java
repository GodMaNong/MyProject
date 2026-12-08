package com.apexinfo.livecloud.server.plugins.product.ai.processor;

import com.apex.form.User;
import com.apexinfo.livecloud.server.common.exporter.Response;
import com.apexinfo.livecloud.server.core.processor.event.EventBean;
import com.apexinfo.livecloud.server.core.processor.event.EventProcessor;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIService;
import org.apache.log4j.Logger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIConfigProcessor
 * @date 2025/5/7 9:40
 * @Description: AI配置注册
 */
public class AITableConfigProcessor implements EventProcessor {
    protected static final Logger logger = Logger.getLogger(AITableConfigProcessor.class);
    @Override
    public <T extends EventBean> Response process(HttpServletRequest request, HttpServletResponse response, User user, T t) {
        String token = request.getParameter(AIConstant.PARAM_TOKEN);
        String agent = request.getParameter(AIConstant.PARAM_AGENT);
        return AIService.getInstance().buildResponse(token, agent);
    }
}
