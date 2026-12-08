package com.apexinfo.livecloud.server.plugins.product.ai.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * ECharts图表渲染器，将ECharts配置渲染为PNG图片
 * 支持radar/bar/line/pie/heatmap等常见图表类型
 */
public class EChartsRenderer {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final int IMG_WIDTH = 640;
    private static final int IMG_HEIGHT = 480;

    // ECharts默认色板
    private static final Color[] COLORS = {
            new Color(84, 112, 198),
            new Color(145, 204, 117),
            new Color(250, 200, 88),
            new Color(238, 102, 102),
            new Color(115, 192, 222),
            new Color(59, 162, 114),
            new Color(252, 132, 82),
            new Color(154, 96, 180),
            new Color(234, 122, 204)
    };

    private static final Color GRID_COLOR = new Color(200, 200, 200);
    private static final Color TEXT_COLOR = new Color(51, 51, 51);
    private static final Color BG_COLOR = Color.WHITE;
    private static final int PADDING_TOP = 50;
    private static final int PADDING_BOTTOM = 40;
    private static final int PADDING_LEFT = 70;
    private static final int PADDING_RIGHT = 40;

    /**
     * 渲染plugin JSON为PNG字节数组
     * @param pluginJson plugin块的JSON字符串
     * @return PNG图片字节数组，非ai.echarts类型返回null
     */
    public static byte[] render(String pluginJson) throws IOException {
        JsonNode plugin = MAPPER.readTree(pluginJson);
        String name = plugin.has("name") ? plugin.get("name").asText() : "";

        if (!"ai.echarts".equals(name)) {
            return null;
        }

        JsonNode option = plugin.has("response") ? plugin.get("response") : plugin;
        String chartType = detectChartType(option);

        BufferedImage image;
        switch (chartType) {
            case "radar":
                image = renderRadarChart(option);
                break;
            case "bar":
                image = renderBarChart(option);
                break;
            case "line":
                image = renderLineChart(option);
                break;
            case "pie":
                image = renderPieChart(option);
                break;
            case "heatmap":
                image = renderHeatmapChart(option);
                break;
            default:
                return null;
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        return baos.toByteArray();
    }

    private static String detectChartType(JsonNode option) {
        if (option.has("series") && option.get("series").isArray() && option.get("series").size() > 0) {
            JsonNode firstSeries = option.get("series").get(0);
            if (firstSeries.has("type")) {
                return firstSeries.get("type").asText();
            }
        }
        return "unknown";
    }

    // ======================== 字体工具 ========================

    private static Font findChineseFont(int style, int size) {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        String[] available = ge.getAvailableFontFamilyNames();
        String[] preferred = {"Microsoft YaHei", "SimHei", "SimSun", "KaiTi", "FangSong", "STSong", "WenQuanYi Micro Hei"};
        for (String pref : preferred) {
            for (String avail : available) {
                if (avail.equals(pref)) {
                    return new Font(pref, style, size);
                }
            }
        }
        return new Font(Font.SANS_SERIF, style, size);
    }

    private static Graphics2D createGraphics(BufferedImage image) {
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2d;
    }

    /**
     * 解析颜色字符串，支持rgba/rgb/#hex格式
     */
    static Color parseColor(String colorStr, Color defaultColor, float alpha) {
        try {
            if (colorStr == null || colorStr.isEmpty()) {
                return new Color(defaultColor.getRed(), defaultColor.getGreen(), defaultColor.getBlue(), (int) (alpha * 255));
            }
            String trimmed = colorStr.trim();
            if (trimmed.startsWith("rgba(")) {
                String[] parts = trimmed.replace("rgba(", "").replace(")", "").split(",");
                int r = Integer.parseInt(parts[0].trim());
                int g = Integer.parseInt(parts[1].trim());
                int b = Integer.parseInt(parts[2].trim());
                float a = Float.parseFloat(parts[3].trim());
                return new Color(r, g, b, (int) (a * 255));
            } else if (trimmed.startsWith("rgb(")) {
                String[] parts = trimmed.replace("rgb(", "").replace(")", "").split(",");
                int r = Integer.parseInt(parts[0].trim());
                int g = Integer.parseInt(parts[1].trim());
                int b = Integer.parseInt(parts[2].trim());
                return new Color(r, g, b, (int) (alpha * 255));
            } else if (trimmed.startsWith("#")) {
                String hex = trimmed.substring(1);
                if (hex.length() == 3) {
                    hex = "" + hex.charAt(0) + hex.charAt(0) + hex.charAt(1) + hex.charAt(1) + hex.charAt(2) + hex.charAt(2);
                }
                int rgb = Integer.parseInt(hex, 16);
                return new Color((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, (int) (alpha * 255));
            }
        } catch (Exception e) {
            // 回退默认颜色
        }
        return new Color(defaultColor.getRed(), defaultColor.getGreen(), defaultColor.getBlue(), (int) (alpha * 255));
    }

    /**
     * 绘制图表标题
     */
    private static void drawTitle(Graphics2D g2d, JsonNode option) {
        if (!option.has("title")) return;
        JsonNode titleNode = option.get("title");
        String titleText = titleNode.has("text") ? titleNode.get("text").asText() : "";
        if (titleText.isEmpty()) return;

        Font titleFont = findChineseFont(Font.BOLD, 16);
        g2d.setFont(titleFont);
        g2d.setColor(TEXT_COLOR);
        FontMetrics fm = g2d.getFontMetrics();

        String align = titleNode.has("left") ? titleNode.get("left").asText() : "auto";
        float x;
        if ("center".equals(align)) {
            x = (IMG_WIDTH - fm.stringWidth(titleText)) / 2f;
        } else if ("right".equals(align)) {
            x = IMG_WIDTH - PADDING_RIGHT - fm.stringWidth(titleText);
        } else {
            x = PADDING_LEFT;
        }

        g2d.drawString(titleText, x, 28);
    }

    // ======================== 雷达图 ========================

    private static BufferedImage renderRadarChart(JsonNode option) {
        BufferedImage image = new BufferedImage(IMG_WIDTH, IMG_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = createGraphics(image);

        // 背景
        g2d.setColor(BG_COLOR);
        g2d.fillRect(0, 0, IMG_WIDTH, IMG_HEIGHT);

        drawTitle(g2d, option);

        JsonNode radar = option.get("radar");

        // 图表区域
        int centerX = IMG_WIDTH / 2;
        int centerY = (IMG_HEIGHT + PADDING_TOP - PADDING_BOTTOM) / 2;
        int radius = Math.min(IMG_WIDTH - PADDING_LEFT - PADDING_RIGHT, IMG_HEIGHT - PADDING_TOP - PADDING_BOTTOM) / 2 - 30;

        if (radar.has("center") && radar.get("center").isArray() && radar.get("center").size() == 2) {
            centerX = (int) (parsePercentOrPx(radar.get("center").get(0).asText(), IMG_WIDTH));
            centerY = (int) (parsePercentOrPx(radar.get("center").get(1).asText(), IMG_HEIGHT));
        }
        if (radar.has("radius")) {
            radius = (int) parsePercentOrPx(radar.get("radius").asText(), Math.min(IMG_WIDTH, IMG_HEIGHT));
            radius = radius / 2;
        }

        // 指标
        List<String> indicatorNames = new ArrayList<>();
        List<Double> indicatorMax = new ArrayList<>();
        JsonNode indicators = radar.get("indicator");
        for (JsonNode ind : indicators) {
            indicatorNames.add(ind.get("name").asText());
            indicatorMax.add(ind.has("max") ? ind.get("max").asDouble() : 100.0);
        }
        int n = indicatorNames.size();
        if (n < 3) {
            g2d.dispose();
            return image;
        }

        double angleStep = 2 * Math.PI / n;
        double startAngle = -Math.PI / 2;

        Font labelFont = findChineseFont(Font.PLAIN, 11);
        g2d.setFont(labelFont);
        FontMetrics labelFm = g2d.getFontMetrics();

        // 绘制网格（5层）
        g2d.setColor(GRID_COLOR);
        g2d.setStroke(new BasicStroke(0.5f));
        for (int level = 1; level <= 5; level++) {
            double r = radius * level / 5.0;
            Path2D polygon = new Path2D.Double();
            for (int i = 0; i < n; i++) {
                double angle = startAngle + i * angleStep;
                double x = centerX + r * Math.cos(angle);
                double y = centerY + r * Math.sin(angle);
                if (i == 0) polygon.moveTo(x, y);
                else polygon.lineTo(x, y);
            }
            polygon.closePath();
            g2d.draw(polygon);
        }

        // 绘制轴线
        for (int i = 0; i < n; i++) {
            double angle = startAngle + i * angleStep;
            double x = centerX + radius * Math.cos(angle);
            double y = centerY + radius * Math.sin(angle);
            g2d.draw(new Line2D.Double(centerX, centerY, x, y));
        }

        // 绘制标签
        g2d.setColor(TEXT_COLOR);
        for (int i = 0; i < n; i++) {
            double angle = startAngle + i * angleStep;
            double labelR = radius + 15;
            double x = centerX + labelR * Math.cos(angle);
            double y = centerY + labelR * Math.sin(angle);
            String label = indicatorNames.get(i);
            int strWidth = labelFm.stringWidth(label);

            if (Math.abs(Math.cos(angle)) < 0.1) {
                x -= strWidth / 2.0;
            } else if (Math.cos(angle) < 0) {
                x -= strWidth;
            }

            if (Math.sin(angle) > 0.3) {
                y += labelFm.getAscent();
            } else if (Math.sin(angle) < -0.3) {
                y -= labelFm.getDescent();
            } else {
                y += labelFm.getAscent() / 2.0;
            }

            g2d.drawString(label, (float) x, (float) y);
        }

        // 绘制系列数据
        JsonNode series = option.get("series");
        for (int s = 0; s < series.size(); s++) {
            JsonNode sNode = series.get(s);
            if (!"radar".equals(sNode.get("type").asText())) continue;

            Color seriesColor = COLORS[s % COLORS.length];
            JsonNode dataArr = sNode.get("data");
            for (int d = 0; d < dataArr.size(); d++) {
                JsonNode dataItem = dataArr.get(d);
                JsonNode values = dataItem.get("value");

                Color fillColor = seriesColor;
                Color lineColor = seriesColor;
                if (dataItem.has("areaStyle") && dataItem.get("areaStyle").has("color")) {
                    fillColor = parseColor(dataItem.get("areaStyle").get("color").asText(), seriesColor, 0.3f);
                } else {
                    fillColor = new Color(seriesColor.getRed(), seriesColor.getGreen(), seriesColor.getBlue(), 77);
                }
                if (dataItem.has("lineStyle") && dataItem.get("lineStyle").has("color")) {
                    lineColor = parseColor(dataItem.get("lineStyle").get("color").asText(), seriesColor, 1.0f);
                } else {
                    lineColor = seriesColor;
                }

                // 绘制填充多边形
                Path2D dataPolygon = new Path2D.Double();
                for (int i = 0; i < Math.min(values.size(), n); i++) {
                    double val = values.get(i).asDouble();
                    double max = indicatorMax.get(i);
                    double r = radius * Math.min(val / max, 1.0);
                    double angle = startAngle + i * angleStep;
                    double x = centerX + r * Math.cos(angle);
                    double y = centerY + r * Math.sin(angle);
                    if (i == 0) dataPolygon.moveTo(x, y);
                    else dataPolygon.lineTo(x, y);
                }
                dataPolygon.closePath();

                g2d.setColor(fillColor);
                g2d.fill(dataPolygon);

                g2d.setColor(lineColor);
                g2d.setStroke(new BasicStroke(2.0f));
                g2d.draw(dataPolygon);

                // 绘制数据点
                Color itemColor = seriesColor;
                if (dataItem.has("itemStyle") && dataItem.get("itemStyle").has("color")) {
                    itemColor = parseColor(dataItem.get("itemStyle").get("color").asText(), seriesColor, 1.0f);
                }
                g2d.setColor(itemColor);
                for (int i = 0; i < Math.min(values.size(), n); i++) {
                    double val = values.get(i).asDouble();
                    double max = indicatorMax.get(i);
                    double r = radius * Math.min(val / max, 1.0);
                    double angle = startAngle + i * angleStep;
                    double x = centerX + r * Math.cos(angle);
                    double y = centerY + r * Math.sin(angle);
                    g2d.fill(new Ellipse2D.Double(x - 3.5, y - 3.5, 7, 7));
                    g2d.setColor(Color.WHITE);
                    g2d.fill(new Ellipse2D.Double(x - 2, y - 2, 4, 4));
                    g2d.setColor(itemColor);
                }
            }
        }

        g2d.dispose();
        return image;
    }

    // ======================== 柱状图 ========================

    private static BufferedImage renderBarChart(JsonNode option) {
        BufferedImage image = new BufferedImage(IMG_WIDTH, IMG_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = createGraphics(image);

        g2d.setColor(BG_COLOR);
        g2d.fillRect(0, 0, IMG_WIDTH, IMG_HEIGHT);

        drawTitle(g2d, option);

        // 提取分类数据
        List<String> categories = new ArrayList<>();
        if (option.has("xAxis") && option.get("xAxis").has("data")) {
            for (JsonNode cat : option.get("xAxis").get("data")) {
                categories.add(cat.asText());
            }
        }

        int catCount = categories.size();
        if (catCount == 0) {
            g2d.dispose();
            return image;
        }

        // 图表区域
        int chartLeft = PADDING_LEFT;
        int chartTop = PADDING_TOP;
        int chartWidth = IMG_WIDTH - PADDING_LEFT - PADDING_RIGHT;
        int chartHeight = IMG_HEIGHT - PADDING_TOP - PADDING_BOTTOM;

        // 计算Y轴范围
        double yMax = 0;
        JsonNode series = option.get("series");
        for (JsonNode s : series) {
            if (!"bar".equals(s.get("type").asText())) continue;
            JsonNode data = s.get("data");
            for (JsonNode v : data) {
                yMax = Math.max(yMax, Math.abs(v.asDouble()));
            }
        }
        yMax = niceMax(yMax);

        // 绘制Y轴网格线
        Font labelFont = findChineseFont(Font.PLAIN, 10);
        g2d.setFont(labelFont);
        FontMetrics labelFm = g2d.getFontMetrics();
        g2d.setColor(GRID_COLOR);
        g2d.setStroke(new BasicStroke(0.5f));

        int yTickCount = 5;
        for (int i = 0; i <= yTickCount; i++) {
            double val = yMax * i / yTickCount;
            int y = (int) (chartTop + chartHeight - (val / yMax) * chartHeight);
            g2d.draw(new Line2D.Double(chartLeft, y, chartLeft + chartWidth, y));
            String label = String.valueOf((int) val);
            g2d.setColor(TEXT_COLOR);
            g2d.drawString(label, chartLeft - labelFm.stringWidth(label) - 5, y + labelFm.getAscent() / 2f);
            g2d.setColor(GRID_COLOR);
        }

        // 绘制X轴标签
        g2d.setColor(TEXT_COLOR);
        double barGroupWidth = (double) chartWidth / catCount;
        for (int i = 0; i < catCount; i++) {
            double x = chartLeft + barGroupWidth * i + barGroupWidth / 2;
            String label = categories.get(i);
            int strWidth = labelFm.stringWidth(label);
            g2d.drawString(label, (float) (x - strWidth / 2.0), chartTop + chartHeight + labelFm.getAscent() + 5);
        }

        // 绘制柱体
        int barSeriesCount = 0;
        for (JsonNode s : series) {
            if ("bar".equals(s.get("type").asText())) barSeriesCount++;
        }
        int sIdx = 0;
        for (JsonNode s : series) {
            if (!"bar".equals(s.get("type").asText())) continue;
            Color seriesColor = COLORS[sIdx % COLORS.length];
            JsonNode data = s.get("data");

            double barWidth = barGroupWidth * 0.6 / Math.max(barSeriesCount, 1);
            double barOffset = (barGroupWidth - barWidth * barSeriesCount) / 2;

            for (int i = 0; i < Math.min(data.size(), catCount); i++) {
                double val = data.get(i).asDouble();
                double barH = (val / yMax) * chartHeight;
                double x = chartLeft + barGroupWidth * i + barOffset + barWidth * sIdx;
                double y = chartTop + chartHeight - barH;

                g2d.setColor(seriesColor);
                g2d.fill(new RoundRectangle2D.Double(x, y, barWidth, barH, 2, 2));

                // 显示数值
                g2d.setColor(TEXT_COLOR);
                Font valFont = findChineseFont(Font.PLAIN, 9);
                g2d.setFont(valFont);
                String valStr = String.valueOf((int) val);
                g2d.drawString(valStr, (float) (x + barWidth / 2 - g2d.getFontMetrics().stringWidth(valStr) / 2.0), (float) (y - 3));
            }
            sIdx++;
        }

        g2d.dispose();
        return image;
    }

    // ======================== 折线图 ========================

    private static BufferedImage renderLineChart(JsonNode option) {
        BufferedImage image = new BufferedImage(IMG_WIDTH, IMG_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = createGraphics(image);

        g2d.setColor(BG_COLOR);
        g2d.fillRect(0, 0, IMG_WIDTH, IMG_HEIGHT);

        drawTitle(g2d, option);

        List<String> categories = new ArrayList<>();
        if (option.has("xAxis") && option.get("xAxis").has("data")) {
            for (JsonNode cat : option.get("xAxis").get("data")) {
                categories.add(cat.asText());
            }
        }

        int catCount = categories.size();
        if (catCount == 0) {
            g2d.dispose();
            return image;
        }

        int chartLeft = PADDING_LEFT;
        int chartTop = PADDING_TOP;
        int chartWidth = IMG_WIDTH - PADDING_LEFT - PADDING_RIGHT;
        int chartHeight = IMG_HEIGHT - PADDING_TOP - PADDING_BOTTOM;

        // Y轴范围
        double yMax = 0;
        JsonNode series = option.get("series");
        for (JsonNode s : series) {
            if (!"line".equals(s.get("type").asText())) continue;
            JsonNode data = s.get("data");
            for (JsonNode v : data) {
                yMax = Math.max(yMax, Math.abs(v.asDouble()));
            }
        }
        yMax = niceMax(yMax);

        // 网格线
        Font labelFont = findChineseFont(Font.PLAIN, 10);
        g2d.setFont(labelFont);
        FontMetrics labelFm = g2d.getFontMetrics();
        g2d.setColor(GRID_COLOR);
        g2d.setStroke(new BasicStroke(0.5f));

        int yTickCount = 5;
        for (int i = 0; i <= yTickCount; i++) {
            double val = yMax * i / yTickCount;
            int y = (int) (chartTop + chartHeight - (val / yMax) * chartHeight);
            g2d.draw(new Line2D.Double(chartLeft, y, chartLeft + chartWidth, y));
            g2d.setColor(TEXT_COLOR);
            String label = String.valueOf((int) val);
            g2d.drawString(label, chartLeft - labelFm.stringWidth(label) - 5, y + labelFm.getAscent() / 2f);
            g2d.setColor(GRID_COLOR);
        }

        // X轴标签
        g2d.setColor(TEXT_COLOR);
        double stepWidth = (double) chartWidth / (catCount - 1);
        for (int i = 0; i < catCount; i++) {
            double x = chartLeft + stepWidth * i;
            String label = categories.get(i);
            int strWidth = labelFm.stringWidth(label);
            g2d.drawString(label, (float) (x - strWidth / 2.0), chartTop + chartHeight + labelFm.getAscent() + 5);
        }

        // 绘制折线
        int sIdx = 0;
        for (JsonNode s : series) {
            if (!"line".equals(s.get("type").asText())) continue;
            Color seriesColor = COLORS[sIdx % COLORS.length];
            JsonNode data = s.get("data");

            Path2D path = new Path2D.Double();
            List<Point2D> points = new ArrayList<>();
            for (int i = 0; i < Math.min(data.size(), catCount); i++) {
                double val = data.get(i).asDouble();
                double x = chartLeft + stepWidth * i;
                double y = chartTop + chartHeight - (val / yMax) * chartHeight;
                points.add(new Point2D.Double(x, y));
                if (i == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }

            // 填充区域
            if (points.size() > 1) {
                Path2D areaPath = (Path2D) path.clone();
                areaPath.lineTo(points.get(points.size() - 1).getX(), chartTop + chartHeight);
                areaPath.lineTo(points.get(0).getX(), chartTop + chartHeight);
                areaPath.closePath();
                g2d.setColor(new Color(seriesColor.getRed(), seriesColor.getGreen(), seriesColor.getBlue(), 40));
                g2d.fill(areaPath);
            }

            // 画线
            g2d.setColor(seriesColor);
            g2d.setStroke(new BasicStroke(2.0f));
            g2d.draw(path);

            // 画点
            for (Point2D p : points) {
                g2d.fill(new Ellipse2D.Double(p.getX() - 3.5, p.getY() - 3.5, 7, 7));
                g2d.setColor(Color.WHITE);
                g2d.fill(new Ellipse2D.Double(p.getX() - 2, p.getY() - 2, 4, 4));
                g2d.setColor(seriesColor);
            }
            sIdx++;
        }

        g2d.dispose();
        return image;
    }

    // ======================== 饼图 ========================

    private static BufferedImage renderPieChart(JsonNode option) {
        BufferedImage image = new BufferedImage(IMG_WIDTH, IMG_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = createGraphics(image);

        g2d.setColor(BG_COLOR);
        g2d.fillRect(0, 0, IMG_WIDTH, IMG_HEIGHT);

        drawTitle(g2d, option);

        int centerX = IMG_WIDTH / 2;
        int centerY = (IMG_HEIGHT + PADDING_TOP - PADDING_BOTTOM) / 2;
        int radius = Math.min(IMG_WIDTH - PADDING_LEFT - PADDING_RIGHT, IMG_HEIGHT - PADDING_TOP - PADDING_BOTTOM) / 2 - 20;

        JsonNode series = option.get("series");
        for (int s = 0; s < series.size(); s++) {
            JsonNode sNode = series.get(s);
            if (!"pie".equals(sNode.get("type").asText())) continue;

            JsonNode data = sNode.get("data");
            double total = 0;
            for (JsonNode item : data) {
                total += item.get("value").asDouble();
            }

            if (total == 0) continue;

            Font labelFont = findChineseFont(Font.PLAIN, 11);
            g2d.setFont(labelFont);
            FontMetrics labelFm = g2d.getFontMetrics();

            double startAngle = -90;
            for (int i = 0; i < data.size(); i++) {
                JsonNode item = data.get(i);
                double val = item.get("value").asDouble();
                double extent = val / total * 360;

                Color sliceColor = COLORS[i % COLORS.length];
                if (item.has("itemStyle") && item.get("itemStyle").has("color")) {
                    sliceColor = parseColor(item.get("itemStyle").get("color").asText(), sliceColor, 1.0f);
                }

                g2d.setColor(sliceColor);
                Arc2D arc = new Arc2D.Double(centerX - radius, centerY - radius, radius * 2, radius * 2, startAngle, extent, Arc2D.PIE);
                g2d.fill(arc);
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.draw(arc);

                // 标签
                double midAngle = Math.toRadians(startAngle + extent / 2);
                String name = item.has("name") ? item.get("name").asText() : "";
                double pct = val / total * 100;
                String label = name + " " + String.format("%.1f", pct) + "%";
                double labelR = radius + 25;
                double lx = centerX + labelR * Math.cos(midAngle);
                double ly = centerY + labelR * Math.sin(midAngle);
                int strWidth = labelFm.stringWidth(label);

                if (Math.cos(midAngle) < -0.1) {
                    lx -= strWidth;
                } else if (Math.abs(Math.cos(midAngle)) <= 0.1) {
                    lx -= strWidth / 2.0;
                }

                if (Math.sin(midAngle) < -0.3) {
                    ly -= labelFm.getDescent();
                } else {
                    ly += labelFm.getAscent() / 2.0;
                }

                g2d.setColor(TEXT_COLOR);
                g2d.drawString(label, (float) lx, (float) ly);

                startAngle += extent;
            }
        }

        g2d.dispose();
        return image;
    }

    // ======================== 热力图 ========================

    private static BufferedImage renderHeatmapChart(JsonNode option) {
        // 热力图需要更大的画布来容纳矩阵和标签
        int imgW = 750;
        int imgH = 520;
        BufferedImage image = new BufferedImage(imgW, imgH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = createGraphics(image);

        g2d.setColor(BG_COLOR);
        g2d.fillRect(0, 0, imgW, imgH);

        drawTitle(g2d, option);

        // 提取X轴分类
        List<String> xCategories = new ArrayList<>();
        if (option.has("xAxis")) {
            JsonNode xAxis = option.get("xAxis");
            if (xAxis.isArray() && xAxis.size() > 0) xAxis = xAxis.get(0);
            if (xAxis.has("data")) {
                for (JsonNode cat : xAxis.get("data")) {
                    xCategories.add(cat.asText());
                }
            }
        }

        // 提取Y轴分类
        List<String> yCategories = new ArrayList<>();
        if (option.has("yAxis")) {
            JsonNode yAxis = option.get("yAxis");
            if (yAxis.isArray() && yAxis.size() > 0) yAxis = yAxis.get(0);
            if (yAxis.has("data")) {
                for (JsonNode cat : yAxis.get("data")) {
                    yCategories.add(cat.asText());
                }
            }
        }

        int xCount = xCategories.size();
        int yCount = yCategories.size();
        if (xCount == 0 || yCount == 0) {
            g2d.dispose();
            return image;
        }

        // 图表区域（需要更多左边距放Y轴标签）
        int chartLeft = 140;
        int chartTop = 55;
        int chartRight = 50;
        int chartBottom = 70;
        int chartWidth = imgW - chartLeft - chartRight;
        int chartHeight = imgH - chartTop - chartBottom;

        // 计算单元格大小
        double cellW = (double) chartWidth / xCount;
        double cellH = (double) chartHeight / yCount;

        // 解析visualMap颜色范围
        Color colorLow = new Color(80, 163, 186);    // #50a3ba
        Color colorMid = new Color(234, 199, 54);     // #eac736
        Color colorHigh = new Color(217, 78, 93);     // #d94e5d
        double vMin = 0;
        double vMax = 10;

        if (option.has("visualMap")) {
            JsonNode vm = option.get("visualMap");
            if (vm.isArray() && vm.size() > 0) vm = vm.get(0);
            if (vm.has("min")) vMin = vm.get("min").asDouble();
            if (vm.has("max")) vMax = vm.get("max").asDouble();
            if (vm.has("inRange") && vm.get("inRange").has("color")) {
                JsonNode colors = vm.get("inRange").get("color");
                if (colors.isArray() && colors.size() >= 2) {
                    colorLow = parseColor(colors.get(0).asText(), colorLow, 1.0f);
                    colorHigh = parseColor(colors.get(colors.size() - 1).asText(), colorHigh, 1.0f);
                    if (colors.size() >= 3) {
                        colorMid = parseColor(colors.get(colors.size() / 2).asText(), colorMid, 1.0f);
                    }
                }
            }
        }

        // 从series数据中计算实际最大值（如果visualMap未指定max）
        JsonNode series = option.get("series");
        for (JsonNode s : series) {
            if (!"heatmap".equals(s.get("type").asText())) continue;
            JsonNode data = s.get("data");
            for (JsonNode item : data) {
                if (item.isArray() && item.size() >= 3) {
                    double val = item.get(2).asDouble();
                    if (val > vMax) vMax = val;
                }
            }
        }
        if (vMax <= vMin) vMax = vMin + 1;

        // 绘制X轴标签
        Font labelFont = findChineseFont(Font.PLAIN, 10);
        g2d.setFont(labelFont);
        FontMetrics labelFm = g2d.getFontMetrics();
        g2d.setColor(TEXT_COLOR);
        for (int i = 0; i < xCount; i++) {
            String label = xCategories.get(i);
            // 旋转绘制X轴标签，避免文字重叠
            double x = chartLeft + cellW * i + cellW / 2;
            double y = chartTop + chartHeight + 8;
            java.awt.geom.AffineTransform oldTransform = g2d.getTransform();
            g2d.rotate(Math.toRadians(-30), x, y);
            int strW = labelFm.stringWidth(label);
            g2d.drawString(label, (float) (x - strW / 2.0), (float) y);
            g2d.setTransform(oldTransform);
        }

        // 绘制Y轴标签
        for (int j = 0; j < yCount; j++) {
            String label = yCategories.get(j);
            int strW = labelFm.stringWidth(label);
            float x = chartLeft - 8;
            float y = (float) (chartTop + cellH * j + cellH / 2 + labelFm.getAscent() / 2.0);
            g2d.drawString(label, x - strW, y);
        }

        // 绘制网格边框
        g2d.setColor(new Color(220, 220, 220));
        g2d.setStroke(new BasicStroke(0.5f));
        for (int i = 0; i <= xCount; i++) {
            int x = (int) (chartLeft + cellW * i);
            g2d.draw(new Line2D.Double(x, chartTop, x, chartTop + chartHeight));
        }
        for (int j = 0; j <= yCount; j++) {
            int y = (int) (chartTop + cellH * j);
            g2d.draw(new Line2D.Double(chartLeft, y, chartLeft + chartWidth, y));
        }

        // 绘制热力图单元格
        Font valFont = findChineseFont(Font.PLAIN, 9);
        for (JsonNode s : series) {
            if (!"heatmap".equals(s.get("type").asText())) continue;
            JsonNode data = s.get("data");
            for (JsonNode item : data) {
                if (!item.isArray() || item.size() < 3) continue;
                int xi = item.get(0).asInt();
                int yi = item.get(1).asInt();
                double val = item.get(2).asDouble();

                if (xi < 0 || xi >= xCount || yi < 0 || yi >= yCount) continue;

                // 计算颜色
                double ratio = (val - vMin) / (vMax - vMin);
                ratio = Math.max(0, Math.min(1, ratio));
                Color cellColor = interpolateHeatColor(ratio, colorLow, colorMid, colorHigh);

                double x = chartLeft + cellW * xi;
                double y = chartTop + cellH * yi;

                // 填充单元格
                g2d.setColor(cellColor);
                g2d.fill(new RoundRectangle2D.Double(x + 1, y + 1, cellW - 2, cellH - 2, 3, 3));

                // 绘制数值文本
                g2d.setColor(getContrastTextColor(cellColor));
                g2d.setFont(valFont);
                String valStr = val == (int) val ? String.valueOf((int) val) : String.format("%.1f", val);
                int valW = g2d.getFontMetrics().stringWidth(valStr);
                g2d.drawString(valStr, (float) (x + cellW / 2 - valW / 2.0),
                        (float) (y + cellH / 2 + g2d.getFontMetrics().getAscent() / 2.0));
            }
        }

        // 绘制图例（visualMap色带）
        drawHeatmapLegend(g2d, chartLeft, chartTop + chartHeight + 40, chartWidth, 12,
                vMin, vMax, colorLow, colorMid, colorHigh);

        g2d.dispose();
        return image;
    }

    /**
     * 热力图颜色插值：低值→中值→高值三段渐变
     */
    private static Color interpolateHeatColor(double ratio, Color low, Color mid, Color high) {
        if (ratio <= 0.5) {
            double t = ratio * 2;
            return new Color(
                    (int) (low.getRed() + (mid.getRed() - low.getRed()) * t),
                    (int) (low.getGreen() + (mid.getGreen() - low.getGreen()) * t),
                    (int) (low.getBlue() + (mid.getBlue() - low.getBlue()) * t)
            );
        } else {
            double t = (ratio - 0.5) * 2;
            return new Color(
                    (int) (mid.getRed() + (high.getRed() - mid.getRed()) * t),
                    (int) (mid.getGreen() + (high.getGreen() - mid.getGreen()) * t),
                    (int) (mid.getBlue() + (high.getBlue() - mid.getBlue()) * t)
            );
        }
    }

    /**
     * 根据背景色亮度选择对比文本色（黑/白）
     */
    private static Color getContrastTextColor(Color bg) {
        double luminance = (0.299 * bg.getRed() + 0.587 * bg.getGreen() + 0.114 * bg.getBlue()) / 255.0;
        return luminance > 0.55 ? new Color(51, 51, 51) : Color.WHITE;
    }

    /**
     * 绘制热力图色带图例
     */
    private static void drawHeatmapLegend(Graphics2D g2d, int x, int y, int width, int height,
                                          double vMin, double vMax, Color low, Color mid, Color high) {
        // 绘制渐变色带
        for (int i = 0; i < width; i++) {
            double ratio = (double) i / width;
            Color c = interpolateHeatColor(ratio, low, mid, high);
            g2d.setColor(c);
            g2d.fillRect(x + i, y, 1, height);
        }

        // 边框
        g2d.setColor(new Color(180, 180, 180));
        g2d.setStroke(new BasicStroke(0.5f));
        g2d.draw(new RoundRectangle2D.Double(x, y, width, height, 2, 2));

        // 标签
        Font legendFont = findChineseFont(Font.PLAIN, 9);
        g2d.setFont(legendFont);
        FontMetrics legendFm = g2d.getFontMetrics();
        g2d.setColor(TEXT_COLOR);
        String minStr = vMin == (int) vMin ? String.valueOf((int) vMin) : String.format("%.1f", vMin);
        String maxStr = vMax == (int) vMax ? String.valueOf((int) vMax) : String.format("%.1f", vMax);
        g2d.drawString(minStr, x, y + height + legendFm.getAscent() + 2);
        String maxLabel = maxStr;
        int maxW = legendFm.stringWidth(maxLabel);
        g2d.drawString(maxLabel, x + width - maxW, y + height + legendFm.getAscent() + 2);

        // 中值标签
        double vMid = (vMin + vMax) / 2.0;
        String midStr = vMid == (int) vMid ? String.valueOf((int) vMid) : String.format("%.1f", vMid);
        int midW = legendFm.stringWidth(midStr);
        g2d.drawString(midStr, x + width / 2 - midW / 2, y + height + legendFm.getAscent() + 2);
    }

    // ======================== 工具方法 ========================

    private static double parsePercentOrPx(String value, double base) {
        if (value == null || value.isEmpty()) return base / 2;
        String trimmed = value.trim();
        if (trimmed.endsWith("%")) {
            return Double.parseDouble(trimmed.replace("%", "")) / 100.0 * base;
        }
        return Double.parseDouble(trimmed);
    }

    /**
     * 计算美观的Y轴最大值
     */
    private static double niceMax(double max) {
        if (max <= 0) return 10;
        double magnitude = Math.pow(10, Math.floor(Math.log10(max)));
        double residual = max / magnitude;
        double nice;
        if (residual <= 1.0) nice = 1.0;
        else if (residual <= 2.0) nice = 2.0;
        else if (residual <= 5.0) nice = 5.0;
        else nice = 10.0;
        return nice * magnitude;
    }
}
