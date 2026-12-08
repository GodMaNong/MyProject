package com.apexinfo.livecloud.server.plugins.product.livelihood.appeal.agent;

import com.apex.form.User;
import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.common.OpenLink;
import com.apexinfo.livecloud.server.common.OpenLinkBuilder;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.AbstractAgentService;
import com.apexinfo.livecloud.server.plugins.product.ai.model.AgentModel;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIDataService;
import com.apexinfo.livecloud.server.plugins.product.livelihood.appeal.mcp.service.McpAppealDataService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @ClassName: MonitorAgentService
 * @Description: TODO
 * @Author chr
 * @Date 2026/07/28 13:29
 * @Version 1.0
 */
public class MonitorAgentService extends AbstractAgentService {

    private static final Logger logger = Logger.getLogger(MonitorAgentService.class);

    public static final String AGENT_CODE = "LivelihoodAppealMonitor";

    public static final String AGENT_NAME = "livecloud.server.plugins.product.livelihood.appeal.monitor";

    public static final String AGENT_DESC = "livecloud.server.plugins.product.livelihood.appeal.monitor.description";


    @Override
    public AgentModel buildAgentModel() {
        return new AgentModel(AGENT_CODE, AGENT_NAME, AGENT_DESC, ContextUtil.getContextPath() + "/plug-in/livecloud/static/AI/picture/AI.png");
    }

    @Override
    public String processFunction(String s, User user, AtomicReference<StringBuilder> atomicReference) throws Exception {
        logger.info("明细头参数" + s);
        ObjectMapper mapper = new ObjectMapper();
        Map<String, String> map = null;
        try {
            map = mapper.readValue(s, new TypeReference<Map<String, String>>() {});
        } catch (JsonProcessingException e) {
            return "";
        }
        String title = map.get("title");
        String sql = map.get("sql");

        String url = AIDataService.getInstance().buildDataExportUrl(title, sql);
        String message =
                "<div style=\"display: flex; align-items: center; justify-content: space-between; "
                        + "width: 100%; padding: 8px 0; border-bottom: 1px solid #F0F2F5; box-sizing: border-box;\">\n"
                        + "  <div style=\"display: flex; align-items: center; flex: 1; min-width: 0; overflow: hidden;\">\n"
                        + "    <span style=\"display: inline-block; width: 4px; height: 16px; margin-right: 10px; "
                        + "border-radius: 2px; background: linear-gradient(180deg, #1A87FA 0%, #4DA8FF 100%);\"></span>\n"
                        + "    <span style=\"font-size: var(--font-size-third, 14px); color: var(--text-primary, #333); "
                        + "font-weight: 500; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;\" "
                        + "title=\"" + title + "\">"
                        + title + "</span>\n"
                        + "  </div>\n"
                        + "  <a onclick=\"livecloud.closeAI()\" href=\"" + url + "\" "
                        + "style=\"margin-left: 12px; color: #1A87FA; font-size: var(--font-size-main, 13px); "
                        + "text-decoration: none; flex-shrink: 0; transition: color 0.2s;\" "
                        + "onmouseover=\"this.style.color='#0E6FD8'\" "
                        + "onmouseout=\"this.style.color='#1A87FA'\">"
                        + "导出<i style=\"margin-left: 2px; font-style: normal; font-size: 12px;\">›</i></a>\n"
                        + "</div>";
        return wrapWithHtmlTags(message);
    }


}
