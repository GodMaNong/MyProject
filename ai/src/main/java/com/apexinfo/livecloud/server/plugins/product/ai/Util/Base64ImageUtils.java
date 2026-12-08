package com.apexinfo.livecloud.server.plugins.product.ai.Util;

import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.model.ImageStreamInfo;
import org.springframework.util.Base64Utils;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName Base64ImageUtils
 * @date 2026/2/28 10:44
 * @Description: todo
 */
public class Base64ImageUtils {
    // 定义图片文件后缀集合（小写）
    private static final Set<String> IMAGE_EXTENSIONS = new HashSet<>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "tiff", "svg", "ico"
    ));

    // 定义视频文件后缀集合（小写）
    private static final Set<String> VIDEO_EXTENSIONS = new HashSet<>(Arrays.asList(
            "mp4", "avi", "mov", "wmv", "flv", "mkv", "mpeg", "mpg", "rmvb", "webm"
    ));

    // 定义问答文件后缀集合（小写，可根据你的实际需求修改）
    private static final Set<String> QA_EXTENSIONS = new HashSet<>(Arrays.asList(
            "txt", "docx", "doc", "pdf", "xlsx", "xls", "xml"
    ));

    public static String inputStreamToBase64(InputStream inputStream, String filename) throws IOException {
        // 1. 基础校验
        if (inputStream == null) {
            throw new IllegalArgumentException("输入流不能为空");
        }
        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        // 2. 提取文件扩展名
        String fileExt = getFileExtension(filename);

        // 3. 校验并确定文件类型（现在返回精准类型：docx/pdf等）
        String mediaType = getMediaTypeByExt(fileExt);
        if (mediaType == null) {
            throw new IllegalArgumentException("不支持的文件类型：" + fileExt + "，仅支持图片/视频/文档类型");
        }

        // 4. 读取InputStream到字节数组
        byte[] fileBytes = readInputStreamToBytes(inputStream);

        // 5. 复用已有的标准MIME生成方法
        String standardMimeType = getStandardMimeType(fileExt);
        String base64Data = Base64Utils.encodeToString(fileBytes);

        // 最终返回标准Base64（包含精准MIME）
        return "data:" + standardMimeType + ";base64," + base64Data;
    }
    public static String buildBase64(String base64Data,String filename) throws IOException {
        // 1. 基础校验
        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        // 2. 提取文件扩展名
        String fileExt = getFileExtension(filename);

        // 3. 校验并确定文件类型（现在返回精准类型：docx/pdf等）
        String mediaType = getMediaTypeByExt(fileExt);
        if (mediaType == null) {
            throw new IllegalArgumentException("不支持的文件类型：" + fileExt + "，仅支持图片/视频/文档类型");
        }

//        // 4. 读取InputStream到字节数组
//        byte[] fileBytes = readInputStreamToBytes(inputStream);
//
//        // 5. 复用已有的标准MIME生成方法
        String standardMimeType = getStandardMimeType(fileExt);
//        String base64Data = Base64Utils.encodeToString(fileBytes);

        // 最终返回标准Base64（包含精准MIME）
        return "data:" + standardMimeType + ";base64," + base64Data;
    }
    /**
     * 新增：根据扩展名获取标准MIME类型（仅在生成Base64前缀时使用，不改动原有逻辑）
     */
    private static String getStandardMimeType(String fileExt) {
        // 图片类型（标准MIME）
        if (IMAGE_EXTENSIONS.contains(fileExt)) {
            switch (fileExt) {
                case "jpg":
                case "jpeg":
                    return "image/jpeg";
                case "png":
                    return "image/png";
                case "gif":
                    return "image/gif";
                case "bmp":
                    return "image/bmp";
                case "webp":
                    return "image/webp";
                case "tiff":
                    return "image/tiff";
                case "svg":
                    return "image/svg+xml";
                case "ico":
                    return "image/x-icon";
                default:
                    return "image/jpeg"; // 兜底
            }
        }
        // 视频类型（标准MIME）
        else if (VIDEO_EXTENSIONS.contains(fileExt)) {
            switch (fileExt) {
                case "mp4":
                    return "video/mp4";
                case "avi":
                    return "video/x-msvideo";
                case "mov":
                    return "video/quicktime";
                case "wmv":
                    return "video/x-ms-wmv";
                case "flv":
                    return "video/x-flv";
                case "mkv":
                    return "video/x-matroska";
                case "mpeg":
                case "mpg":
                    return "video/mpeg";
                case "rmvb":
                    return "application/vnd.rn-realmedia-vbr";
                case "webm":
                    return "video/webm";
                default:
                    return "video/mp4"; // 兜底
            }
        }
        // 文档类型（重点修复docx/xlsx等的标准MIME）
        else if (QA_EXTENSIONS.contains(fileExt)) {
            switch (fileExt) {
                case "txt":
                    return "text/plain";
                case "docx":
                    return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
                case "doc":
                    return "application/msword";
                case "pdf":
                    return "application/pdf";
                case "xlsx":
                    return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
                case "xls":
                    return "application/vnd.ms-excel";
                case "xml":
                    return "application/xml";
                default:
                    return "application/octet-stream"; // 兜底
            }
        } else {
            return "application/octet-stream"; // 未知类型兜底
        }
    }

    // 工具方法：读取InputStream到字节数组（核心改造点）
    private static byte[] readInputStreamToBytes(InputStream inputStream) throws IOException {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096]; // 4KB缓冲区，平衡性能和内存
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            return outputStream.toByteArray();
        } finally {
            // 关闭输入流，释放资源
            inputStream.close();
        }
    }
    /**
     * 根据扩展名确定媒体类型（image/video/application）
     * @param fileExt 小写扩展名
     * @return 媒体类型（image/video/application），未知类型返回null
     */
    public static String getMediaTypeByExt(String fileExt) {
        if (IMAGE_EXTENSIONS.contains(fileExt)) {
            return "image"; // 图片类型保持不变
        } else if (VIDEO_EXTENSIONS.contains(fileExt)) {
            return "video"; // 视频类型保持不变
        } else if (QA_EXTENSIONS.contains(fileExt)) {
            // 核心修复：返回具体的文档类型，而非统一的application
            switch (fileExt) {
                case "txt":
                    return "txt";
                case "docx":
                    return "docx";
                case "doc":
                    return "doc";
                case "pdf":
                    return "pdf";
                case "xlsx":
                    return "xlsx";
                case "xls":
                    return "xls";
                case "xml":
                    return "xml";
                default:
                    return fileExt; // 兜底返回扩展名本身
            }
        } else {
            return null; // 未知类型，过滤
        }
    }
    /**
     * 提取文件后缀名（复用优化版）
     * @param fileName 文件名（可带路径）
     * @return 小写后缀名（无后缀返回空字符串）
     */
    public static String getFileExtension(String fileName) {
        if (Objects.isNull(fileName) || fileName.isEmpty()) {
            return "";
        }
        // 处理路径分隔符，提取纯文件名
        int lastSeparatorIndex = Math.max(fileName.lastIndexOf('/'), fileName.lastIndexOf('\\'));
        String pureFileName = lastSeparatorIndex != -1 ? fileName.substring(lastSeparatorIndex + 1) : fileName;
        // 提取最后一个点后的后缀
        int lastDotIndex = pureFileName.lastIndexOf('.');
        if (lastDotIndex <= 0 || lastDotIndex == pureFileName.length() - 1) {
            return "";
        }
        return pureFileName.substring(lastDotIndex + 1).toLowerCase();
    }

    /**
     * 判断文件类型并返回对应标识
     * @param fileName 文件名（可带路径）
     * @return 1=图片，2=视频，3=问答文件，0=未识别
     */
    public static int getFileTypeFlag(String fileName) {
        // 提取文件后缀
        String extension = getFileExtension(fileName);
        if (extension.isEmpty()) {
            return AIConstant.TYPE_DEFAULT; // 无后缀，未识别
        }
        // 匹配文件类型
        if (IMAGE_EXTENSIONS.contains(extension)) {
            return AIConstant.TYPE_IMAGE; // 图片
        } else if (VIDEO_EXTENSIONS.contains(extension)) {
            return AIConstant.TYPE_VIDEO; // 视频
        } else if (QA_EXTENSIONS.contains(extension)) {
            return AIConstant.TYPE_DOC; // 问答文件
        } else {
            return AIConstant.TYPE_DEFAULT; // 未识别
        }
    }

//    /**
//     * MultipartFile 转完整Base64字符串（和localImageToBase64格式完全一致）
//     * @param file 前端上传的MultipartFile文件（图片）
//     * @return 完整Base64字符串（格式：data:image/xxx;base64,xxx）
//     * @throws IOException 文件读取失败时抛出
//     */
//    public static String multipartFileToBase64(MultipartFile file) throws IOException {
//        // 1. 校验文件是否为空
//        if (file.isEmpty()) {
//            throw new IllegalArgumentException("上传的图片文件不能为空");
//        }
//
//        // 2. 读取文件字节数组（和localImageToBase64的Files.readAllBytes逻辑一致）
//        byte[] imageBytes = file.getBytes();
//
//        // 3. 获取图片类型（从MultipartFile的ContentType提取，如image/png、image/jpeg）
//        String contentType = file.getContentType();
//        String imageType = "jpeg"; // 默认类型
//        if (contentType != null) {
//            // 提取ContentType中的后缀（如从image/png提取png）
//            imageType = contentType.replace("image/", "");
//            // 兼容jpg（ContentType是image/jpeg，但前端可能传jpg）
//            if ("jpg".equalsIgnoreCase(imageType)) {
//                imageType = "jpeg";
//            }
//        }
//
//        // 4. 编码为Base64字符串（不带前缀）
//        String base64Data = Base64Utils.encodeToString(imageBytes);
//
//        // 5. 拼接前缀（和localImageToBase64格式完全一致）
//        return "data:image/" + imageType + ";base64," + base64Data;
//    }

    /**
     * 本地图片文件转Base64（带前缀）
     * @param imagePath 图片路径（如：D:/test.png）
     * @return 完整Base64字符串
     */
    public static String localImageToBase64(String imagePath) throws IOException {
        // 读取本地图片文件流
        byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
        // 编码为Base64字符串（不带前缀）
        String base64Data = Base64Utils.encodeToString(imageBytes);
        // 拼接前缀（模型需要这个前缀识别图片类型）
        return base64Data;
    }
    /**
     * 将Base64图片字符串转换为BufferedInputStream
     * @param base64Full
     * @return
     */
    public static BufferedInputStream base64ToBufferedInputStream(String base64Full) {
        // 1. 校验Base64格式
        if (!base64Full.startsWith("data:image/")) {
            throw new IllegalArgumentException("无效的图片Base64格式，缺少data:image/前缀");
        }

        // 2. 拆分前缀和纯Base64数据
        String[] base64Parts = base64Full.split(",", 2);
        if (base64Parts.length < 2) {
            throw new IllegalArgumentException("无效的图片Base64格式，格式应为data:image/xxx;base64,xxx");
        }

        // 3. 解码Base64为字节数组
        byte[] imageBytes = Base64Utils.decodeFromString(base64Parts[1]);

        // 4. 字节数组 → 字节数组输入流 → 缓冲输入流（BufferedInputStream）
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(imageBytes);
        return new BufferedInputStream(byteArrayInputStream);
    }

    /**
     * 生成云端存储的图片文件名（避免重复）
     * @param base64Full 完整Base64字符串
     * @return 唯一文件名（如：chat-image-1234567890.png）
     */
    public static String generateCloudFileName(String base64Full) {
        // 提取图片格式（png/jpeg/jpg）
        String imageType = "jpg";
        if (base64Full.contains("image/png")) {
            imageType = "png";
        } else if (base64Full.contains("image/jpeg")) {
            imageType = "jpeg";
        }
        // 生成唯一文件名（会话ID + 时间戳 + UUID，避免重复）
        return "chat-image-" + System.currentTimeMillis() + "-" + UUID.randomUUID() + "." + imageType;
    }

    /**
     * 核心方法：Base64图片转BufferedInputStream + 获取文件名 + 文件大小
     * @param base64Full 前端传入的完整Base64字符串（带data:image/xxx;base64,前缀）
     * @param fileName 会话ID（用于生成关联文件名，可选）
     * @return ImageStreamInfo 包含输入流、文件名、文件大小
     * @throws IllegalArgumentException 格式错误时抛出
     */
    public static ImageStreamInfo getImageStreamInfo(String base64Full, String fileName) {

        // 1. 拆分前缀和纯Base64数据
        String[] base64Parts = base64Full.split(",", 2);
        if (base64Parts.length < 2) {
            throw new IllegalArgumentException("无效的Base64格式，格式应为data:image/xxx;base64,xxx");
        }

        // 3. 解码Base64为字节数组
        byte[] imageBytes = Base64Utils.decodeFromString(base64Parts[1]);
        long fileSize = imageBytes.length; // 文件大小（字节）

//        // 4. 生成文件名
//        String fileName = generateFileName(base64Full, conversationId);

        // 5. 核心修复：使用ByteArrayInputStream（原生支持reset，无mark问题）
        ByteArrayInputStream inputStream = new ByteArrayInputStream(imageBytes);
        // 可选：如果云端SDK必须要BufferedInputStream，就包装但提前标记
        // BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);
        // bufferedInputStream.mark(imageBytes.length); // 标记整个流长度

        // 6. 封装返回（注意：把InputStream类型改为ByteArrayInputStream）
        return new ImageStreamInfo(inputStream, fileName, fileSize);
    }

    /**
     * 生成带业务标识的唯一文件名
     * @param base64Full 完整Base64字符串（用于提取图片格式）
     * @param conversationId 会话ID（可选，用于关联聊天记录）
     * @return 唯一文件名（如：conv-123_1719876543210_8f9e7d6c.png）
     */
    private static String generateFileName(String base64Full, String conversationId) {
        // 提取图片格式（png/jpeg/jpg）
        String suffix = "jpg";
        if (base64Full.contains("image/png")) {
            suffix = "png";
        } else if (base64Full.contains("image/jpeg")) {
            suffix = "jpeg";
        }

        // 拼接文件名：会话ID（可选） + 时间戳 + UUID + 后缀
        StringBuilder fileName = new StringBuilder();
        if (conversationId != null && !conversationId.isEmpty()) {
            fileName.append("conv-").append(conversationId).append("_");
        }
        fileName.append(System.currentTimeMillis())
                .append("_")
                .append(UUID.randomUUID().toString().substring(0, 8)) // 缩短UUID长度
                .append(".").append(suffix);

        return fileName.toString();
    }


}
