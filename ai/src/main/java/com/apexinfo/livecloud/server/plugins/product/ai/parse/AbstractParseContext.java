package com.apexinfo.livecloud.server.plugins.product.ai.parse;

import com.apex.form.User;
import com.apex.form.UserContext;
import com.apexinfo.livecloud.common.util.ObjectUtil;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.AbstractAgentService;
import com.apexinfo.livecloud.server.plugins.product.ai.model.EventModel;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AbstractParseContext
 * @date 2025/3/19 9:34
 * @Description: 解析上下文抽象类
 */
public abstract class AbstractParseContext implements ParseContext {
    /**
     * 构建函数 - 返回 Flux<ServerSentEvent> 支持发送多个进度事件（实时推送）
     * 进度消息通过 emitProgress 发送，type=2
     * 最终结果会加上 ===FUNCTION_END===，type=0
     * @param service 服务类名
     * @param messageId 消息ID
     * @param function 函数内容
     * @param user 用户
     * @param dataAccumulator 数据累加器
     * @return Flux<ServerSentEvent<EventModel>> 包含进度消息和最终结果
     */
    protected Flux<ServerSentEvent<EventModel>> buildFunction(String service, String messageId, String function
            , User user, List<String> fileList, AtomicReference<StringBuilder> dataAccumulator) {
        return Flux.push(sink -> {
            // 在主线程中捕获上下文
            UserContext parentContext = UserContext.getContext();
            HttpServletRequest parentRequest = parentContext.getRequest();
            
            Thread processThread = new Thread(() -> {
                try {
                    // 在新线程中恢复上下文
                    UserContext.getContext().setRequest(parentRequest);
                    UserContext.getContext().setUser(user);
                    
                    AbstractAgentService agentService = ObjectUtil.loadObject(service, AbstractAgentService.class);
                    agentService.setMessageId(messageId);
                    agentService.setFileList(fileList);
                    
                    // 创建进度消息 Sink
                    Sinks.Many<ServerSentEvent<EventModel>> eventSink = Sinks.many().unicast().onBackpressureBuffer();
                    agentService.setManySink(eventSink);
                    
                    // 订阅进度消息，直接推送到 sink（保留原始 type=2）
                    eventSink.asFlux()
                            .filter(event -> event.data() != null && !event.data().getText().isEmpty())
                            .subscribe(sink::next);
                    
                    // 执行 processFunction，进度消息通过 manySink 实时发送
                    String result = agentService.processFunction(function, user, dataAccumulator);
                    
                    // 发送最终结果（type=0，加上 ===FUNCTION_END===）
                    sink.next(createTextEvent(messageId, result + AIConstant.PARAM_FUNCTION_END));
                    sink.complete();
                    
                } catch (Exception e) {
                    sink.error(e);
                } finally {
                    // 清理新线程的上下文，避免内存泄漏
                    UserContext.removeContext();
                }
            }, "processFunction-" + messageId);
            processThread.start();
        });
    }

    /**
     * 创建文本事件
     * @param messageId 消息ID
     * @param text 文本内容
     * @return ServerSentEvent
     */
    protected ServerSentEvent<EventModel> createTextEvent(String messageId, String text) {
        return ServerSentEvent.<EventModel>builder()
                .data(new EventModel(messageId, text, 0))
                .build();
    }
}
