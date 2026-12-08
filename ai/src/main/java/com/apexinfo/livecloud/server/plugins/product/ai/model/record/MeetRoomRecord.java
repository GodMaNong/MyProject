package com.apexinfo.livecloud.server.plugins.product.ai.model.record;

import com.apexinfo.livecloud.server.common.annotation.Column;
import com.apexinfo.livecloud.server.common.annotation.Table;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName CountryRecord
 * @date 2024/6/6 17:03
 * @Description: todo
 */
@Table(value = "VF_OA_FreeMeetRoom")
public class MeetRoomRecord {
    @Column(value = "ID", hasDisplay = true)
    private String id;
    @Column(value = "FName", hasDisplay = true)
    private String name;
    @Column(value = "FMeetRoomType", hasDisplay = true)
    private String type;
    @Column(value = "FDetailSite", hasDisplay = true)
    private String detailSite;
    @Column(value = "FSize", hasDisplay = true)
    private String size;
    @Column(value = "FSeatNum", hasDisplay = true)
    private String seatNum;
    @Column(value = "FMeetRoomDevice", hasDisplay = true)
    private String meetRoomDevice;
    @Column(value = "FDept", hasDisplay = true)
    private String dept;
    @Column(value = "FManager", hasDisplay = true)
    private String manager;
    @Column(value = "FUse", hasDisplay = true)
    private String use;
    @Column(value = "remark", hasDisplay = true)
    private String FRemark;
    @Column(value = "FMeetRoomState", hasDisplay = true)
    private String meetRoomState;
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }


    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public String getDept() {
        return dept;
    }

    public void setDept(String dept) {
        this.dept = dept;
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

    public String getFRemark() {
        return FRemark;
    }

    public void setFRemark(String FRemark) {
        this.FRemark = FRemark;
    }

    public String getMeetRoomState() {
        return meetRoomState;
    }

    public void setMeetRoomState(String meetRoomState) {
        this.meetRoomState = meetRoomState;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
