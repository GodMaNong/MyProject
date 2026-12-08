package com.apexinfo.livecloud.server.plugins.product.ai;

import com.apex.livebos.ui.react.annotation.ReactComponentConfig;
import com.apexinfo.livecloud.server.core.fragment.ComponentConfig;
import com.apexinfo.livecloud.server.core.fragment.ComponentConfiguration;
import com.apexinfo.livecloud.server.core.fragment.ComponentService;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIComponentService
 * @date 2024/7/10 9:30
 * @Description: todo
 */
public class AIComponentService implements ComponentService<AIComponentConfig> {

    @ReactComponentConfig
    @Override
    public ComponentConfig getConfig(ComponentConfiguration configuration) {
        AIComponentConfig aiComponentConfig = new AIComponentConfig(configuration);
        return aiComponentConfig;
    }

    @Override
    public boolean isInitSql() {
        return false;
    }

    @Override
    public boolean execSql() {
        return false;
    }
}

 