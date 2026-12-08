package com.apexinfo.livecloud.server.plugins.product.ai.model.operate;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName ConversationData
 * @date 2026/7/30 19:34
 * @Description: todo
 */
public class ExportDataPage {
    private int id;
    private String exportType;
    private int count;
    private List<String> fields;

    public ExportDataPage() {
    }

    public ExportDataPage(int id, int count, List<String> fields) {
        this.id = id;
        this.exportType = "pdf;excel";
        this.count = count;
        this.fields = fields;
    }

    public String getExportType() {
        return exportType;
    }

    public void setExportType(String exportType) {
        this.exportType = exportType;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public List<String> getFields() {
        return fields;
    }

    public void setFields(List<String> fields) {
        this.fields = fields;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


}
