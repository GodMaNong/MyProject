package com.apexinfo.livecloud.server.plugins.product.ai.model;

import com.apexinfo.livecloud.common.Constant;
import com.apexinfo.livecloud.common.configuration.Configuration;

import javax.xml.bind.annotation.*;
import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIProcessorConfiguration
 * @date 2025/4/2 17:45
 * @Description: todo
 */
@XmlRootElement(name = Constant.CONFIGURATION_ELEMENT)
@XmlAccessorType(XmlAccessType.FIELD)
public class AIProcessorConfiguration extends Configuration {
    @XmlAttribute
    private String event;
    @XmlElement
    private List<ProcessConfiguration> processor;

    public AIProcessorConfiguration() {
    }

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public List<ProcessConfiguration> getProcessor() {
        return processor;
    }

    public void setProcessor(List<ProcessConfiguration> processor) {
        this.processor = processor;
    }
}
