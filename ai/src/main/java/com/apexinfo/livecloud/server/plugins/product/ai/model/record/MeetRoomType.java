package com.apexinfo.livecloud.server.plugins.product.ai.model.record;

import com.apexinfo.livecloud.server.common.annotation.Column;
import com.apexinfo.livecloud.server.common.annotation.Table;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName MeetRoomType
 * @date 2025/3/12 11:27
 * @Description: todo
 */
@Table(value = "VX_OA_MeetingRoomType")
public class MeetRoomType {
    @Column(value = "ID", hasDisplay = true)
    private String id;
    @Column(value = "FID", hasDisplay = true)
    private String fid;
    @Column(value = "Type", hasDisplay = true)
    private String type;
    @Column(value = "Name", hasDisplay = true)
    private String name;
    @Column(value = "FDNCode", hasDisplay = true)
    private String dnCode;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFid() {
        return fid;
    }

    public void setFid(String fid) {
        this.fid = fid;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDnCode() {
        return dnCode;
    }

    public void setDnCode(String dnCode) {
        this.dnCode = dnCode;
    }
}
