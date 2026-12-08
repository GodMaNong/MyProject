package com.apexinfo.livecloud.server.plugins.product.ai.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName RagModel
 * @date 2025/4/7 11:09
 * @Description: todo
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class RagModel {
    private List<String> service;

    public List<String> getService() {
        return service;
    }

    public void setService(List<String> service) {
        this.service = service;
    }
}
