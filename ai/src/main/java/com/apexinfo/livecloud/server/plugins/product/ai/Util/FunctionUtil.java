package com.apexinfo.livecloud.server.plugins.product.ai.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName FunctionUtil
 * @date 2025/3/19 16:51
 * @Description: todo
 */
public class FunctionUtil {

    /**
     * 去除单行注释
     * @param input
     * @return
     * @throws Exception
     */
    public static String removeSingleLineComments(String input) {
        StringBuilder result = new StringBuilder();
        String[] lines = input.split("\n", -1);

        // URL 正则：匹配 http:// 或 https:// 开头的内容
        Pattern urlPattern = Pattern.compile("https?://[^\\s)]*");

        for (String line : lines) {
            // 先找到这一行里所有的 URL
            List<int[]> urlRanges = new ArrayList<>();
            Matcher matcher = urlPattern.matcher(line);
            while (matcher.find()) {
                urlRanges.add(new int[]{matcher.start(), matcher.end()});
            }

            // 找注释的位置
            int commentIndex = -1;
            int i = 0;
            while (i < line.length() - 1) {
                if (line.charAt(i) == '/' && line.charAt(i + 1) == '/') {
                    // 检查这个 // 是否在某个 URL 里面
                    boolean inUrl = false;
                    for (int[] range : urlRanges) {
                        if (i >= range[0] && i < range[1]) {
                            inUrl = true;
                            break;
                        }
                    }
                    if (!inUrl) {
                        commentIndex = i;
                        break;
                    }
                }
                i++;
            }

            // 截断
            if (commentIndex != -1) {
                line = line.substring(0, commentIndex).trim();
            }

            result.append(line).append("\n");
        }

        return result.toString().trim();
    }

    /**
     * 提取函数内容
     * @param input
     * @return
     */
    public static String extractFunctionContent(String input) {
        int startIndex = input.lastIndexOf("===FUNCTION_START===");
        int endIndex = input.lastIndexOf("===FUNCTION_END===");

        if (startIndex == -1 || endIndex == -1 || endIndex < startIndex) {
            return input;
        }

        startIndex += "===FUNCTION_START===".length();
        return input.substring(startIndex, endIndex).trim();
    }

    /**
     * 提取函数json内容
     * @param input
     * @return
     */
    public static String extractFunctionJsonContent(String input) {
        int startIndex = input.lastIndexOf("```json");
        int endIndex = input.lastIndexOf("```");
        if (startIndex != -1 && endIndex != -1 && endIndex >= startIndex) {
            startIndex += "```json".length();
            return input.substring(startIndex, endIndex).trim();
        } else {
            return "";
        }
    }

    /**
     *
     * @param startTime
     * @return
     */
    public static String buildStepTime(long startTime){
        long elapsed = System.currentTimeMillis() - startTime;
        String stepTime = elapsed >= 1000
                ? String.format("%.1fs", elapsed / 1000.0)
                : elapsed + "ms";
        return stepTime;
    }

}
