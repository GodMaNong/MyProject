package com.apexinfo.livecloud.server.plugins.product.ai.server;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRelation;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.Image;
import org.commonmark.node.Link;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MarkdownToWordConverter {

    /**
     * 将Markdown文本转换为Word文档的字节数组（支持表格）
     * @param markdownText Markdown格式的文本
     * @return Word文档的字节数组
     */
    public static byte[] convertMarkdownToWordBytes(String markdownText) throws IOException {
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // 启用表格扩展
//            List<Extension> extensions = Arrays.asList(TablesExtension.create());
//            Parser parser = Parser.builder().extensions(extensions).build();
            Parser parser = Parser.builder().build();
            // 解析Markdown
            Node documentNode = parser.parse(markdownText);

            // 创建文档访问者来处理节点
            AdvancedDocumentVisitor visitor = new AdvancedDocumentVisitor(document);
            documentNode.accept(visitor);

            // 写入字节数组
            document.write(out);
            return out.toByteArray();
        }
    }

    /**
     * 高级文档访问者，支持更多Markdown特性
     */
    private static class AdvancedDocumentVisitor extends AbstractVisitor {
        private final XWPFDocument document;
        private XWPFParagraph currentParagraph;
        private int listLevel = 0;
        private final List<Boolean> isOrderedList = new ArrayList<>();

        public AdvancedDocumentVisitor(XWPFDocument document) {
            this.document = document;
        }
        @Override
        public void visit(Link link) {
            // 处理链接
            if (currentParagraph == null) {
                currentParagraph = document.createParagraph();
            }

            XWPFRun run = currentParagraph.createRun();
            run.setText(link.getTitle() != null ? link.getTitle() : link.getDestination());

            // 添加超链接
            String linkId = document.getPackagePart().addExternalRelationship(
                    link.getDestination(),
                    XWPFRelation.HYPERLINK.getRelation()
            ).getId();

//            CTHyperlink cthyperlink = run.getCTR();
//            cthyperlink.setId(linkId);
//
//            CTOnOff ctonoff = CTOnOff.Factory.newInstance();
//            cthyperlink.setHistory(ctonoff);

            super.visit(link);
        }

        @Override
        public void visit(Image image) {
            // 处理图片（需要额外实现图片下载和插入逻辑）
            // 这里只是简单处理，实际应用中需要下载图片并插入到Word中
            if (currentParagraph == null) {
                currentParagraph = document.createParagraph();
            }

            XWPFRun run = currentParagraph.createRun();
            run.setText("[图片: " + (image.getTitle() != null ? image.getTitle() : image.getDestination()) + "]");

            super.visit(image);
        }
    }
}