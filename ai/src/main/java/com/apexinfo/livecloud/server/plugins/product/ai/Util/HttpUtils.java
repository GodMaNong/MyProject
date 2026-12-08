package com.apexinfo.livecloud.server.plugins.product.ai.Util;

import com.apexinfo.livecloud.common.util.JsonObjectUtil;
import com.apexinfo.livecloud.common.util.Util;
import com.apexinfo.livecloud.server.common.HttpClientUtil;
import com.apexinfo.livecloud.server.common.HttpUrl;
import com.apexinfo.livecloud.server.common.exporter.Response;
import com.apexinfo.livecloud.server.core.param.ParamConfig;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import org.apache.log4j.Logger;
import org.springframework.util.MimeTypeUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName HttpUtils
 * @date 2025/2/17 17:12
 * @Description: todo
 */
public class HttpUtils {

    private static final Logger log = Logger.getLogger(HttpUtils.class);
    public static final char CHAR_QUESTION = '?';
    public static final char CHAR_AND = '&';
    public static final char CHAR_EQUALS = '=';
    private static HttpUtils instance = null;

    private static final Map<String, String> header = new HashMap<>();

    public static HttpUtils getInstance() {
        if (instance == null) {
            instance = new HttpUtils();
        }
        return instance;
    }

    static {
        header.put(HttpClientUtil.HEADER_CONTENT_TYPE, MimeTypeUtils.APPLICATION_JSON_VALUE);
    }

    public static String post(String url, String body, int timeout) {
        return post(url, body, null, timeout, false);
    }

    public static String post(String url, String body, Map<String, String> urlParams, int timeout) {
        return post(url, body, urlParams, timeout, false);
    }

    public static String post(String url, String body, Map<String, String> urlParams, int timeout, boolean ignoreSSL) {
        if (header == null) {
            header.put(HttpClientUtil.HEADER_CONTENT_TYPE, MimeTypeUtils.APPLICATION_JSON_VALUE);
//            header.put("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");

        }
        if (urlParams != null) {
            StringBuilder sb = new StringBuilder(url);
            // 如果有问号
            if (sb.indexOf(String.valueOf(CHAR_QUESTION)) != -1) {
                char ch = sb.charAt(sb.length());
                // 如果最后一个url是 xxx?那么参数[a=1&b=2]只要拼接即可, 无需操作
                // 如果最后一个是 & 也无需操作
                // 如果都不是 则加上&
                if (ch != CHAR_QUESTION && ch != CHAR_AND) {
                    sb.append(CHAR_AND);
                }
            } else {
                sb.append(CHAR_QUESTION);
            }
            // 构造参数 [a=1&b=2&]
            urlParams.forEach((k, v) -> {
                sb.append(k).append(CHAR_EQUALS).append(v).append(CHAR_AND);
            });
            // 移除最后一个&
            if (sb.charAt(sb.length()) == CHAR_AND) {
                sb.deleteCharAt(sb.length());
            }
            url = sb.toString();
        }
        return HttpClientUtil.postRemoteData(url, header, body, ignoreSSL, timeout);
    }
    /**
     * 查看es服务是否启用
     */
    public static Response callActive() {
        String serverUrl = buildServiceUrl() + AIConstant.PARAM_AI_API;
        String url = HttpUrl.build()
                .setUri(serverUrl)
                .toUrl();
        try {
            String response = HttpClientUtil.postRemoteData(url, header, null, false, 60000);
            Response resp = JsonObjectUtil.toObject(response, Response.class);
            return resp;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return Response.ofFail("服务器连接异常:" + e.getMessage());
        }
    }

    /**
     * 构建服务地址
     * @return
     */
    private static String buildServiceUrl(){
        String url = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_CONNECT_URL, "", String.class);
        if (Util.isEmpty(url)){
            return url;
        }
        return url + AIConstant.PARAM_AI_API;
    }

}
