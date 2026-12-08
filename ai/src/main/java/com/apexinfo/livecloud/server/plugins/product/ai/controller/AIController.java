package com.apexinfo.livecloud.server.plugins.product.ai.controller;

import com.apex.livebos.sysobject.util.Util;
import com.apex.livebos.tool.security.Utils;
import com.apex.livebos.ui.react.page.content.UIPageModel;
import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.common.UIPageModelBuilder;
import com.apexinfo.livecloud.server.common.exception.PageException;
import com.apexinfo.livecloud.server.common.exporter.Response;
import com.apexinfo.livecloud.server.core.helper.Helper;
import com.apexinfo.livecloud.server.core.param.ParamConfig;
import com.apexinfo.livecloud.server.core.web.AbstractController;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.RoleModelData;
import com.apexinfo.livecloud.server.plugins.product.ai.model.EventModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.FileDownModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.MessageModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.UiConfig;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIDataService;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIFactory;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.SQLException;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIController
 * @date 2025/2/18 10:19
 * @Description: todo
 */
@RestController
public class AIController extends AbstractController {
    /**
     *
     * @param request
     * @param response
     * @return
     * @throws PageException
     */
    @RequestMapping(value = AIConstant.CONTROLLER_INDEX)
    public UIPageModel index(HttpServletRequest request, HttpServletResponse response) throws PageException {
        boolean enable = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_ENABLED, "false", Boolean.class);
        boolean hideModel = Boolean.parseBoolean(request.getParameter(AIConstant.PARAM_TOOLBAR));
        boolean hideAssistant = Boolean.parseBoolean(request.getParameter(AIConstant.PARAM_TOOLBAR));
        String mode = request.getParameter(AIConstant.PARAM_MODE);
        Response rs = null;
        if (!enable){
            rs = Response.ofSuccess(new RoleModelData(false));
        }else {
            rs = Response.ofSuccess(AIService.getInstance().getConfig(request, response, ContextUtil.getUser(), null, hideModel , hideAssistant, null, null, mode));
        }
        return UIPageModelBuilder.build("ai", rs);
    }
    /**
     * 上传文件
     * @param request
     * @param response
     * @return
     * @throws PageException
     */
    @RequestMapping(value = AIConstant.CONTROLLER_UPLOAD)
    public Response upload(HttpServletRequest request, HttpServletResponse response) throws PageException {
        setJsonResponse(request, response);
        MultipartFile file = null;
        MultipartHttpServletRequest multipartHttpServletRequest = (MultipartHttpServletRequest) request;
        MultiValueMap<String, MultipartFile> multiFileMap = multipartHttpServletRequest.getMultiFileMap();
        if (multiFileMap.get(AIConstant.PARAM_FILE) != null && multiFileMap.get(AIConstant.PARAM_FILE).size() > 0) {
            // 处理上传的文件
            file = multiFileMap.get(AIConstant.PARAM_FILE).get(0);
        }
        try {
            return Response.ofSuccess(AIService.getInstance().uploadFile(file));
        } catch (SQLException e) {
            logger.error(e,e);
            e.printStackTrace();
            return Response.ofFail(e.getMessage());
        }
    }
    /**
     *
     * @param request
     * @param response
     * @return
     * @throws PageException
     */
    @RequestMapping(value = AIConstant.CONTROLLER_CONFIG)
    public Response config(HttpServletRequest request, HttpServletResponse response) throws PageException {
        setJsonResponse(request, response);

        String toolbar = request.getParameter(AIConstant.PARAM_TOOLBAR);
        if (Utils.isEmpty(toolbar)) {
            toolbar = AIConstant.PARAM_TOOLBAR;
        }
        String operate = request.getParameter(AIConstant.PARAM_OPERATE);
        String token = request.getParameter(AIConstant.PARAM_TOKEN);
        String mode = request.getParameter(AIConstant.PARAM_MODE);
        UiConfig uiConfig = AIService.getInstance().buildCache(request, response, toolbar, token, operate, mode);

        if (Util.isEmpty(uiConfig.getToolbar())){
            uiConfig.setToolbar(AIConstant.PARAM_TOOLBAR);
        }

        boolean enable = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_ENABLED, "false", Boolean.class);
        if (enable && !Helper.getInstance().isMobile()){
            enable = AIService.getInstance().isEnableDisplayPosition(uiConfig.getToolbar());
        }
        Response rs = null;
        if(uiConfig.isEnable() || (enable && ContextUtil.getUser().hasRight("AI")
                && AIFactory.getInstance().buildAgentModels(getUser(request, response), false).size() > 0)){
            rs = Response.ofSuccess(AIService.getInstance().getConfig(request, response, ContextUtil.getUser(), uiConfig.getAgent()
                    , uiConfig.isHideModel(), uiConfig.isHideAssistant(), uiConfig.getToolbar(), uiConfig.getOperate(), uiConfig.getMode()));
        }else {
            rs = Response.ofSuccess(new RoleModelData(false));
        }
        return rs;
    }

    /**
     * AI交流接口
     * @param messageModel
     * @return
     * @throws PageException
     */
    @RequestMapping(value = AIConstant.CONTROLLER_MESSAGE_AI)
    public Flux<ServerSentEvent<EventModel>> streamMessage(@RequestBody MessageModel messageModel, HttpServletRequest request, HttpServletResponse response) throws PageException {
        try {
            return AIService.getInstance().process(messageModel, ContextUtil.getUser());
        } catch (Exception e) {
            return Flux.error(new ResponseStatusException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage(), e));
        }
    }

    /**
     *
     * @param request
     * @param response
     * @return
     * @throws PageException
     */
    @RequestMapping(value = AIConstant.CONTROLLER_ROLE_OPERATE)
    public Response roleOperate(HttpServletRequest request, HttpServletResponse response) throws PageException {
        setJsonResponse(request, response);
        String id = request.getParameter(AIConstant.PARAM_ID);
        String name = request.getParameter(AIConstant.PARAM_NAME);
        String description = request.getParameter(AIConstant.PARAM_DESCRIPTION);
        String operate = request.getParameter(AIConstant.PARAM_OPERATE);
        MultipartFile file = null;
        MultipartHttpServletRequest multipartHttpServletRequest = (MultipartHttpServletRequest) request;
        MultiValueMap<String, MultipartFile> multiFileMap = multipartHttpServletRequest.getMultiFileMap();
        if (multiFileMap.get(AIConstant.PARAM_FILE) != null && multiFileMap.get(AIConstant.PARAM_FILE).size() > 0) {
            // 处理上传的文件
            file = multiFileMap.get(AIConstant.PARAM_FILE).get(0);
        }
        return Response.ofSuccess(AIService.getInstance().operateRole(ContextUtil.getUser(), id, name, description, file,operate));
    }

    /**
     *
     * @param request
     * @param response
     * @return
     * @throws PageException
     */
    @RequestMapping(value = AIConstant.CONTROLLER_RECORD_OPERATE)
    public Response recordOperate(HttpServletRequest request, HttpServletResponse response) throws PageException {
        setJsonResponse(request, response);
        String id = request.getParameter(AIConstant.PARAM_ID);
        if (Util.isEmpty(id)){
            id = request.getParameter(AIConstant.PARAM_MESSAGE_ID);
        }
        String name = request.getParameter(AIConstant.PARAM_TITLE);
        String operate = request.getParameter(AIConstant.PARAM_OPERATE);
        return AIService.getInstance().operateRecord(request, response, ContextUtil.getUser(), id, name, operate);
    }

    /**
     * 构建标题
     * @param request
     * @param response
     * @return
     * @throws PageException
     */
    @RequestMapping(value = AIConstant.CONTROLLER_BUILD_TITLE)
    public Response buildTitle(HttpServletRequest request, HttpServletResponse response) throws PageException {
        setJsonResponse(request, response);
        String messageId = request.getParameter(AIConstant.PARAM_MESSAGE_ID);
        return Response.ofSuccess(AIService.getInstance().buildTitle(ContextUtil.getUser(), messageId));
    }


    @RequestMapping(value = AIConstant.CONTROLLER_AI_EXPORT)
    public ResponseEntity<byte[]> exportTemplate(HttpServletRequest request, HttpServletResponse response) {
        String id = request.getParameter("id");
        String exportType = request.getParameter("exportType");

        String fields = request.getParameter("fields");
        String startNumber = request.getParameter("startNumber");
        String endNumber = request.getParameter("endNumber");

        FileDownModel fileDownModel = AIDataService.getInstance().buildFileDownModel(id, exportType, fields, startNumber, endNumber);
        return download(fileDownModel.getFileName(), fileDownModel.getContent());
    }

    /**
     *
     * @param request
     * @param response
     * @return
     * @throws PageException
     */
    @RequestMapping(value = AIConstant.CONTROLLER_AI_EXPORT_UI)
    public UIPageModel exportIndex(HttpServletRequest request, HttpServletResponse response) throws PageException {
        String id = request.getParameter(AIConstant.PARAM_ID);
        Response response1 = AIDataService.getInstance().buildResponse(id);

        return UIPageModelBuilder.build("ai.data.export", response1);
    }
    
}
