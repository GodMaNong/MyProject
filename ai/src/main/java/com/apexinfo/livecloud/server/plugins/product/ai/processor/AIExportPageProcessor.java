package com.apexinfo.livecloud.server.plugins.product.ai.processor;

import com.apex.form.User;
import com.apexinfo.livecloud.server.common.exporter.Response;
import com.apexinfo.livecloud.server.core.processor.event.EventBean;
import com.apexinfo.livecloud.server.core.processor.event.EventProcessor;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIDataService;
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
public class AIExportPageProcessor implements EventProcessor {
    protected static final Logger logger = Logger.getLogger(AIExportPageProcessor.class);
    @Override
    public <T extends EventBean> Response process(HttpServletRequest request, HttpServletResponse response, User user, T t) {
        String id = request.getParameter(AIConstant.PARAM_ID);
        return AIDataService.getInstance().buildResponse(id);
    }
}
