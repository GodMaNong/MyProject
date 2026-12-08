package com.apexinfo.livecloud.server.plugins.product.ai.server;

import com.apex.form.DataAccess;
import com.apex.util.ApexDao;
import com.apex.util.ApexRowSet;
import com.apex.util.F;
import com.apex.util.Util;
import com.apexinfo.livecloud.server.common.HttpParam;
import com.apexinfo.livecloud.server.common.HttpUrl;
import com.apexinfo.livecloud.server.common.OpenLink;
import com.apexinfo.livecloud.server.common.OpenLinkBuilder;
import com.apexinfo.livecloud.server.common.exporter.Response;
import com.apexinfo.livecloud.server.core.cache.CacheStorage;
import com.apexinfo.livecloud.server.core.cache.CacheStorageManager;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.mapper.AIMapper;
import com.apexinfo.livecloud.server.plugins.product.ai.mapper.impl.AIMapperImpl;
import com.apexinfo.livecloud.server.plugins.product.ai.model.FileDownModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.operate.ConversationData;
import com.apexinfo.livecloud.server.plugins.product.ai.model.operate.ExportDataPage;
import com.itextpdf.text.Document;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.tool.xml.XMLWorker;
import com.itextpdf.tool.xml.XMLWorkerFontProvider;
import com.itextpdf.tool.xml.css.StyleAttrCSSResolver;
import com.itextpdf.tool.xml.html.CssAppliers;
import com.itextpdf.tool.xml.html.CssAppliersImpl;
import com.itextpdf.tool.xml.html.Tags;
import com.itextpdf.tool.xml.parser.XMLParser;
import com.itextpdf.tool.xml.pipeline.css.CssResolverPipeline;
import com.itextpdf.tool.xml.pipeline.end.PdfWriterPipeline;
import com.itextpdf.tool.xml.pipeline.html.HtmlPipeline;
import com.itextpdf.tool.xml.pipeline.html.HtmlPipelineContext;
import org.apache.log4j.Logger;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.StringReader;
import java.sql.ResultSetMetaData;
import java.util.*;


/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIService
 * @date 2025/2/17 12:01
 * @Description: AI服务控制类
 */
public class AIDataService extends AIBaseService{
    private static AIDataService instance = null;
    //    private IForgetPasswordMapper dao;
    protected AIMapper aiMapper;
    private static final Logger logger = Logger.getLogger(AIDataService.class);
    public static final Long CACHE_TIME = 3600000L;
    private CacheStorage cacheStorage = CacheStorageManager.INSTANCE.getCacheStorage();
    public static AIDataService getInstance() {
        if (instance == null) {
            instance = new AIDataService();
        }
        return instance;
    }

    protected AIDataService() {
        init();
    }

    private void init() {
        aiMapper = new AIMapperImpl();
    }



    public Response buildResponse(String id){
        ConversationData conversationData = aiMapper.getConversationData(id);
        if (conversationData == null || Util.isEmpty(conversationData.getData())){
            return Response.ofFail("导出数据不存在");
        }
        if (!conversationData.getData().toUpperCase().startsWith("SELECT") && !conversationData.getData().toUpperCase().startsWith("WITH")) {
            return Response.ofFail("导出数据不存在");
        }

        try {
            ApexDao apexDao = new ApexDao();
            apexDao.prepareStatement(conversationData.getData());
            ApexRowSet rowSet = apexDao.getRowSet(DataAccess.getDataSource());

            ResultSetMetaData meta = rowSet.getMetaData();
            int colCount = meta.getColumnCount();

            List<String> fields = new LinkedList<>();
            for (int i = 1; i <= colCount; i++) {
                fields.add(meta.getColumnLabel(i));
            }

            ExportDataPage exportDataPage = new ExportDataPage(F.toInt(id), rowSet.getCount(), fields);
            return Response.ofSuccess(exportDataPage);
        } catch (Exception e) {
            return Response.ofFail("导出数据不存在");
        }
    }

    /**
     *
     * @param id
     * @param fileType pdf,excel 需要导出pdf或者excel类型
     * @param fields 导出字段，如果为空，代表全部数据都要导出
     * @param startNumber 开始范围
     * @param endNumber 结束范围
     * @return
     */
    public FileDownModel buildFileDownModel(String id, String fileType, String fields, String startNumber, String endNumber){
        FileDownModel fileDownModel = new FileDownModel();

        ConversationData conversationData = aiMapper.getConversationData(id);
        if (conversationData == null || Util.isEmpty(conversationData.getData())){
            return fileDownModel;
        }
        String sql = conversationData.getData().trim();
        String upperSql = sql.toUpperCase();
        if (!upperSql.startsWith("SELECT") && !upperSql.startsWith("WITH")) {
            return fileDownModel;
        }

        //解析需要导出的字段（分号分隔）；为空代表导出全部字段
        Set<String> exportFields = null;
        if (!Util.isEmpty(fields)) {
            exportFields = new HashSet<>();
            for (String field : fields.split(";")) {
                if (!Util.isEmpty(field)) {
                    exportFields.add(field.trim());
                }
            }
        }

        try {
            //解析检索范围：startNumber/endNumber 任一为空 → 全量；都非空 → 取 [startNumber, endNumber]
            Integer startNumberInt = parsePositiveInt(startNumber);
            Integer endNumberInt = parsePositiveInt(endNumber);
            boolean useRange = startNumberInt != null && endNumberInt != null;

            ApexDao apexDao = new ApexDao();
            apexDao.prepareStatement(sql);
            ApexRowSet rowSet;
            if (!useRange) {
                //全量导出
                rowSet = apexDao.getRowSet(DataAccess.getDataSource());
            } else {
                if (endNumberInt < startNumberInt) {
                    //范围非法，直接返回空文件模型
                    return fileDownModel;
                }
                //pageNo 从 1 开始；pageCount = end - start + 1
                int pageNo = startNumberInt;
                int pageCount = endNumberInt - startNumberInt + 1;
                rowSet = ApexDao.getRowSetNoCount(DataAccess.getDataSource(), sql, pageNo, pageCount);
            }

            ResultSetMetaData meta = rowSet.getMetaData();
            int colCount = meta.getColumnCount();

            //收集所有列名（保持元数据顺序）
            List<String> columnNames = new ArrayList<>();
            for (int i = 1; i <= colCount; i++) {
                columnNames.add(meta.getColumnLabel(i));
            }

            //按导出字段过滤，得出最终导出列
            List<String> exportColumns = new ArrayList<>();
            for (String colName : columnNames) {
                if (exportFields == null || exportFields.contains(colName)) {
                    exportColumns.add(colName);
                }
            }

            //遍历结果集，按导出列收集数据行
            List<Map<String, Object>> resultList = new ArrayList<>();
            while (rowSet.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= colCount; i++) {
                    String colName = columnNames.get(i - 1);
                    if (exportFields != null && !exportFields.contains(colName)) {
                        continue;
                    }
                    row.put(colName, jdbcValueToJackson(rowSet.getObject(i)));
                }
                resultList.add(row);
            }

            //生成默认文件名
            String title = Util.isEmpty(conversationData.getName()) ? "AI导出" : conversationData.getName();
            if ("excel".equalsIgnoreCase(fileType)) {
                fileDownModel.setFileName(title + ".xlsx");
                fileDownModel.setContent(buildExcelBytes(exportColumns, resultList));
            } else {
                fileDownModel.setFileName(title + ".pdf");
                fileDownModel.setContent(buildTablePdfBytes(exportColumns, resultList));
            }
        } catch (Exception e) {
            logger.error(e, e);
        }

        return fileDownModel;
    }

    /**
     * 生成 Excel（.xlsx）字节数组
     */
    private byte[] buildExcelBytes(List<String> exportColumns, List<Map<String, Object>> resultList) throws Exception {
        XSSFWorkbook workbook = new XSSFWorkbook();
        try {
            XSSFSheet sheet = workbook.createSheet("data");

            //表头
            XSSFRow headerRow = sheet.createRow(0);
            for (int i = 0; i < exportColumns.size(); i++) {
                XSSFCell cell = headerRow.createCell(i);
                cell.setCellValue(trimForCell(exportColumns.get(i)));
            }

            //数据
            int rowNum = 1;
            for (Map<String, Object> row : resultList) {
                XSSFRow dataRow = sheet.createRow(rowNum++);
                for (int i = 0; i < exportColumns.size(); i++) {
                    Object value = row.get(exportColumns.get(i));
                    XSSFCell cell = dataRow.createCell(i);
                    if (value != null) {
                        cell.setCellValue(trimForCell(String.valueOf(value)));
                    }
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } finally {
            workbook.close();
        }
    }

    /**
     * 生成 PDF 字节数组（基于 iText XMLWorker，支持中文）
     */
private byte[] buildTablePdfBytes(List<String> exportColumns, List<Map<String, Object>> resultList) throws Exception {
        //按列数等分列宽（百分比），防止 XMLWorker 按内容自动拉伸
        int colCount = Math.max(exportColumns.size(), 1);
        String colWidth = String.format("%.2f", 100.0 / colCount);

        //拼装 HTML 表格
        StringBuilder html = new StringBuilder();
        html.append("<html><head><style>");
        html.append("body { font-family: SimSun; font-size: 8pt; line-height: 1.2; }");
        html.append("table { border-collapse: collapse; table-layout: fixed; width: 100%; }");
        html.append("th, td { border: 1px solid #999; padding: 2px 4px; text-align: left; ");
        html.append("word-break: break-all; overflow: hidden; }");
        html.append("th { background-color: #e8e8e8; font-weight: bold; }");
        html.append("</style></head><body><table>");
        //表头（每列显式宽度，避免自动分配）
        html.append("<tr>");
        for (String colName : exportColumns) {
            html.append("<th style=\"width:").append(colWidth).append("%\">").append(escapeHtml(colName)).append("</th>");
        }
        html.append("</tr>");
        //数据
        for (Map<String, Object> row : resultList) {
            html.append("<tr>");
            for (String colName : exportColumns) {
                Object value = row.get(colName);
                String text = value == null ? "" : String.valueOf(value);
                html.append("<td style=\"width:").append(colWidth).append("%\">").append(escapeHtml(text)).append("</td>");
            }
            html.append("</tr>");
        }
        html.append("</table></body></html>");

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        //使用 A4 横向 + 小边距，给表格更多水平空间
        Document document = new Document(com.itextpdf.text.PageSize.A4.rotate(), 10, 10, 10, 10);
        PdfWriter writer = PdfWriter.getInstance(document, out);
        document.open();

        XMLWorkerFontProvider fontProvider = new XMLWorkerFontProvider();
        String fontPath = MarkdownToPdfConverter.buildSystemFont();
        if (fontPath != null && !fontPath.isEmpty()) {
            fontProvider.register(fontPath, "SimSun");
        }
        CssAppliers cssAppliers = new CssAppliersImpl(fontProvider);
        HtmlPipelineContext htmlContext = new HtmlPipelineContext(cssAppliers);
        htmlContext.setTagFactory(Tags.getHtmlTagProcessorFactory());
        StyleAttrCSSResolver cssResolver = new StyleAttrCSSResolver();

        PdfWriterPipeline pdfPipeline = new PdfWriterPipeline(document, writer);
        HtmlPipeline htmlPipeline = new HtmlPipeline(htmlContext, pdfPipeline);
        CssResolverPipeline cssPipeline = new CssResolverPipeline(cssResolver, htmlPipeline);

        XMLWorker worker = new XMLWorker(cssPipeline, true);
        XMLParser parser = new XMLParser(worker);
        parser.parse(new StringReader(html.toString()));

        document.close();
        return out.toByteArray();
    }

    /**
     * HTML 特殊字符转义，避免破坏表格结构
     */
    private static String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    /**
     * Excel 单元格内容长度上限（POI/XLSX 限制：32767 字符）
     */
    private static final int EXCEL_MAX_CELL_LENGTH = 32767;

    /**
     * 截断超过 Excel 单元格上限的文本，避免抛出
     * "The maximum length of cell contents (text) is 32767 characters"
     */
    private static String trimForCell(String text) {
        if (text == null) {
            return "";
        }
        if (text.length() > EXCEL_MAX_CELL_LENGTH) {
            return text.substring(0, EXCEL_MAX_CELL_LENGTH);
        }
        return text;
    }

    /**
     * 把字符串解析成正整数；空串/非数字/<=0 一律返回 null（视为"未指定"）
     */
    private static Integer parsePositiveInt(String value) {
        if (Util.isEmpty(value)) {
            return null;
        }
        try {
            int n = Integer.parseInt(value.trim());
            return n > 0 ? n : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Object jdbcValueToJackson(Object value) throws Exception {
        if (value == null) {
            return null;
        }
        if (value instanceof java.sql.Clob) {
            java.sql.Clob clob = (java.sql.Clob) value;
            return clob.getSubString(1, (int) clob.length());
        }
        if (value instanceof java.sql.Blob) {
            java.sql.Blob blob = (java.sql.Blob) value;
            return blob.getBytes(1, (int) blob.length());
        }
        if (value instanceof java.io.Reader) {
            java.io.Reader reader = (java.io.Reader) value;
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[4096];
            int len;
            while ((len = reader.read(buf)) != -1) {
                sb.append(buf, 0, len);
            }
            return sb.toString();
        }
        return value;
    }

    public String buildDataExportUrl(String name, String data) {
        int id = aiMapper.insertConversationData(name, data);
        String url = HttpUrl.build()
                .setUri(AIConstant.CONTROLLER_AI_EXPORT_UI)
                .setParams(new HttpParam(AIConstant.PARAM_ID, String.valueOf(id)))
                .toUrl();
        url = OpenLinkBuilder.build(url).setProperty(AIConstant.COLUMN_TITLE, "").setTarget(OpenLink.TARGET_DIALOG).toLinkFunction();
        return url;

    }

}