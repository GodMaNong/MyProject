package com.apexinfo.livecloud.server.plugins.product.ai.server;

import com.apex.web.fragment.ConfigRegister;
import com.apex.web.fragment.SystemParamProvider;
import com.apexinfo.livecloud.server.core.fragment.ComponentConfiguration;
import com.apexinfo.livecloud.server.core.fragment.RegisterService;
import org.apache.log4j.Logger;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIProcessRegisterService
 * @date 2025/4/2 17:34
 * @Description: todo
 */
public class AIProcessRegisterService implements RegisterService {
    protected static final Logger logger = Logger.getLogger(AIProcessRegisterService.class);

    public AIProcessRegisterService() {
    }
    @Override
    public void register(ComponentConfiguration componentConfiguration, SystemParamProvider systemParamProvider, ConfigRegister configRegister) {
        AIFactory.getInstance().registerProcess();
    }
}
