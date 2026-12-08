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
 * @ClassName AIProcessorConfiguration
 * @date 2025/4/2 17:45
 * @Description: todo
 */
@XmlRootElement(name = Constant.CONFIGURATION_ELEMENT)
@XmlAccessorType(XmlAccessType.FIELD)
public class OperateConfiguration extends Configuration {
    @XmlAttribute
    private String operate;
    @XmlAttribute
    private String service;

    public OperateConfiguration() {
    }

    public String getOperate() {
        return operate;
    }

    public void setOperate(String operate) {
        this.operate = operate;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }
}
