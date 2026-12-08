package com.apexinfo.livecloud.server.plugins.product.ai.model;

import com.apexinfo.livecloud.common.Constant;
import com.apexinfo.livecloud.common.configuration.Configuration;

import javax.xml.bind.annotation.*;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIConfiguration
 * @date 2025/4/6 11:50
 * @Description: AI控制配置注册类
 */
@XmlRootElement(name = Constant.CONFIGURATION_ELEMENT)
@XmlAccessorType(XmlAccessType.FIELD)
public class AIConfiguration extends Configuration {
    @XmlAttribute
    private String service;
    @XmlAttribute
    private String code;
    @XmlAttribute
    private String parse;
    @XmlAttribute
    private boolean chat;
    @XmlAttribute
    private String model;
    @XmlElement
    private PromptModel prompt;
    @XmlElement
    private RagModel rag;

    public AIConfiguration() {
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getParse() {
        return parse;
    }

    public void setParse(String parse) {
        this.parse = parse;
    }

    public boolean isChat() {
        return chat;
    }

    public void setChat(boolean chat) {
        this.chat = chat;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public PromptModel getPrompt() {
        return prompt;
    }

    public void setPrompt(PromptModel prompt) {
        this.prompt = prompt;
    }

    public RagModel getRag() {
        return rag;
    }

    public void setRag(RagModel rag) {
        this.rag = rag;
    }
}
