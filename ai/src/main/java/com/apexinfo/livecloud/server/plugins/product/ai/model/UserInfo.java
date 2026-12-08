package com.apexinfo.livecloud.server.plugins.product.ai.model;

import com.apexinfo.livecloud.server.common.ContextUtil;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName UserInfo
 * @date 2025/2/27 15:37
 * @Description: todo
 */
public class UserInfo {
    private String id;
    private String name;
    private String userId;
    private String photoUrl;

    public UserInfo() {
    }


    public UserInfo(com.apexinfo.livecloud.server.common.UserInfo userInfo) {
        this.id = userInfo.getId();
        this.name = userInfo.getName();
        this.userId = userInfo.getUserId();
        this.photoUrl = ContextUtil.getContextPath() + "/Picture?" + userInfo.getPhotoCode();
//        this.photoUrl = PictureObject.encode(new PictureObject("tUser", "Photo", userInfo.getId(), 0));
//        this.photoUrl = userInfo.getPhotoUrl();
    }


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

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }
}
