package com.apexinfo.livecloud.server.plugins.product.ai.model;

import com.apexinfo.livecloud.common.Constant;
import com.apexinfo.livecloud.common.configuration.Configuration;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIPromptConfiguration
 * @date 2025/3/1 11:50
 * @Description: todo
 */
@XmlRootElement(name = Constant.CONFIGURATION_ELEMENT)
@XmlAccessorType(XmlAccessType.FIELD)
public class AIPromptConfiguration extends Configuration {
    @XmlAttribute
    private String service;
    @XmlAttribute
    private String scope;
    public AIPromptConfiguration() {
    }
    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }
}
