package com.apexinfo.livecloud.server.plugins.product.ai.prompt.service;

import com.apex.form.User;
import com.apexinfo.livecloud.server.common.TimeUtil;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.prompt.AbstractPromptService;
import org.apache.log4j.Logger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName CommonPromptService
 * @date 2025/3/31 19:23
 * @Description: 构建通用提示词
 */
public class CommonPromptService extends AbstractPromptService {
    private static final Logger logger = Logger.getLogger(CommonPromptService.class);
    @Override
    public List<String> buildPrompt(HttpServletRequest request, HttpServletResponse response, User user, String message) {
        List<String> prompts = new LinkedList<>();
        prompts.add(AIConstant.PROMPT_PARAM_NAME + user.getUserName() + "\n---\n");
        prompts.add(AIConstant.PROMPT_PARAM_TIME + TimeUtil.toString(new Date(), TimeUtil.YYYY_MM_DD_HH_mm_ss) + "\n---\n");
        return prompts;
    }
}
