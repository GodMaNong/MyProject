package com.apexinfo.livecloud.server.plugins.product.ai.server;

import com.apex.form.User;
import com.apexinfo.livecloud.common.util.JsonObjectUtil;
import com.apexinfo.livecloud.server.plugins.product.ai.model.EventModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.MessageModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.RequestBodyModel;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIChatService
 * @date 2025/6/12 11:55
 * @Description: AI聊天服务
 */
public class AIChatService extends AbstractAIProcessService{
    @Override
    public Flux<ServerSentEvent<EventModel>> process(MessageModel messageModel, User user) {
        try {
            RequestBodyModel requestBodyModel = JsonObjectUtil.toObject(JsonObjectUtil.mapper.writeValueAsString(messageModel.getData()), RequestBodyModel.class);
            return AIControlService.getInstance().chatAIControl(user, messageModel.getMessage(), messageModel.getMessageId()
                    , messageModel.getRoleId(), messageModel.getModel(), requestBodyModel, requestBodyModel.isEnableOnlineSearch());
        } catch (Exception e) {
            return Flux.error(e);
        }
    }
}
