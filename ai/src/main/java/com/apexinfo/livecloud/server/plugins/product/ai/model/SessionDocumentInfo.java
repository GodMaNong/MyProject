package com.apexinfo.livecloud.server.plugins.product.ai.model;

import com.apex.form.DocEntry;

import java.util.List;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName SessionDocumentInfo
 * @date 2026/3/3 10:53
 * @Description: todo
 */
public class SessionDocumentInfo {
    private List<List<String>> items;
    private List<DocEntry> entries;
    private int nextId = 0;
    private String loadEntryId = null;

    public List<List<String>> getItems() {
        return items;
    }

    public void setItems(List<List<String>> items) {
        this.items = items;
    }

    public int getNextId() {
        return nextId;
    }

    public void setNextId(int nextId) {
        this.nextId = nextId;
    }

    public String getLoadEntryId() {
        return loadEntryId;
    }

    public void setLoadEntryId(String loadEntryId) {
        this.loadEntryId = loadEntryId;
    }

    public List<DocEntry> getEntries() {
        return entries;
    }

    public void setEntries(List<DocEntry> entries) {
        this.entries = entries;
    }
}
