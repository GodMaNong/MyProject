package com.apexinfo.livecloud.server.plugins.product.ai.model.record;

import com.apexinfo.livecloud.server.common.annotation.Column;
import com.apexinfo.livecloud.server.common.annotation.Table;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName MeetRoom
 * @date 2025/3/11 18:57
 * @Description: todo
 */
@Table(value = "T_OA_MeetTime")
public class MeetRoomTime {
    @Column(value = "ID", hasDisplay = true)
    private String id;
    @Column(value = "FTime", hasDisplay = true)
    private String time;
    @Column(value = "FStatus", hasDisplay = true)
    private String status;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
