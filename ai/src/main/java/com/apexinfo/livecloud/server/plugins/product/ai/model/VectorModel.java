package com.apexinfo.livecloud.server.plugins.product.ai.model;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName VectorModel
 * @date 2025/3/11 23:20
 * @Description: todo
 */
public class VectorModel {
    private List<VectorQuantity> vectorQuantities;

    public List<VectorQuantity> getVectorQuantities() {
        return vectorQuantities;
    }

    public void setVectorQuantities(List<VectorQuantity> vectorQuantities) {
        this.vectorQuantities = vectorQuantities;
    }
}
