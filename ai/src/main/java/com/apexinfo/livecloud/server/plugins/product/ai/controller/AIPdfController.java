package com.apexinfo.livecloud.server.plugins.product.ai.controller;

import com.apexinfo.livecloud.server.core.web.AbstractController;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.model.FileDownModel;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIPdfController
 * @date 2025/7/4 12:01
 * @Description: todo
 */
@Controller
@ResponseBody
public class AIPdfController extends AbstractController {
    @RequestMapping(value = AIConstant.CONTROLLER_PDF_EXPORT)
    public ResponseEntity<byte[]> exportTemplate(HttpServletRequest request, HttpServletResponse response) {
        String id = request.getParameter("id");
        FileDownModel fileDownModel = AIService.getInstance().buildContent(id);
//        String fileName = ParamConfig.getInstance().getAppDescribe() + "AI会话.pdf";
        return download(fileDownModel.getFileName(), fileDownModel.getContent());
    }
}
