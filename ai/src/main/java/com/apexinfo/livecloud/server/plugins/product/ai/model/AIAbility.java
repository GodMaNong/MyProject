package com.apexinfo.livecloud.server.plugins.product.ai.model;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIAbility
 * @date 2026/2/28 12:01
 * @Description: AI模型能力
 */
public class AIAbility {
    private boolean onlineSearch;//联网搜索
    private boolean uploadImage;//上传图片
    private boolean uploadVideo;//上传视频
    private boolean uploadVoice;//上传语音
    private boolean uploadDocument;//上传文档
    public boolean isOnlineSearch() {
        return onlineSearch;
    }

    public void setOnlineSearch(boolean onlineSearch) {
        this.onlineSearch = onlineSearch;
    }

    public boolean isUploadImage() {
        return uploadImage;
    }

    public void setUploadImage(boolean uploadImage) {
        this.uploadImage = uploadImage;
    }

    public boolean isUploadVideo() {
        return uploadVideo;
    }

    public void setUploadVideo(boolean uploadVideo) {
        this.uploadVideo = uploadVideo;
    }

    public boolean isUploadVoice() {
        return uploadVoice;
    }

    public void setUploadVoice(boolean uploadVoice) {
        this.uploadVoice = uploadVoice;
    }

    public boolean isUploadDocument() {
        return uploadDocument;
    }

    public void setUploadDocument(boolean uploadDocument) {
        this.uploadDocument = uploadDocument;
    }
}
