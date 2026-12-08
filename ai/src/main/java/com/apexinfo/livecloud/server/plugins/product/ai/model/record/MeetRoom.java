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
@Table(value = "VX_OA_MeetRoom")
public class MeetRoom {
    @Column(value = "ID", hasDisplay = true)
    private String id;
    @Column(value = "FName", hasDisplay = true)
    private String name;
    @Column(value = "FDetailSite", hasDisplay = true)
    private String detailSite;
    @Column(value = "FSize", hasDisplay = true)
    private String size;
    @Column(value = "FSeatNum", hasDisplay = true)
    private String seatNum;
    @Column(value = "FMeetRoomDevice", hasDisplay = true)
    private String meetRoomDevice;
    @Column(value = "FManager", hasDisplay = true)
    private String manager;
    @Column(value = "FUse", hasDisplay = true)
    private String use;
    @Column(value = "FRemark", hasDisplay = true)
    private String remark;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDetailSite() {
        return detailSite;
    }

    public void setDetailSite(String detailSite) {
        this.detailSite = detailSite;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getSeatNum() {
        return seatNum;
    }

    public void setSeatNum(String seatNum) {
        this.seatNum = seatNum;
    }

    public String getMeetRoomDevice() {
        return meetRoomDevice;
    }

    public void setMeetRoomDevice(String meetRoomDevice) {
        this.meetRoomDevice = meetRoomDevice;
    }

    public String getManager() {
        return manager;
    }

    public void setManager(String manager) {
        this.manager = manager;
    }

    public String getUse() {
        return use;
    }

    public void setUse(String use) {
        this.use = use;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String buildMeetRoom() {
        return "会议室信息{" +
                "id:'" + id + '\'' +
                ", 会议室名称:'" + name + '\'' +
                ", 详细地点:'" + detailSite + '\'' +
                ", 会议室规格:'" + size + '\'' +
                ", 座位数:'" + seatNum + '\'' +
                ", 设备:'" + meetRoomDevice + '\'' +
                ", 会议室管理员:'" + manager + '\'' +
                ", 用途:'" + use + '\'' +
                ", 备注:'" + remark + '\'' +
                '}';

    }
}
