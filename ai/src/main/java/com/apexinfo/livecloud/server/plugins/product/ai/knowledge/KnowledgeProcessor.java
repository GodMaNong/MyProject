
package com.apexinfo.livecloud.server.plugins.product.ai.knowledge;

import com.apexinfo.livecloud.server.common.exporter.Response;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIControlService;
import com.apexinfo.livecloud.server.plugins.product.ai.knowledge.model.Knowledge;
import com.apexinfo.livecloud.server.plugins.product.ai.knowledge.model.KnowledgeConfig;
import com.apexinfo.livecloud.server.plugins.product.ai.knowledge.model.KnowledgeWrapper;
import com.apexinfo.livecloud.server.plugins.product.unify.api.UnifyApiEventProcessor;
import com.apexinfo.livecloud.server.plugins.product.unify.api.UnifyApiParamData;
import com.apexinfo.livecloud.server.plugins.product.unify.api.model.UnifyApiRequestBody;
import org.apache.log4j.Logger;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName KnowledgeProcessor
 * @date 2025/5/15 10:17
 * @Description: 智能体构建
 */
public class KnowledgeProcessor implements UnifyApiEventProcessor {
    private static final Logger logger = Logger.getLogger(KnowledgeProcessor.class);
    @Override
    public Response execute(UnifyApiParamData unifyApiParamData, UnifyApiRequestBody unifyApiRequestBody) {
        try {
            if (unifyApiParamData instanceof KnowledgeConfig) {
                KnowledgeConfig knowledgeConfig = (KnowledgeConfig) unifyApiParamData;
                List<Knowledge> knowledgeList = AIControlService.getInstance().buildKnowledge(knowledgeConfig);

                return Response.ofSuccess(new KnowledgeWrapper(knowledgeList));
            }
        } catch (Exception e) {
            logger.error("错误**" + e.getMessage());
        }
        return Response.ofFail("");
    }
}
