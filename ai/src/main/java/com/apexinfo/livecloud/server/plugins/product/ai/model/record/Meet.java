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
@Table(value = "VT_OA_Meet")
public class Meet {
    @Column(value = "ID", hasDisplay = true)
    private String id;
    @Column(value = "FSubject", hasDisplay = true)
    private String subject;
    @Column(value = "FMeetRoom", hasDisplay = true)
    private String meetRoom;
    @Column(value = "FStartDate", hasDisplay = true)
    private String startDate;
    @Column(value = "FStartTime", hasDisplay = true)
    private String startTime;
    @Column(value = "FEndTime", hasDisplay = true)
    private String endTime;
    @Column(value = "FContent", hasDisplay = true)
    private String content;
    @Column(value = "FUser_A")
    private String attendee;
    @Column(value = "FUser", hasDisplay = true)
    private String user;
    @Column(value = "FReserve", hasDisplay = true)
    private String reserve;
    @Column(value = "FDept", hasDisplay = true)
    private String dept;
    @Column(value = "FTel", hasDisplay = true)
    private String tel;
    @Column(value = "FShowStartTime", hasDisplay = true)
    private String showStartTime;
    @Column(value = "FShowEndTime", hasDisplay = true)
    private String showEndTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMeetRoom() {
        return meetRoom;
    }

    public void setMeetRoom(String meetRoom) {
        this.meetRoom = meetRoom;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getReserve() {
        return reserve;
    }

    public void setReserve(String reserve) {
        this.reserve = reserve;
    }

    public String getDept() {
        return dept;
    }

    public void setDept(String dept) {
        this.dept = dept;
    }

    public String getTel() {
        return tel;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    public String getShowStartTime() {
        return showStartTime;
    }

    public void setShowStartTime(String showStartTime) {
        this.showStartTime = showStartTime;
    }

    public String getShowEndTime() {
        return showEndTime;
    }

    public void setShowEndTime(String showEndTime) {
        this.showEndTime = showEndTime;
    }

    public String getAttendee() {
        return attendee;
    }

    public void setAttendee(String attendee) {
        this.attendee = attendee;
    }

    public String buildMeet() {
        return "会议主题：" + subject + "\n" +
                "会议室：" + meetRoom + "\n" +
                "开始日期：" + startDate + "\n" +
                "开始时间：" + showStartTime + "\n" +
                "结束时间：" + showEndTime + "\n" +
                "会议内容内容：" + content + "\n" +
//                "主持人：" + user_C + "\n" +
//                "纪要人：" + user_S + "\n" +
                "出席人员：" + attendee + "\n" +
                "参会人：" + user + "\n" +
                "备注：" + reserve + "\n" +
                "部门：" + dept + "\n" +
                "联系电话：" + tel ;
    }

}
