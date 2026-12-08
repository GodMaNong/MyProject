package com.apexinfo.livecloud.server.plugins.product.ai.agent.service;

import com.apex.form.*;
import com.apex.form.context.ContextAuthenticator;
import com.apex.form.context.PageContextException;
import com.apex.form.context.PageModeContext;
import com.apex.form.context.PageModeManager;
import com.apex.form.context.condition.WhereCondition;
import com.apex.form.operate.EventContextConfig;
import com.apex.form.operate.EventContextCreator;
import com.apex.form.permission.ObjectPermission;
import com.apex.form.ui.render.RenderException;
import com.apex.form.util.ObjectUtil;
import com.apex.livebos.ui.react.control.ObjectModelRender;
import com.apex.livebos.ui.react.grid.GridRecord;
import com.apex.livebos.ui.react.model.DefaultObjectModel;
import com.apex.livebos.ui.react.operate.ReactOptionGridRender;
import com.apex.livebos.uri.OperHyperLink;
import com.apex.util.ApexRowSet;
import com.apex.util.F;
import com.apexinfo.livecloud.common.util.JsonObjectUtil;
import com.apexinfo.livecloud.common.util.Util;
import com.apexinfo.livecloud.server.common.*;
import com.apexinfo.livecloud.server.core.Core;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.Util.Base64ImageUtils;
import com.apexinfo.livecloud.server.plugins.product.ai.Util.FunctionUtil;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.AbstractAgentService;
import com.apexinfo.livecloud.server.plugins.product.ai.model.AgentModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.ContentItem;
import com.apexinfo.livecloud.server.plugins.product.ai.model.SessionRecordData;
import com.apexinfo.livecloud.server.plugins.product.ai.model.studio.AIAgent;
import com.apexinfo.livecloud.server.plugins.product.ai.model.studio.AIAgentParam;
import com.apexinfo.livecloud.server.plugins.product.ai.model.studio.AIObjectTable;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIService;
import org.apache.log4j.Logger;

import javax.servlet.http.HttpServletRequest;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName OAAgentService
 * @date 2025/3/11 11:46
 * @Description: todo
 */
public class FileExtractionAssistantAgentService extends AbstractAgentService {
    private static final Logger logger = Logger.getLogger(FileExtractionAssistantAgentService.class);
    @Override
    public AgentModel buildAgentModel() {
        return new AgentModel(AIConstant.PARAM_FILE_CODE,
                "文件提取助手",
                "文件提取助手",
                ContextUtil.getContextPath() + AIConstant.PARAM_AI_DEFAULT_AI);
    }

    @Override
    public String initMessage(String message) {
        User user = ContextUtil.getUser();
        AIAgent aiAgent = null;
        try {
            if (!Util.isEmpty(message)){
                aiAgent = JsonObjectUtil.toObject(message, AIAgent.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (aiAgent == null){
            HttpServletRequest request = ContextUtil.getRequest();
            aiAgent = (AIAgent) request.getSession().getAttribute(AIConstant.PARAM_FILE_CODE);
        }
        if (aiAgent == null){
            return "文件提取助手";
        }

        try {
            if (aiAgent.getObjectTableList() == null){
                return JsonObjectUtil.toJson(aiAgent);
            }
            for (AIObjectTable aiObjectTable : aiAgent.getObjectTableList()){
                if (aiObjectTable.getParams() == null){
                    continue;
                }

                FormBuilder fb = FormBuilder.create(aiObjectTable.getTable());
                FormObject object = fb.getFormObject(aiObjectTable.getId().toString());

                for (AIAgentParam aiAgentParam : aiObjectTable.getParams()){
                    Column column = object.getColumn(aiAgentParam.getName());
                    processColumn(column, aiAgentParam, user);
                }
            }
            return JsonObjectUtil.toJson(aiAgent);
        } catch (Exception e) {
            try {
                return JsonObjectUtil.toJson(aiAgent);
            } catch (Exception ex) {
                return "文件提取助手";
            }
        }
    }

    private void processColumn(Column column, AIAgentParam param, User user) throws Exception {
        switch (column.getDataType()) {
            //选择项
            case Column.TYPE_SELECT:
            case Column.TYPE_MULTI_SELECT:
            case Column.TYPE_BITAND_SELECT: {
                processSelectOptions(column, param);
                break;
            }
            //关联对象
            case Column.TYPE_REFOBJ:
            case Column.TYPE_MULTI_REFOBJ: {
                if (column.getControl() == 5) {
                    processRefObjOptions(column, param, user);
                }
                break;
            }
            case Column.TYPE_HYPOOBJ: {
                if (param.getSubTable() != null && param.getSubTable().getParams() != null){
                    FormObject formObject = column.getRefObj();
                    for (AIAgentParam subParam : param.getSubTable().getParams()){
                        Column objectColumn = formObject.getColumn(subParam.getName());
                        processColumn(objectColumn, subParam, user);
                    }
                }
                break;
            }
        }
    }

    private void processSelectOptions(Column column, AIAgentParam param) {
        List<String> opItems = new LinkedList<>();
        for (Iterator<OptionItem> it = column.getInputOptionManager().getItems(); it.hasNext();) {
            OptionItem opItm = it.next();
            opItems.add(opItm.getValue() + "|" + opItm.getNote());
        }
        param.setValueRange(String.join(";", opItems));
    }

    private void processRefObjOptions(Column column, AIAgentParam param, User user) throws Exception {
        List<String> opItems = new LinkedList<>();

        FormObject refObj = column.getRefObj();
        DefaultObjectModel model = new ObjectModelRender(user, column.getRefObj()).getObjectItemModel(column.getRefTable(),
                refObj);
        ReactOptionGridRender reactOptionGridRender = createGridRender(ContextUtil.getRequest(), column.getRefObj(), column);
        for (GridRecord gridRecord : reactOptionGridRender.getRecords()){
            String idCol = gridRecord.get(model.getIdCol()).toString();
            String display = gridRecord.get(model.getDisplayCol()).toString();
            opItems.add(idCol + "|" + display);
        }
        param.setValueRange(String.join(";", opItems));
    }

    /**
     * 可以根据用户信息，初始化提示词
     * @param user
     * @return
     */
    @Override
    public Map<String, String> initPromptMap(User user, String bonusData) {
        Map<String, String> map = new HashMap<>();

        AIAgent aiAgent = null;
        try {
            if (!Util.isEmpty(bonusData)){
                aiAgent = JsonObjectUtil.toObject(bonusData, AIAgent.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (aiAgent == null){
            HttpServletRequest request = ContextUtil.getRequest();
            aiAgent = (AIAgent) request.getSession().getAttribute(AIConstant.PARAM_FILE_CODE);
        }
//        HttpServletRequest request = ContextUtil.getRequest();
//        AIAgent aiAgent = (AIAgent) request.getSession().getAttribute(AIConstant.PARAM_FILE_CODE);
        if (aiAgent.getParams() != null){
            map.putAll(aiAgent.getParams());
        }
        return map;
    }

    @Override
    public List<SessionRecordData> initSessionRecordData(){
        HttpServletRequest request = ContextUtil.getRequest();
        AIAgent aiAgent = (AIAgent) request.getSession().getAttribute(AIConstant.PARAM_FILE_CODE);
        List<SessionRecordData> sessionRecordData = new LinkedList<>();
        sessionRecordData.add(new SessionRecordData(aiAgent.getMessage(), 0));
        return sessionRecordData;
    }

    @Override
    public List<ContentItem> buildAttachContent(User user, String message){
        AIAgent aiAgent = null;
        try {
            if (!Util.isEmpty(message)){
                aiAgent = JsonObjectUtil.toObject(message, AIAgent.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (aiAgent == null){
            HttpServletRequest request = ContextUtil.getRequest();
            aiAgent = (AIAgent) request.getSession().getAttribute(AIConstant.PARAM_FILE_CODE);
        }

        List<ContentItem> contentItemList = new LinkedList<>();
        if (aiAgent == null || aiAgent.getObjectTableList() == null){
            return null;
        }
        for(AIObjectTable aiObjectTable : aiAgent.getObjectTableList()){
            if (aiObjectTable.getFiles() == null || aiObjectTable.getFiles().size() == 0){
                continue;
            }
            try {
                FormBuilder fb = FormBuilder.create(aiObjectTable.getTable());
                FormObject object = fb.getFormObject(aiObjectTable.getId().toString());
                for (String file : aiObjectTable.getFiles()){
                    Column column = object.getColumn(file);
                    if (column == null || !column.isDocument()){
                        continue;
                    }
                    DocumentInfo documentInfo = column.loadDocument(true);
                    if (documentInfo instanceof MultiDocumentInfo) {
                        MultiDocumentInfo mulInfo = (MultiDocumentInfo) documentInfo;
                        List<DocEntry> entries = mulInfo.getEntries();
                        for (DocEntry entry : entries) {
                            String data = AIService.getInstance().processDocumentEntry(entry);
                            if (Util.isEmpty(data)) {
                                continue;
                            }
                            contentItemList.add(AIService.getInstance().buildContentItem(entry.getFilename(), data));
                        }
                    } else {
                        String data = processSingleDocument(documentInfo);
                        contentItemList.add(AIService.getInstance().buildContentItem(documentInfo.getFilename(), data));
                    }
                }
            } catch (SQLException e) {
                logger.error(e,e);
                e.printStackTrace();
            }
        }
        return contentItemList;
    }


    @Override
    public String processFunction(String function, User user, AtomicReference<StringBuilder> dataAccumulator) throws Exception {
        UserContext.getContext().setUser(user);
        StringBuilder text = new StringBuilder();
        String token = Util.getRandomID();
        try {
            function = FunctionUtil.removeSingleLineComments(function);
            UserContext.getContext().setUser(user);

            AIAgent aiAgent = JsonObjectUtil.toObject(function, AIAgent.class);

            text.append("<div style=\"color:var(--text-primary) !important;\">");

            if (aiAgent.getObjectTableList() == null || aiAgent.getObjectTableList().isEmpty()) {
                return JsonObjectUtil.toJson(aiAgent);
            }

            for (AIObjectTable aiObjectTable : aiAgent.getObjectTableList()) {
                FormBuilder fb = FormBuilder.create(aiObjectTable.getTable());
                // 生成查看链接（JS方法）
                Map<String, String> map = new HashMap<>();
                FormObject object = null;
                if (aiObjectTable.getId() == null || Util.isEmpty(aiObjectTable.getId().toString())) {
                    object = fb.getFormObject();
                } else {
                    object = fb.getFormObject(aiObjectTable.getId().toString());
                    map.put(aiObjectTable.getIdField(), aiObjectTable.getId().toString());
                }

                // 字段渲染
                for (AIAgentParam aiAgentParam : aiObjectTable.getParams()) {
                    Column column = object.getColumn(aiAgentParam.getName());
                    if (column == null){
                        continue;
                    }
                    map.put(column.getName(), aiAgentParam.getValue());
                }

                String closeUrl = HttpUrl.build()
                        .setServerUrl(Core.getHelper().getServerUrl())
                        .setNeedContextPath(true)
                        .setUri(AIConstant.JSP_CLOSE)
                        .toUrl();
                map.put(OperHyperLink.PARAM_RETURL, closeUrl);
                String viewUrl = LBUtil.getOperHyperLink(aiObjectTable.getTable(), "View", map);

                if (isControl()) {
                    viewUrl = getHttpUrl() + viewUrl;
                    viewUrl = OpenLinkBuilder.build(viewUrl).setProperty(AIConstant.COLUMN_TITLE, object.getDescirbe()).setTarget(OpenLink.TARGET_NEW_WINDOW2).toLinkFunction();
                } else {
                    viewUrl = OpenLinkBuilder.build(viewUrl).setProperty(AIConstant.COLUMN_TITLE, object.getDescirbe()).setTarget(OpenLink.TARGET_DIALOG).toLinkFunction();
                }

                // 表单卡片 + 标题直接绑定 onclick
                StringBuilder formCard = new StringBuilder();
                formCard.append("<div class=\"form\" style=\"border: 1px solid var(--border); background: var(--dark-screen-input-bg, #fff); padding: 0.8rem; border-radius: 8px; margin: 8px 0; display: flex; flex-direction: column; gap: 1rem; box-shadow: 0 1px 6px rgba(0,0,0,0.06);\">");

                // 关键：onclick 直接放查看方法，完美生效
                formCard.append("<div onclick=\"" + viewUrl + "\" style=\"font-size: 1rem; font-weight: 600; color: var(--text-primary); cursor: pointer; display: flex; align-items: center; gap: 6px;\">")
                        .append("《").append(object.getDescirbe()).append("》")
                        .append("<span style=\"color:#999; font-size:12px; font-weight:normal;\">（点击查看）</span>")
                        .append("</div>");

                // 字段渲染
                for (AIAgentParam aiAgentParam : aiObjectTable.getParams()) {
                    if (!aiAgentParam.isShow()) {
                        continue;
                    }
                    if (aiAgentParam.getSubTable() != null && aiAgentParam.getSubTable().getParams() != null){
                        Column column = object.getColumn(aiAgentParam.getName());
                        for (AIAgentParam aiAgentParam1 : aiAgentParam.getSubTable().getParams()){
                            map.put(aiAgentParam1.getName(), aiAgentParam1.getValue());
                            FormObject formObject = column.getRefObj();
                            Column column1 = formObject.getColumn(aiAgentParam1.getName());
                            column1.setValue(aiAgentParam1.getValue());
                            map.put(column1.getName(), aiAgentParam1.getValue());
                            formCard.append("<div class=\"field\" style=\"display: flex; gap: 0.75rem; align-items: flex-start; min-height: 2rem;\">")
                                    .append("<div class=\"label\" style=\"width: 70px; min-width: 70px; text-align: right; font-weight: 500; padding-top: 0.25rem; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;\">").append(column1.getLabel()).append(":</div>")
                                    .append("<div class=\"content\" style=\"flex: 1; background: var(--dark-screen-active-bg, #F7F9FC); border: 1px solid var(--dark-screen-divider, #E8ECF1); padding: 0.5rem 0.75rem; border-radius: 6px; word-wrap: break-word; white-space: pre-wrap; word-break: break-all; min-height: 32px; line-height: 1.4;\">").append(column1.getDisplay()).append("</div>")
                                    .append("</div>");
                        }
                    }else {
                        map.put(aiAgentParam.getName(), aiAgentParam.getValue());
                        Column column = object.getColumn(aiAgentParam.getName());
                        column.setValue(aiAgentParam.getValue());
                        map.put(column.getName(), aiAgentParam.getValue());

                        formCard.append("<div class=\"field\" style=\"display: flex; gap: 0.75rem; align-items: flex-start; min-height: 2rem;\">")
                                .append("<div class=\"label\" style=\"width: 70px; min-width: 70px; text-align: right; font-weight: 500; padding-top: 0.25rem; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;\">").append(column.getLabel()).append(":</div>")
                                .append("<div class=\"content\" style=\"flex: 1; background: var(--dark-screen-active-bg, #F7F9FC); border: 1px solid var(--dark-screen-divider, #E8ECF1); padding: 0.5rem 0.75rem; border-radius: 6px; word-wrap: break-word; white-space: pre-wrap; word-break: break-all; min-height: 32px; line-height: 1.4;\">").append(column.getDisplay()).append("</div>")
                                .append("</div>");
                    }
                }

                formCard.append("</div>");
                text.append(formCard);
            }

            // 底部统一按钮
            String usedUrl = HttpUrl.build()
                    .setUri(AIConstant.PARAM_URL_OPERATE)
                    .setParams(new HttpParam(AIConstant.PARAM_EVENT, AIConstant.PARAM_UPDATE_CONFIG),
                            new HttpParam(AIConstant.PARAM_TOKEN, token),
                            new HttpParam(AIConstant.PARAM_AGENT, AIConstant.PARAM_FILE_CODE))
                    .toUrl();
            text.append("<div style=\"margin-top: 1.2rem; padding-top: 1rem; border-top: 1px solid var(--border, #eee); display: flex; justify-content: flex-end; gap: 0.5rem;\">")
                    .append("<button class=\"LiveCloud_audit_button\" onclick=\"")
                    .append("const apiUrl = '").append(usedUrl).append("';")
                    .append("fetch(apiUrl)")
                    .append("  .then(response => {")
                    .append("    const dom = document.getElementsByClassName('lb-LBRefreshButton-root');")
                    .append("    if (dom?.length > 0) dom[0].click();")
                    .append("    document.querySelectorAll('.LiveCloud_audit_button').forEach(btn => btn.style.display = 'none');")
                    .append("    document.querySelectorAll('.Completed_button').forEach(btn => btn.style.display = 'inline-block');")
                    .append("  })")
                    .append("  .catch(error => {})\"")
                    .append("style=\"background: var(--primary-main); border: 1px solid var(--primary-main); color: #ffffff; padding: 0 16px; height: 36px; border-radius: 6px; cursor: pointer; font-size: 0.9rem;\">确认提取</button>")
                    .append("<button class=\"Completed_button\" style=\"display: none; background: var(--primary-main); border: 1px solid var(--primary-main); color: #ffffff; padding: 0 16px; height: 36px; border-radius: 6px; cursor: pointer; font-size: 0.9rem;\">已完成</button>")
                    .append("</div>");

            text.append("</div>");
            AIService.getInstance().putCacheStorage(token, aiAgent);
            return wrapWithHtmlTags(text.toString());

        } catch (Exception e) {
            logger.error("渲染AI表单异常", e);
            e.printStackTrace();
            return "<div style='color:red; padding:12px;'>渲染失败：" + e.getMessage() + "</div>";
        }
    }


    @Override
    public void parseAIMessage(User user, String message) {
        try {
            AIAgent aiAgent = JsonObjectUtil.toObject(message, AIAgent.class);
            AIService.getInstance().processDocumentEntry(aiAgent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 处理单附件的方法
     * @param documentInfo
     */
    private String processSingleDocument(DocumentInfo documentInfo) {
        try (InputStream inputStream = documentInfo.getInputStream()) {
            if (inputStream != null) {
                return Base64ImageUtils.inputStreamToBase64(inputStream, documentInfo.getFilename());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    ReactOptionGridRender createGridRender(HttpServletRequest req, FormObject refobj, Column fireOptCol) throws PageContextException, SQLException, RenderException {
        refobj = this.miniobj(refobj);
        PageModeContext refcontext = this.getRefContext(req, refobj, fireOptCol);
        int pageNo = 1;
        int pageRows = Integer.MAX_VALUE;
        ReactOptionGridRender var25;
        try {
            StringBuffer sbWhere = new StringBuffer();
            sbWhere.append(fireOptCol.getOptionFilterCondition());
            WhereCondition wherecondition = new WhereCondition(sbWhere.toString());
            refcontext.putCondition(wherecondition);
            ApexRowSet rset = refcontext.query(pageNo, pageRows);
            try {
                if (F.toBoolean(SystemConfig.INSTANCE.getSysParam("system.column.opt.refresh", "true"))) {
                    fireOptCol.getInputOptionManager().putItems(rset, false);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            ReactOptionGridRender gridRender = new ReactOptionGridRender(refobj, rset, refcontext);
            gridRender.init();
            gridRender.setMoreInfo(true);
            gridRender.setPageNo(pageNo);
            gridRender.setPageSize(pageRows);
            var25 = gridRender;
        } finally {
            refcontext.setPageRows(pageRows);
        }

        return var25;
    }
    protected PageModeContext getRefContext(HttpServletRequest req, FormObject refobj, Column column) throws PageContextException, SQLException {
        PageModeManager manager = PageModeManager.getPageManager(req);
        String alias = "DropOptListEx." + column.getName() + "." + refobj.getName() + "." + this.hashCode();
        PageModeContext refcontext = manager.getContext(alias);
        if (refcontext == null) {
            refcontext = manager.createContext(req, refobj.getName(), alias, EventContextCreator.getInstance(), EventContextConfig.getInstance(), (ContextAuthenticator)null);
            refcontext.setFmObject(refobj);
            refobj.setMasterDataScopeInfoEnable(true);
            manager.putContext(refcontext);
        }
        return refcontext;
    }
    protected FormObject miniobj(FormObject fmObj) {
        FormObject miniobj = FormBuilder.cloneFormObject(fmObj);
        Iterator it = miniobj.getColumns();
        Column codecol = miniobj.getCodeColumn();
        Column discol = miniobj.getDisplayColumn();
        Column idcol = miniobj.getIdentifier();

        while(it.hasNext()) {
            Column col = (Column)it.next();
            if (!col.isSign() && codecol != col && discol != col && idcol != col && !fmObj.getDisplayColumnNames().contains(col.getName())) {
                col.setHidden(true);
            }
        }

        miniobj.setProperties(73, (String[])null);
        miniobj.setProperties(3, (String[])null);
        if ((miniobj.getAttribute() & 1073741824) != 0 && miniobj.getObjectPermission() == null) {
            try {
                ObjectPermission var9 = UserContext.getContext().getUser().getObjectPermission(ObjectUtil.getPermissionName(miniobj));
            } catch (Exception var8) {

            }
        }

        return miniobj;
    }
}
