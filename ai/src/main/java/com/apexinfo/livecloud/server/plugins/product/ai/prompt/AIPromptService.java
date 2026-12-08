package com.apexinfo.livecloud.server.plugins.product.ai.prompt;

import com.apex.web.fragment.ConfigRegister;
import com.apex.web.fragment.SystemParamProvider;
import com.apexinfo.livecloud.server.core.fragment.ComponentConfiguration;
import com.apexinfo.livecloud.server.core.fragment.RegisterService;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIFactory;
import org.apache.log4j.Logger;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIPromptService
 * @date 2023/7/6 11:50
 * @Description: todo
 */
public class AIPromptService implements RegisterService {
    protected static final Logger logger = Logger.getLogger(AIPromptService.class);

    public AIPromptService() {
    }

    @Override
    public void register(ComponentConfiguration componentConfiguration, SystemParamProvider systemParamProvider, ConfigRegister configRegister) {
        AIFactory.getInstance().registerPrompt();
    }
}
