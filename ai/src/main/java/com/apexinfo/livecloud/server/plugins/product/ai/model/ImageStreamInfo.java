package com.apexinfo.livecloud.server.plugins.product.ai.model;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName ImageStreamInfo
 * @date 2026/3/2 10:11
 * @Description: todo
 */
public class ImageStreamInfo {
    private ByteArrayInputStream inputStream; // 替换为ByteArrayInputStream
    private String fileName;
    private long fileSize;

    public ImageStreamInfo(ByteArrayInputStream inputStream, String fileName, long fileSize) {
        this.inputStream = inputStream;
        this.fileName = fileName;
        this.fileSize = fileSize;
    }

    // Getter
    public ByteArrayInputStream getInputStream() { return inputStream; }
    public String getFileName() { return fileName; }
    public long getFileSize() { return fileSize; }

    public void setInputStream(ByteArrayInputStream inputStream) {
        this.inputStream = inputStream;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    // 兼容方法：如果云端SDK必须要BufferedInputStream，提供转换方法
    public BufferedInputStream getBufferedInputStream() {
        BufferedInputStream bis = new BufferedInputStream(this.inputStream);
        bis.mark((int) this.fileSize); // 提前标记整个流长度
        return bis;
    }
}
