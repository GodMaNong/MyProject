package com.apexinfo.livecloud.server.plugins.product.ai.parse;

import com.apex.form.User;
import com.apexinfo.livecloud.server.plugins.product.ai.model.EventModel;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public interface ParseContext {
    /**
     * 处理 chunk，返回 Flux 支持发送多个事件
     * @param service 服务类名
     * @param messageId 消息ID
     * @param chunk 数据块
     * @param user 用户
     * @param dataAccumulator 数据累加器
     * @return Flux<ServerSentEvent<EventModel>> 事件流
     */
    Flux<ServerSentEvent<EventModel>> processChunk(String service, String messageId, String chunk
            , User user, AtomicReference<StringBuilder> dataAccumulator, EventModel eventModel, List<String> fileList);
}
