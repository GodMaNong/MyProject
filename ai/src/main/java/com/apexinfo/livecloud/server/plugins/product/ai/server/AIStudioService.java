package com.apexinfo.livecloud.server.plugins.product.ai.server;

import com.apexinfo.livecloud.server.core.Core;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.mapper.AIMapper;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.RoleModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.studio.AIAgent;
import org.apache.log4j.Logger;

import java.util.List;
import java.util.Objects;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIService
 * @date 2025/2/17 12:01
 * @Description: AI服务控制类
 */
public class AIStudioService extends AIService{
    private static final Logger logger = Logger.getLogger(AIStudioService.class);
    private static AIStudioService instance = null;
    protected AIMapper aiMapper;
    public static AIStudioService getInstance() {
        if (instance == null) {
            instance = new AIStudioService();
        }
        return instance;
    }
    protected AIStudioService() {
        super();
    }
    /**
     * 构建AI代理
     * @param code
     * @return
     */
    public AIAgent buildAIAgent(String code) throws Exception {
        List<RoleModel> roleModelList = AIFactory.getInstance().buildAgentModels(true);
        for (RoleModel roleModel : roleModelList){
            if (!Objects.equals(roleModel.getId(), code)){
                continue;
            }
            AIAgent aiAgent = new AIAgent();
            aiAgent.setCode(roleModel.getId());
            return aiAgent;
        }
        throw new Exception(Core.i18n().getValue(AIConstant.I18N_MESSAGE_INEFFECTIVE_AGENT));
    }
}