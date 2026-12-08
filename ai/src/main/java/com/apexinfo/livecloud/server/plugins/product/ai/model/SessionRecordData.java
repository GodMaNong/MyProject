package com.apexinfo.livecloud.server.plugins.product.ai.model;

import com.apexinfo.livecloud.common.util.JsonObjectUtil;
import com.apexinfo.livecloud.common.util.Util;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName SessionRecord
 * @date 2025/2/17 15:23
 * @Description: 对话模型数据
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SessionRecordData {
    private String id;
    private String attachment;
    private String message;
    private int type; // 0：用户 1：AI
    private List<EventStepShowModel> step;

    public SessionRecordData() {
    }

    public SessionRecordData(String message, int type) {
        this.message = message;
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getAttachment() {
        return attachment;
    }

    public void setAttachment(String attachment) {
        this.attachment = attachment;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<EventStepShowModel> getStep() {
        return step;
    }
    public void buildStep(String data) {
        if (Util.isEmpty(data)){
            return;
        }
        List<EventStepShowModel> step = null;
        try {
            step = JsonObjectUtil.toObjects(data, EventStepShowModel.class);
            if (step == null || step.size() == 0){
                return;
            }
            this.step = step;
        } catch (Exception e) {

        }
    }
    public void setStep(List<EventStepShowModel> step) {
        this.step = step;
    }

}
