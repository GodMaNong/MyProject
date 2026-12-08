package com.apexinfo.livecloud.server.plugins.product.ai.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName ProcessConfiguration
 * @date 2023/7/6 11:57
 * @Description: todo
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class ProcessConfiguration {
    @XmlAttribute
    private String name;
    @XmlAttribute
    private String description;
    @XmlAttribute
    private String processor;
    public ProcessConfiguration() {
    }

    public ProcessConfiguration(String name, String description, String processor) {
        this.name = name;
        this.description = description;
        this.processor = processor;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public String getProcessor() {
        return processor;
    }
    public void setProcessor(String processor) {
        this.processor = processor;
    }
}
