package com.apexinfo.livecloud.server.plugins.product.ai.agent;

import java.util.List;

public interface RagService {
    /**
     * 构建代理机器人模型
     * @return
     */
    public List<String> buildRag();
}
