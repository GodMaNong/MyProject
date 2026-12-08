package com.apexinfo.livecloud.server.plugins.product.ai.agent.service;

import com.apex.form.User;
import com.apexinfo.livecloud.common.util.JsonObjectUtil;
import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.Util.FunctionUtil;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.AbstractAgentService;
import com.apexinfo.livecloud.server.plugins.product.ai.model.AgentModel;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIDataService;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIDemoAgentService
 * @date 2026/3/11 11:46
 * @Description: todo
 */
public class AIDemoAgentService extends AbstractAgentService {
    private static final Logger logger = Logger.getLogger(AIDemoAgentService.class);
    @Override
    public AgentModel buildAgentModel() {
        return new AgentModel("AI_Demo",
                "AI测试",
                "AI测试",
                ContextUtil.getContextPath() + AIConstant.PARAM_AI_DEFAULT_AI);
    }

    @Override
    public String processFunction(String function, User user, AtomicReference<StringBuilder> dataAccumulator) throws Exception {
        String functionJson = FunctionUtil.removeSingleLineComments(function);
        Map<String, Object> highTechEnterprisesQuery = JsonObjectUtil.toObject(functionJson, HashMap.class);

        String name = highTechEnterprisesQuery.get("name").toString();
//        String data = highTechEnterprisesQuery.get("data").toString();
        String data = "select ID, FName, FCode,FMd5  from T_AI_AgentApp";

        String url = AIDataService.getInstance().buildDataExportUrl(name, data);


//        String url =  JsUtil.getInstance().generateObjectURI("VS_POC_TechnologyField", map, 1, null, null);
//        url = OpenLinkBuilder.build(url).setProperty(AIConstant.COLUMN_TITLE, "").setTarget(OpenLink.TARGET_DIALOG).toLinkFunction();
        String message =
                "<div style=\"display: flex; align-items: center; justify-content: space-between; "
                        + "width: 100%; padding: 8px 0; border-bottom: 1px solid #F0F2F5; box-sizing: border-box;\">\n"
                        + "  <div style=\"display: flex; align-items: center; flex: 1; min-width: 0; overflow: hidden;\">\n"
                        + "    <span style=\"display: inline-block; width: 4px; height: 16px; margin-right: 10px; "
                        + "border-radius: 2px; background: linear-gradient(180deg, #1A87FA 0%, #4DA8FF 100%);\"></span>\n"
                        + "    <span style=\"font-size: var(--font-size-third, 14px); color: var(--text-primary, #333); "
                        + "font-weight: 500; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;\" "
                        + "title=\"" + name + "\">"
                        + name + "</span>\n"
                        + "  </div>\n"
                        + "  <a onclick=\"" + url + "\" "
                        + "style=\"margin-left: 12px; color: #1A87FA; font-size: var(--font-size-main, 13px); "
                        + "text-decoration: none; flex-shrink: 0; transition: color 0.2s;\" "
                        + "onmouseover=\"this.style.color='#0E6FD8'\" "
                        + "onmouseout=\"this.style.color='#1A87FA'\">"
                        + "更多<i style=\"margin-left: 2px; font-style: normal; font-size: 12px;\">›</i></a>\n"
                        + "</div>";
        return wrapWithHtmlTags(message);
    }
}
