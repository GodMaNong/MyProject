package com.apexinfo.livecloud.server.plugins.product.ai.agent.service;

import com.apex.form.*;
import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.AbstractAgentService;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.FileDetail;
import com.apexinfo.livecloud.server.plugins.product.ai.model.AgentModel;
import com.apexinfo.livecloud.server.plugins.product.fileservice.service.ApiPreviewService;
import org.apache.log4j.Logger;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName FileComparisonAssistantAgentService
 * @date 2026/3/11 11:46
 * @Description: todo
 */
public class FileComparisonAssistantAgentService extends AbstractAgentService {
    private static final Logger logger = Logger.getLogger(FileComparisonAssistantAgentService.class);
    @Override
    public AgentModel buildAgentModel() {
        return new AgentModel(AIConstant.PARAM_FILE_COMPARISON_CODE,
                "文件比对助手",
                "文件比对助手",
                ContextUtil.getContextPath() + AIConstant.PARAM_AI_DEFAULT_AI);
    }

    @Override
    public String processFunction(String function, User user, AtomicReference<StringBuilder> dataAccumulator) throws Exception {
        List<String> fileList = getFileList();

        if (fileList == null || fileList.size() < 2) {
            return "";
        }

        StringBuilder text = new StringBuilder();

        try {
            // 收集每个文件的 DocumentInfo（每个fileId对应一个文件）
            List<DocumentInfo> documentInfoList = new ArrayList<>();
            FormBuilder fb = FormBuilder.create(AIConstant.PARAM_AGENT_ATTACHMENT);
            for (String fileId : fileList) {
                try {
                    FormObject object = fb.getFormObject(fileId);
                    Column column = object.getColumn(AIConstant.PARAM_ATTACHMENT);
                    DocumentInfo documentInfo = column.loadDocument(true);
                    MultiDocumentInfo mulInfo = (MultiDocumentInfo) documentInfo;
                    List<DocEntry> entries = mulInfo.getEntries();
                    for (DocEntry entry : entries) {
                        documentInfoList.add(entry.getDocument());
                    }
                } catch (SQLException e) {
                    logger.error("获取文件失败, fileId: " + fileId, e);
                }
            }
            if (documentInfoList.size() < 2) {
                return "";
            }
            // 两两比对，生成比对链接
            List<FileDetail> fileDetailList = new ArrayList<>();
            for (int i = 0; i < documentInfoList.size() - 1; i++) {
                DocumentInfo leftFileIs = documentInfoList.get(i);
                DocumentInfo rightFileIs = documentInfoList.get(i + 1);
                String url = ApiPreviewService.getInstance().getCompareUrl(leftFileIs, rightFileIs);
                String title = leftFileIs.getFilename() + "和" + rightFileIs.getFilename() + "文件的差异";
                fileDetailList.add(new FileDetail(title, url));
            }
            // 逐条渲染比对结果
            text.append("<div class=\"livecloud-ai-template\">");
            String messageTpl = "<div style=\"width: 100%;margin-bottom: 8px;\">\n"
                    + "    <span style=\"width: 4px;height: 15px;border-radius: 2px;background: #1A87FA;display: inline-block;vertical-align: middle;margin-bottom: 3px;\">&nbsp;</span>\n"
                    + "    <span style=\"font-size: var(--font-size-third);color: var(--text-primary);\">${title}</span>\n"
                    + "    <a target=\"_blank\" href=\"${url}\" style=\"color: #1A87FA;float: right;text-align: right;text-decoration: none;font-size: var(--font-size-main);\">查看比对</a>\n"
                    + "</div>";

            for (FileDetail fileDetail : fileDetailList) {
                String entry = messageTpl
                        .replace("${title}", fileDetail.getTitle())
                        .replace("${url}", fileDetail.getUrl());
                text.append(entry);
            }
            text.append("</div>");
        } catch (Exception e) {
            return "";
        }
        return wrapWithHtmlTags(text.toString());
    }
}
