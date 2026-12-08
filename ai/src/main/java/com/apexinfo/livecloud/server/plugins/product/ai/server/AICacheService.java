package com.apexinfo.livecloud.server.plugins.product.ai.server;

import com.apexinfo.livecloud.server.common.exporter.Response;
import com.apexinfo.livecloud.server.core.cache.CacheService;
import com.apexinfo.livecloud.server.core.event.listener.EventListenerManager;
import com.apexinfo.livecloud.server.core.livebos.LiveBOSBridgeManager;
import com.apexinfo.livecloud.server.core.livebos.object.ObjectServiceEvent;
import com.apexinfo.livecloud.server.plugins.product.ai.AIObjectService;

/**
 * @ClassName: 刷新AI向量缓存
 * @Description:
 * @Author owen
 * @Date 2022/6/16
 * @Version 1.0
 */
public class AICacheService extends CacheService {

    public AICacheService() {
    }

    @Override
    protected Response refresh() {
        AIFactory.getInstance().initAiConfigurations();

        EventListenerManager.getInstance().dispatchEventListener(
                ObjectServiceEvent.builder(AIObjectService.NAME)
                        .addService(AIObjectService.NAME)
        );
        LiveBOSBridgeManager.getInstance().getSystemObjectService().refreshLocalObject(new String[]{AIObjectService.NAME});
        return Response.ofSuccess(null);
    }
}

