package com.apexinfo.livecloud.server.plugins.product.ai.prompt;

import com.apex.form.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface PromptService {
    /**
     * 构建提示数据
     * @return
     */
    public List<String> buildPrompt(HttpServletRequest request, HttpServletResponse response, User user, String message);

}
