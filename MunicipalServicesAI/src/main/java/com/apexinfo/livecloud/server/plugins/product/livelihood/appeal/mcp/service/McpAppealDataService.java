package com.apexinfo.livecloud.server.plugins.product.livelihood.appeal.mcp.service;

import com.apex.form.DataAccess;
import com.apex.util.ApexDao;
import com.apex.util.ApexRowSet;
import com.apex.util.Util;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.apexinfo.livecloud.server.plugins.product.mcp.service.AbstractMcpOperateService;
import org.apache.log4j.Logger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * MCP 工具：执行自定义 SQL 查询并返回 JSON 结果
 *
 * @ClassName: McpAppealDataService
 * @Description: 接收 sql 参数 → ApexDao 查询 → Jackson 序列化为 JSON
 * @Author chr
 * @Date 2026/07/28 17:01
 * @Version 1.0
 */
public class McpAppealDataService extends AbstractMcpOperateService {

    private static final Logger logger = Logger.getLogger(McpAppealDataService.class);

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public String process(HttpServletRequest request, HttpServletResponse response, Map<String, Object> map) {
        StringBuilder functionBuilder = new StringBuilder();
        String sql = map.getOrDefault("sql", "").toString().trim();
        if (!Util.isEmpty(sql)) {
            // 仅允许查询 SQL，其他类型（INSERT / UPDATE / DELETE / DDL 等）直接拒绝
            String upperSql = sql.toUpperCase();
            if (!upperSql.startsWith("SELECT") && !upperSql.startsWith("WITH")) {
                try {
                    functionBuilder.append(OBJECT_MAPPER.writeValueAsString(
                            java.util.Collections.singletonMap("error",
                                    "仅支持 SELECT 查询，不允许执行修改操作")));
                } catch (Exception ignored) {
                    functionBuilder.append("{\"error\":\"仅支持 SELECT 查询，不允许执行修改操作\"}");
                }
                return functionBuilder.toString();
            }
            logger.info("12345诉求智能体查询的sql:" + sql);
            try {
                ApexDao apexDao = new ApexDao();
                apexDao.prepareStatement(sql);
                ApexRowSet rowSet = apexDao.getRowSet(DataAccess.getDataSource());

                ResultSetMetaData meta = rowSet.getMetaData();
                int colCount = meta.getColumnCount();

                List<Map<String, Object>> resultList = new ArrayList<>();
                while (rowSet.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= colCount; i++) {
                        row.put(meta.getColumnLabel(i), jdbcValueToJackson(rowSet.getObject(i)));
                    }
                    resultList.add(row);
                }

                functionBuilder.append(OBJECT_MAPPER.writeValueAsString(resultList));

            } catch (Exception e) {
                try {
                    functionBuilder.append(OBJECT_MAPPER.writeValueAsString(
                            java.util.Collections.singletonMap("error", e.getMessage())));
                } catch (Exception ignored) {
                    functionBuilder.append("{\"error\":\"").append(e.getMessage().replace("\"", "\\\"")).append("\"}");
                }
            }
        } else {
            functionBuilder.append("[]");
        }
        return functionBuilder.toString();
    }

    /**
     * 将 JDBC 类型值转为 Jackson 可序列化的 Java 对象
     */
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
//        if (value instanceof java.io.InputStream) {
//            java.io.InputStream is = (java.io.InputStream) value;
//            return com.apex.util.Util.readBytes(is);
//        }
        return value;
    }
}
