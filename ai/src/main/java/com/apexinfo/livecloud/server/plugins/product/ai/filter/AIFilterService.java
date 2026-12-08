package com.apexinfo.livecloud.server.plugins.product.ai.filter;

import com.apex.form.User;
import com.apex.form.servlet.LoginProcessor;
import com.apex.livebos.console.common.util.Util;
import com.apex.livebos.crypto.CipherUtil;
import com.apex.util.F;
import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.common.LBUtil;
import com.apexinfo.livecloud.server.common.servlet.Forward;
import com.apexinfo.livecloud.server.core.i18n.I18NUtil;
import com.apexinfo.livecloud.server.core.web.SSHInfo;
import com.apexinfo.livecloud.server.core.web.filter.service.FilterService;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;

import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIFilterService
 * @date 2023/3/8 17:16
 * @Description: todo
 */
public class AIFilterService implements FilterService {
    @Override
    public Forward execute(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws Exception {
        String servletPath = request.getServletPath();
        if(isIndex(servletPath) && ContextUtil.getUser(request) == null && !Util.isEmpty(request.getHeader(AIConstant.PARAM_SIGNATURE))){
            try {
                String signature = request.getHeader(AIConstant.PARAM_SIGNATURE);
                String userId = new String(CipherUtil.base64Decode(signature), StandardCharsets.UTF_8);
                User user = LBUtil.getUser(userId);
                ssh(request, response, new SSHInfo(F.toLong(user.getId())));
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }
    /**
     * 用户登录功能
     * @param request
     * @param response
     * @param sshInfo
     * @return
     * @throws Exception
     */
    private User ssh(HttpServletRequest request, HttpServletResponse response, SSHInfo sshInfo) throws Exception {
        User user = null;
        HttpSession session = request.getSession();
        String ip = request.getRemoteAddr();
        user = new User();
        int ret = user.login(sshInfo.getUid(), ip);
        if (ret <= 0) {
            throw new Exception(I18NUtil.getValue("service.loginfail"));
        } else {
            LoginProcessor.getInstance().process(request, response, session, user);
            return user;
        }
    }

    /**
     * 判定访问地址
     * @param servletPath
     * @return
     */
    private boolean isIndex(String servletPath){
        return Objects.equals(AIConstant.CONTROLLER_MESSAGE_AI, servletPath);
    }
}
