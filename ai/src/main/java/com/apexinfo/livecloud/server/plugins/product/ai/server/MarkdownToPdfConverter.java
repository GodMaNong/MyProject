package com.apexinfo.livecloud.server.plugins.product.ai.server;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Image;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.tool.xml.XMLWorker;
import com.itextpdf.tool.xml.XMLWorkerFontProvider;
import com.itextpdf.tool.xml.css.StyleAttrCSSResolver;
import com.itextpdf.tool.xml.html.CssAppliers;
import com.itextpdf.tool.xml.html.CssAppliersImpl;
import com.itextpdf.tool.xml.html.Tags;
import com.itextpdf.tool.xml.parser.XMLParser;
import com.itextpdf.tool.xml.pipeline.css.CSSResolver;
import com.itextpdf.tool.xml.pipeline.css.CssResolverPipeline;
import com.itextpdf.tool.xml.pipeline.end.PdfWriterPipeline;
import com.itextpdf.tool.xml.pipeline.html.HtmlPipeline;
import com.itextpdf.tool.xml.pipeline.html.HtmlPipelineContext;
import org.apache.fontbox.ttf.TrueTypeFont;
import org.apache.fontbox.util.autodetect.FontFileFinder;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MarkdownToPdfConverter {
    private static final String DEFAULT_TTF_FILENAME = "simsun.ttf";
    private static final String DEFAULT_TTF_CAP_FILENAME = "SIMSUN.TTF";
    private static final String DEFAULT_TTC_FILENAME = "simsun.ttc";
    private static final String DEFAULT_TTC_CAP_FILENAME = "SIMSUN.TTC";
    private static final String DEFAULT_FONT_NAME = "SimSun";

    private static final String FONT_TTF = ".ttf";
    private static final String FONT_TTC = ".ttc";
    private static final Pattern EXTRA_BLANK_LINES_PATTERN = Pattern.compile("(\\n[\\t ]*){3,}");
    private static TrueTypeFont DEFAULT_FONT;

    /**
     * ```plugin 代码块的正则匹配模式
     */
    private static final Pattern PLUGIN_BLOCK_PATTERN = Pattern.compile("```plugin\\s*\\n([\\s\\S]*?)\\n\\s*```");

    /**
     * 内容段：文本或ECharts图表
     */
    private static class ContentSegment {
        enum Type { TEXT, CHART }
        final Type type;
        final String content;

        ContentSegment(Type type, String content) {
            this.type = type;
            this.content = content;
        }

        boolean isChart() { return type == Type.CHART; }
        String getText() { return content; }
        String getPluginJson() { return content; }
    }

    /**
     * 将Markdown文本转换为PDF字节数组，支持```plugin块中的ECharts图表
     * @param markdownText Markdown格式的文本
     * @return PDF文件的字节数组
     */
    public byte[] convertMarkdownToPdfBytes(String markdownText)
            throws IOException, DocumentException {

        // 解析内容段：提取 ```plugin 块和普通文本
        List<ContentSegment> segments = parseContentSegments(markdownText);
        boolean hasCharts = false;
        for (ContentSegment seg : segments) {
            if (seg.isChart()) { hasCharts = true; break; }
        }

        // 无图表时走原有单次解析逻辑，保持向后兼容
        if (!hasCharts) {
            return convertMarkdownToPdfBytesSimple(markdownText);
        }

        // 有图表时走分段逻辑
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter writer = PdfWriter.getInstance(document, outputStream);
        document.open();

        XMLWorkerFontProvider fontProvider = new XMLWorkerFontProvider();
        String fontPath = buildSystemFont();
        if (fontPath != null && !fontPath.isEmpty()) {
            fontProvider.register(fontPath, DEFAULT_FONT_NAME);
        }

        CssAppliers cssAppliers = new CssAppliersImpl(fontProvider);
        HtmlPipelineContext htmlContext = new HtmlPipelineContext(cssAppliers);
        htmlContext.setTagFactory(Tags.getHtmlTagProcessorFactory());
        CSSResolver cssResolver = new StyleAttrCSSResolver();

        PdfWriterPipeline pdfPipeline = new PdfWriterPipeline(document, writer);
        HtmlPipeline htmlPipeline = new HtmlPipeline(htmlContext, pdfPipeline);
        CssResolverPipeline cssPipeline = new CssResolverPipeline(cssResolver, htmlPipeline);

        for (ContentSegment segment : segments) {
            if (segment.isChart()) {
                addChartImage(document, segment.getPluginJson());
            } else {
                String text = segment.getText();
                if (text.trim().isEmpty()) continue;
                String html = convertMarkdownToHtml(text);
                String styledHtml = buildStyledHtml(html);
                XMLWorker worker = new XMLWorker(cssPipeline, true);
                XMLParser parser = new XMLParser(worker);
                parser.parse(new StringReader(styledHtml));
            }
        }

        document.close();
        byte[] pdfBytes = outputStream.toByteArray();
        outputStream.close();
        return pdfBytes;
    }

    /**
     * 无图表时的原始转换逻辑（向后兼容）
     */
    private byte[] convertMarkdownToPdfBytesSimple(String markdownText)
            throws IOException, DocumentException {

        String html = convertMarkdownToHtml(markdownText);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter writer = PdfWriter.getInstance(document, outputStream);
        document.open();

        XMLWorkerFontProvider fontProvider = new XMLWorkerFontProvider();
        String fontPath = buildSystemFont();
        if (fontPath != null && !fontPath.isEmpty()) {
            fontProvider.register(fontPath, DEFAULT_FONT_NAME);
        }

        CssAppliers cssAppliers = new CssAppliersImpl(fontProvider);
        HtmlPipelineContext htmlContext = new HtmlPipelineContext(cssAppliers);
        htmlContext.setTagFactory(Tags.getHtmlTagProcessorFactory());
        CSSResolver cssResolver = new StyleAttrCSSResolver();

        PdfWriterPipeline pdfPipeline = new PdfWriterPipeline(document, writer);
        HtmlPipeline htmlPipeline = new HtmlPipeline(htmlContext, pdfPipeline);
        CssResolverPipeline cssPipeline = new CssResolverPipeline(cssResolver, htmlPipeline);

        XMLWorker worker = new XMLWorker(cssPipeline, true);
        XMLParser parser = new XMLParser(worker);

        String styledHtml = buildStyledHtml(html);
        parser.parse(new StringReader(styledHtml));

        document.close();
        byte[] pdfBytes = outputStream.toByteArray();
        outputStream.close();
        return pdfBytes;
    }

    /**
     * 解析内容，将 ```plugin 块和普通文本拆分为段
     */
    private static List<ContentSegment> parseContentSegments(String content) {
        List<ContentSegment> segments = new ArrayList<>();
        Matcher matcher = PLUGIN_BLOCK_PATTERN.matcher(content);
        int lastEnd = 0;

        while (matcher.find()) {
            // 匹配前的文本
            if (matcher.start() > lastEnd) {
                String text = content.substring(lastEnd, matcher.start());
                if (!text.trim().isEmpty()) {
                    segments.add(new ContentSegment(ContentSegment.Type.TEXT, text));
                }
            }

            // plugin块内容
            String pluginJson = matcher.group(1).trim();
            if (isEChartsPlugin(pluginJson)) {
                segments.add(new ContentSegment(ContentSegment.Type.CHART, pluginJson));
            } else {
                // 非ai.echarts的plugin块，当作代码文本保留
                segments.add(new ContentSegment(ContentSegment.Type.TEXT,
                        "```plugin\n" + matcher.group(1) + "\n```"));
            }

            lastEnd = matcher.end();
        }

        // 剩余文本
        if (lastEnd < content.length()) {
            String text = content.substring(lastEnd);
            if (!text.trim().isEmpty()) {
                segments.add(new ContentSegment(ContentSegment.Type.TEXT, text));
            }
        }

        // 无plugin块时返回整个内容
        if (segments.isEmpty() && !content.trim().isEmpty()) {
            segments.add(new ContentSegment(ContentSegment.Type.TEXT, content));
        }

        return segments;
    }

    /**
     * 判断plugin JSON是否为ai.echarts类型
     */
    private static boolean isEChartsPlugin(String pluginJson) {
        if (pluginJson == null || pluginJson.isEmpty()) return false;
        try {
            com.fasterxml.jackson.databind.JsonNode node =
                    new com.fasterxml.jackson.databind.ObjectMapper().readTree(pluginJson);
            return node.has("name") && "ai.echarts".equals(node.get("name").asText());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 将ECharts图表渲染为图片并添加到PDF文档
     */
    private void addChartImage(Document document, String pluginJson) {
        try {
            byte[] imageBytes = EChartsRenderer.render(pluginJson);
            if (imageBytes == null || imageBytes.length == 0) return;

            Image image = Image.getInstance(imageBytes);
            float pageWidth = document.getPageSize().getWidth()
                    - document.leftMargin() - document.rightMargin();
            image.scaleToFit(pageWidth, 360);
            image.setAlignment(Image.ALIGN_CENTER);
            document.add(image);
        } catch (Exception e) {
            // 图表渲染失败时不影响其他内容，仅跳过
        }
    }

    /**
     * 构建带CSS样式的HTML
     */
    private static String buildStyledHtml(String html) {
        return "<html><head><style>" +
                "body { font-family: SimSun; font-size: 11pt; line-height: 1.55; }" +
                "h1 { font-size: 20pt; margin: 16pt 0 10pt 0; font-weight: bold; }" +
                "h2 { font-size: 16pt; margin: 14pt 0 8pt 0; font-weight: bold; }" +
                "h3 { font-size: 14pt; margin: 12pt 0 6pt 0; font-weight: bold; }" +
                "h4, h5, h6 { font-size: 12pt; margin: 10pt 0 5pt 0; font-weight: bold; }" +
                "p { margin: 6pt 0; line-height: 1.55; }" +
                "p.md-blank { margin: 0; line-height: 8pt; font-size: 8pt; }" +
                "blockquote { margin: 8pt 0; padding-left: 10pt; }" +
                "hr { border: 0; border-top: 1px dashed #999999; height: 0; margin: 12pt 0; }" +
                "pre { margin: 8pt 0; font-size: 10pt; line-height: 1.45; }" +
                "code { font-size: 10pt; }" +
                "table { border-collapse: collapse; margin: 10pt 0; width: 100%; }" +
                "th, td { border: 1px solid #ddd; padding: 8px 12px; text-align: left; }" +
                "th { background-color: #f2f2f2; }" +
                "</style></head><body>" + html + "</body></html>";
    }

    /**
     * 将Markdown文本转换为PDF并保存到文件
     * @param markdownText Markdown格式的文本
     * @param outputPath 输出文件路径
     */
    public void convertMarkdownToPdfFile(String markdownText, String outputPath)
            throws IOException, DocumentException {
        byte[] pdfBytes = convertMarkdownToPdfBytes(markdownText);

        // 将字节数组写入文件
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(outputPath)) {
            fos.write(pdfBytes);
        }
    }

    public static String buildSystemFont() {
        FontFileFinder fontFileFinder = new FontFileFinder();
        List<URI> fontUris = fontFileFinder.find();
        String filePath = "";
        for (URI uri : fontUris) {
            try {
                filePath = uri.getPath();
                if (filePath.endsWith(DEFAULT_TTF_FILENAME) || filePath.endsWith(DEFAULT_TTF_CAP_FILENAME)) {
                    return filePath;
                } else if (filePath.endsWith(DEFAULT_TTC_FILENAME) || filePath.endsWith(DEFAULT_TTC_CAP_FILENAME)) {
                    String ttcPath = filePath + ",1";
                    return ttcPath;
                }
            } catch (Exception e) {
                // 处理异常
            }
        }
        for (URI uri : fontUris) {
            try {
                String currentFilePath = uri.getPath();
                // 跳过非TTF/TTC字体
                if (!currentFilePath.toLowerCase().endsWith(".ttf") &&
                        !currentFilePath.toLowerCase().endsWith(".ttc")) {
                    continue;
                }
                // 加载字体进行检查
                BaseFont baseFont;
                if (currentFilePath.toLowerCase().endsWith(".ttc")) {
                    baseFont = BaseFont.createFont(currentFilePath + ",1", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                } else {
                    baseFont = BaseFont.createFont(currentFilePath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                }

                // 检查是否支持常见中文字符
                boolean supportsChinese = true;
                String testChars = "加载字体";
                for (char c : testChars.toCharArray()) {
                    if (!baseFont.charExists(c)) {
                        supportsChinese = false;
                        break;
                    }
                }
                if (supportsChinese) {
                    return currentFilePath;
                }
            } catch (Exception e) {
                // 处理异常
            }
        }
        return null;
    }

    // 修改convertMarkdownToHtml方法以支持表格
    private static String convertMarkdownToHtml(String markdownText) {
        String normalizedMarkdown = normalizeMarkdownLineBreaks(markdownText);
        // 预处理：修复 Markdown 无序列表项后紧跟缩进续行的情况，
        // 将续行内容合并到同一列表项中，避免被解析为代码块
        normalizedMarkdown = normalizeListContinuation(normalizedMarkdown);
        // 添加表格支持扩展
        Parser parser = Parser.builder()
                .extensions(Arrays.asList(TablesExtension.create()))
                .build();
        Node document = parser.parse(normalizedMarkdown);
        // CommonMark 段落内「单换行」是软换行，默认输出为 \n，HTML/PDF 中会折叠成空格，看起来像不换行。
        // 注意：不使用<br />作为softbreak，因为iText XMLWorker对<br>标签的处理存在bug，
        // 即使写成<br/>自闭合形式，在某些上下文（如表格内部）仍可能不会正确关闭元素上下文，
        // 导致"Invalid nested tag td found, expected closing tag br"错误。
        // 使用&#10;（换行字符实体）替代，XMLWorker能正确识别并渲染为换行。
        HtmlRenderer renderer = HtmlRenderer.builder()
                .extensions(Arrays.asList(TablesExtension.create()))
                .softbreak("&#10;")
                .build();
        String html = renderer.render(document);
        // XMLWorker 对 ul/li 的 list-style-type 支持不佳，不会渲染列表符号，
        // 将列表转为带圆点/编号的段落标签
        html = addBulletToLi(html);
        html = normalizeRenderedHr(html);
        // 最终安全清理：确保所有void元素为XHTML自闭合形式，移除残留的<br>标签
        html = sanitizeHtmlForXmlWorker(html);
        return html;
    }

    /**
     * 对HTML进行安全清理，确保iText XMLWorker能正确解析。
     * 1. 将未自闭合的void元素（br/hr/img/input/meta/link等）转换为XHTML自闭合形式
     * 2. 移除表格上下文中可能导致XMLWorker解析异常的&lt;br&gt;标签
     * XMLWorker使用XML解析器，要求严格的XHTML格式，且对&lt;br&gt;的处理存在已知bug：
     * 即使写成&lt;br/&gt;自闭合形式，仍可能在某些上下文中导致
     * "Invalid nested tag td found, expected closing tag br"错误
     */
    private static String sanitizeHtmlForXmlWorker(String html) {
        if (html == null || html.isEmpty()) return html;
        // 将未自闭合的void元素转为自闭合形式（大小写不敏感）
        // 先处理无属性的简单标签
        html = html.replaceAll("(?i)<br>", "<br/>");
        html = html.replaceAll("(?i)<hr>", "<hr/>");
        // 处理有属性的标签：<br ...> → <br .../>，但避免对已自闭合的<br .../>重复添加
        html = html.replaceAll("(?i)<br(\\s[^>/]*)>", "<br$1/>");
        html = html.replaceAll("(?i)<hr(\\s[^>/]*)>", "<hr$1/>");
        html = html.replaceAll("(?i)<img(\\s[^>/]*)>", "<img$1/>");
        html = html.replaceAll("(?i)<input(\\s[^>/]*)>", "<input$1/>");
        html = html.replaceAll("(?i)<meta(\\s[^>/]*)>", "<meta$1/>");
        html = html.replaceAll("(?i)<link(\\s[^>/]*)>", "<link$1/>");
        // 移除表格内的<br/>标签，防止XMLWorker在表格上下文中处理<br>时出错
        html = removeBrInTableCells(html);
        // 兜底：清除所有残留的列表标签，防止XMLWorker报错
        // addBulletToLi应已将<ul>/<ol>/<li>转为<p>，此处处理任何遗漏的边缘情况
        html = stripRemainingListTags(html);
        return html;
    }

    /**
     * 移除表格单元格内的&lt;br/&gt;标签，替换为空格。
     * iText XMLWorker在&lt;table&gt;上下文中处理&lt;br&gt;标签时存在已知bug，
     * 即使是自闭合的&lt;br/&gt;也可能导致解析错误。
     */
    private static String removeBrInTableCells(String html) {
        if (html == null || (!html.contains("<td") && !html.contains("<TD"))) return html;
        Pattern cellPattern = Pattern.compile("(?i)(<t[dh][^>]*>)(.*?)(</t[dh]>)", Pattern.DOTALL);
        Matcher matcher = cellPattern.matcher(html);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String openTag = matcher.group(1);
            String content = matcher.group(2).replaceAll("(?i)<br\\s*/?>", " ");
            String closeTag = matcher.group(3);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(openTag + content + closeTag));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    /**
     * 兜底处理：清除所有残留的&lt;ul&gt;/&lt;ol&gt;/&lt;li&gt;标签。
     * addBulletToLi方法应已将列表转为&lt;p&gt;段落，但如果因嵌套、属性等边缘情况
     * 导致部分列表标签未被转换，XMLWorker在解析时会报类似
     * "Invalid nested tag p found, expected closing tag li"的错误。
     * 此方法作为最后防线，将残留的列表标签安全移除：
     * - &lt;ul&gt;/&lt;/ul&gt;/&lt;ol&gt;/&lt;/ol&gt; 直接删除
     * - &lt;li&gt; 替换为空（内容保留），&lt;/li&gt; 直接删除
     */
    private static String stripRemainingListTags(String html) {
        if (html == null) return html;
        boolean hasListTags = html.contains("<li") || html.contains("<LI")
                || html.contains("<ul") || html.contains("<UL")
                || html.contains("<ol") || html.contains("<OL");
        if (!hasListTags) return html;
        // 移除 <ul...> 和 </ul> 标签
        html = html.replaceAll("(?i)</?ul[^>]*>", "");
        // 移除 <ol...> 和 </ol> 标签
        html = html.replaceAll("(?i)</?ol[^>]*>", "");
        // 移除 <li...> 和 </li> 标签（保留内部内容）
        html = html.replaceAll("(?i)</?li[^>]*>", "");
        return html;
    }

    /**
     * 修复 Markdown 无序列表项后紧跟缩进续行内容的情况。
     * 当 - 列表项后面紧跟 4+ 空格缩进的文本行时，CommonMark 会将其视为代码块，
     * 本方法将缩进行前面补 2 个空格，使其成为列表项内的段落延续。
     */
    private static String normalizeListContinuation(String markdownText) {
        String[] lines = markdownText.split("\n", -1);
        boolean inList = false;
        boolean inCodeFence = false;
        for (int i = 0; i < lines.length; i++) {
            String trimmed = lines[i].trim();
            if (trimmed.startsWith("```")) {
                inCodeFence = !inCodeFence;
                continue;
            }
            if (inCodeFence) {
                continue;
            }
            // 检测无序列表项 (- / * / +)
            if (lines[i].matches("^[\\s]*[-*+]\\s+.*")) {
                inList = true;
            } else if (inList && lines[i].matches("^[\\t ]{4,}.*\\S.*")) {
                // 缩进 4+ 空格的非空行，视为列表项的续行内容
                // 替换为 2 空格缩进（列表项内段落的标准缩进）
                lines[i] = "  " + lines[i].replaceAll("^[\\t ]{4}", "");
                inList = true;
            } else if (lines[i].trim().isEmpty()) {
                // 空行不重置 inList，允许列表项之间有空行
            } else {
                inList = false;
            }
        }
        return String.join("\n", lines);
    }

    /**
     * 将 &lt;ul&gt;/&lt;ol&gt; 列表转换为纯段落标签，绕过 XMLWorker 对列表的默认渲染。
     * 使用全角空格实现悬挂缩进，避免 table 布局与数据表格冲突。
     */
    private static String addBulletToLi(String html) {
        html = convertUlToParagraphs(html);
        html = convertOlToParagraphs(html);
        return html;
    }

    /**
     * 将 <ul>...<li>...</li>...</ul> 转为带圆点的 <p> 段落。
     * 使用 text-indent 实现悬挂缩进：首行缩进负值让圆点凸出，padding-left 整体右移。
     * 使用迭代处理嵌套列表：每次只处理最内层的<ul>，从内到外逐层转换。
     */
    private static String convertUlToParagraphs(String html) {
        String previous;
        int maxIterations = 10;
        int iteration = 0;
        do {
            previous = html;
            // 只匹配最内层的<ul>（内容中不包含嵌套<ul>），用负向前瞻实现
            Pattern ulPattern = Pattern.compile("<ul[^>]*>((?:(?!<ul[^>]*>).)*?)</ul>", Pattern.DOTALL);
            Matcher matcher = ulPattern.matcher(html);
            StringBuffer sb = new StringBuffer();
            while (matcher.find()) {
                String ulContent = matcher.group(1);
                Matcher liMatcher = Pattern.compile("<li[^>]*>(.*?)</li>", Pattern.DOTALL).matcher(ulContent);
                StringBuffer result = new StringBuffer();
                while (liMatcher.find()) {
                    List<String> parts = extractLiParts(liMatcher.group(1));
                    result.append(buildListItemParagraph("\u2022", parts));
                }
                matcher.appendReplacement(sb, Matcher.quoteReplacement(result.toString()));
            }
            matcher.appendTail(sb);
            html = sb.toString();
            iteration++;
        } while (!html.equals(previous) && iteration < maxIterations);
        return html;
    }

    /**
     * 将 <ol>...<li>...</li>...</ol> 转为带数字编号的 <p> 段落。
     * 使用迭代处理嵌套列表：每次只处理最内层的<ol>，从内到外逐层转换。
     */
    private static String convertOlToParagraphs(String html) {
        String previous;
        int maxIterations = 10;
        int iteration = 0;
        do {
            previous = html;
            Pattern olPattern = Pattern.compile("<ol[^>]*>((?:(?!<ol[^>]*>).)*?)</ol>", Pattern.DOTALL);
            Matcher matcher = olPattern.matcher(html);
            StringBuffer sb = new StringBuffer();
            while (matcher.find()) {
                String olContent = matcher.group(1);
                int counter = 1;
                Matcher liMatcher = Pattern.compile("<li[^>]*>(.*?)</li>", Pattern.DOTALL).matcher(olContent);
                StringBuffer result = new StringBuffer();
                while (liMatcher.find()) {
                    List<String> parts = extractLiParts(liMatcher.group(1));
                    result.append(buildListItemParagraph(counter + ".", parts));
                    counter++;
                }
                matcher.appendReplacement(sb, Matcher.quoteReplacement(result.toString()));
            }
            matcher.appendTail(sb);
            html = sb.toString();
            iteration++;
        } while (!html.equals(previous) && iteration < maxIterations);
        return html;
    }

    /**
     * 构建列表项的 <p> 标签。
     * 使用CSS text-indent和padding-left实现悬挂缩进,圆点左侧凸出,内容整体右移。
     */
    private static String buildListItemParagraph(String bullet, List<String> parts) {
        StringBuilder sb = new StringBuilder();
        // 首行: 负缩进让圆点凸出,整体左移对齐
        sb.append("<p style=\"margin:8pt 0; text-indent:-20pt; padding-left:20pt;\">")
                .append(bullet)
                .append(parts.get(0))
                .append("</p>");
        // 后续段落: 使用同样缩进,保持对齐
        for (int i = 1; i < parts.size(); i++) {
            sb.append("<p style=\"margin:2pt 0; padding-left:20pt;\">")
                    .append(parts.get(i))
                    .append("</p>");
        }
        return sb.toString();
    }

    /**
     * 提取 <li> 内部的内容，按 <p> 标签拆分为多个段落。
     * CommonMark 会在 <li> 内自动包裹 <p>，本方法将其拆开为独立段落列表。
     * 支持带属性的 <p> 标签（如 &lt;p style="..."&gt;），并保留 <p> 标签外的混合文本。
     */
    private static List<String> extractLiParts(String liContent) {
        List<String> parts = new java.util.ArrayList<>();
        if (liContent == null || liContent.trim().isEmpty()) {
            parts.add("");
            return parts;
        }
        String trimmed = liContent.trim();
        // 匹配带属性的 <p> 标签，如 <p> 或 <p style="...">
        Matcher pMatcher = Pattern.compile("<p[^>]*>(.*?)</p>", Pattern.DOTALL).matcher(trimmed);
        int lastEnd = 0;
        boolean foundP = false;
        while (pMatcher.find()) {
            foundP = true;
            // <p> 标签前的文本（混合内容场景）
            if (pMatcher.start() > lastEnd) {
                String before = trimmed.substring(lastEnd, pMatcher.start()).trim();
                if (!before.isEmpty()) {
                    parts.add(before);
                }
            }
            parts.add(pMatcher.group(1).trim());
            lastEnd = pMatcher.end();
        }
        // <p> 标签后的文本
        if (foundP && lastEnd < trimmed.length()) {
            String after = trimmed.substring(lastEnd).trim();
            if (!after.isEmpty()) {
                parts.add(after);
            }
        }
        // 没有 <p> 包裹，整体作为一段
        if (!foundP) {
            parts.add(trimmed);
        }
        return parts;
    }

    /**
     * CommonMark 会把多个连续空行压缩为一次段落分隔。
     * 这里保留前两个换行作为段落分隔，并把额外空行转换为 <br />，用于 PDF 中可见的空白行。
     */
    private static String normalizeMarkdownLineBreaks(String markdownText) {
        if (markdownText == null || markdownText.isEmpty()) {
            return markdownText;
        }
        String normalized = markdownText.replace("\r\n", "\n").replace('\r', '\n');
        normalized = normalizeThematicBreaks(normalized);
        return preserveExtraBlankLines(normalized);
    }

    /**
     * 保留 3 个及以上连续换行：
     * 前两个换行维持 Markdown 段落语义，额外换行转成空段落，避免 XMLWorker 忽略 <br />。
     */
    private static String preserveExtraBlankLines(String markdownText) {
        Matcher matcher = EXTRA_BLANK_LINES_PATTERN.matcher(markdownText);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String block = matcher.group();
            int lineBreakCount = countLineBreaks(block);
            int extraCount = Math.max(0, lineBreakCount - 2);
            StringBuilder replacement = new StringBuilder("\n\n");
            for (int i = 0; i < extraCount; i++) {
                replacement.append("<p class=\"md-blank\">&nbsp;</p>\n");
            }
            // 保证后续 Markdown 块（如 ## 标题）仍可被正确解析
            replacement.append('\n');
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement.toString()));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    /**
     * 将独立行的 --- 规范为 thematic break，避免被解析为 setext 标题下划线。
     * 仅在非代码块区域处理。
     */
    private static String normalizeThematicBreaks(String markdownText) {
        String[] lines = markdownText.split("\n", -1);
        StringBuilder result = new StringBuilder();
        boolean inCodeFence = false;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            String trimmed = line.trim();
            if (trimmed.startsWith("```")) {
                inCodeFence = !inCodeFence;
            }

            if (!inCodeFence && isThematicBreakLine(trimmed)) {
                if (!endsWithDoubleNewline(result)) {
                    if (result.length() > 0 && result.charAt(result.length() - 1) != '\n') {
                        result.append('\n');
                    }
                    result.append('\n');
                }
                // XMLWorker 对 hr 支持不稳定：用带内联宽度的 table 强制整行横线。
                result.append(buildHrHtml()).append('\n').append('\n');
                continue;
            }

            result.append(line);
            if (i < lines.length - 1) {
                result.append('\n');
            }
        }
        return result.toString();
    }

    private static boolean isThematicBreakLine(String trimmed) {
        // 支持 --- 和 - - - 两种写法
        return trimmed.matches("-{3,}") || trimmed.matches("-(\\s*-){2,}");
    }

    private static boolean endsWithDoubleNewline(StringBuilder value) {
        int len = value.length();
        return len >= 2 && value.charAt(len - 1) == '\n' && value.charAt(len - 2) == '\n';
    }

    /**
     * 兜底处理：若 --- 被解析成 <p>---</p>，强制转为 <hr />，
     * 避免同样写法出现“一个生效一个不生效”的情况。
     */
    private static String normalizeRenderedHr(String html) {
        if (html == null || html.isEmpty()) {
            return html;
        }
        return html
                .replaceAll("(?i)<p>\\s*-{3,}\\s*</p>", Matcher.quoteReplacement(buildHrHtml()))
                .replaceAll("(?i)<p>\\s*-(\\s*-){2,}\\s*</p>", Matcher.quoteReplacement(buildHrHtml()))
                .replaceAll("(?i)<hr\\s*/?>", Matcher.quoteReplacement(buildHrHtml()));
    }

    private static String buildHrHtml() {
        return "<table width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"width:100%; margin:12pt 0; border-collapse:collapse;\">"
                + "<tr><td style=\"border-top:1px dashed #999999; font-size:0; line-height:0;\">&nbsp;</td></tr></table>";
    }

    private static int countLineBreaks(String text) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\n') {
                count++;
            }
        }
        return count;
    }

}