package com.apexinfo.livecloud.server.plugins.product.ai.server;

import com.apex.form.User;
import com.apexinfo.livecloud.server.plugins.product.ai.model.EventModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.MessageModel;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;

public interface AIProcessService {
    public Flux<ServerSentEvent<EventModel>> process(MessageModel messageModel, User user);
}
