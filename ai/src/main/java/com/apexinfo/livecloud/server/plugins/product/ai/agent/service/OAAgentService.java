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
import com.apex.workflow.WorkTask;
import com.apex.workflow.WorkflowProfile;
import com.apexinfo.livecloud.common.util.JsonObjectUtil;
import com.apexinfo.livecloud.common.util.Util;
import com.apexinfo.livecloud.server.common.*;
import com.apexinfo.livecloud.server.core.Core;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.Util.FunctionUtil;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.AbstractAgentService;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.WorkflowModel;
import com.apexinfo.livecloud.server.plugins.product.ai.mapper.AIMapper;
import com.apexinfo.livecloud.server.plugins.product.ai.mapper.impl.AIMapperImpl;
import com.apexinfo.livecloud.server.plugins.product.ai.model.AgentModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.FunctionCallRequest;
import com.apexinfo.livecloud.server.plugins.product.ai.model.ObjectInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.log4j.Logger;

import javax.servlet.http.HttpServletRequest;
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
public class OAAgentService extends AbstractAgentService {
    private static final Logger logger = Logger.getLogger(OAAgentService.class);
    private final static String OA_AGENT_SERVICE_PARAM = "workflowName";
    @Override
    public AgentModel buildAgentModel() {
        return new AgentModel(AIConstant.PARAM_OA_CODE,
                AIConstant.I18N_OA_ASSISTANT,
                AIConstant.I18N_OA_ASSISTANT_DESCRIPTION,
                ContextUtil.getContextPath() + AIConstant.PARAM_AI_DEFAULT_AI);
    }

    /**
     * 可以根据用户信息，初始化提示词
     * @param user
     * @return
     */
    @Override
    public Map<String, String> initPromptMap(User user, String bonusData) {
        Map<String, String> promptMap = new HashMap<>();
        List<WorkflowProfile> workflowProfiles = WorkTask.getMyWorkflowDescribes(user);
        StringBuilder functionBuilder = new StringBuilder();

        for (WorkflowProfile workflowProfile : workflowProfiles){
            functionBuilder.append(workflowProfile.getDescribe()+ "：" + workflowProfile.getName() + "\n");
        }
        promptMap.put(OA_AGENT_SERVICE_PARAM, functionBuilder.toString());
        return promptMap;
    }

    @Override
    public String processFunction(String function, User user, AtomicReference<StringBuilder> dataAccumulator) throws Exception {
//        emitProgress("正在处理函数...");
        //睡眠10秒
//        Thread.sleep(10000L);


//        buildSendMessageAndEmit("测试数据输出", user, "AI_DEMO");
//        emitProgress("函数处理完成");
//        emitProgress("正在构建数据...");

        //去掉AI出现//的注释
        function = FunctionUtil.removeSingleLineComments(function);
        UserContext.getContext().setUser(user);
        ObjectMapper objectMapper = new ObjectMapper();
        FunctionCallRequest functionCallRequest = objectMapper.readValue(function, FunctionCallRequest.class);
        String formType = (String) functionCallRequest.getArguments().get("formType");
        String message = "用户名称:" + user.getUserName() + "\n---\n" +"当前时间:" + TimeUtil.toString(new Date(), TimeUtil.YYYY_MM_DD_HH_mm_ss) + "\n---\n" +  "消息:" +(String) functionCallRequest.getArguments().get("message");
//        Map<String, Object> fields = (Map<String, Object>) functionCallRequest.getArguments().get("fields");
        AIMapper aiMapper = new AIMapperImpl();
        String objectName = null;
        ObjectInfo objectInfo = aiMapper.queryModel(formType);
        if (objectInfo == null){
            objectName = formType;
        }else {
            objectName = objectInfo.getObjectCode();
        }
        FormBuilder fb = FormBuilder.create(objectName);
        FormObject object = fb.getFormObject();
        Map<String, List<WorkflowModel>> fields = new HashMap<>();
        Map<String, Object> map = new HashMap<>();
        for (Column column : object.getAllColumns()){
            try {
                if (column.isHidden()){
                    continue;
                }
                switch (column.getDataType()) {
                    //时间类型
                    case Column.TYPE_DATETIME:
                    case Column.TYPE_DATE_NUMBER:
                    case Column.TYPE_MONTH_NUMBER:
    //                case Column.TYPE_NUMBER:
                    case Column.TYPE_TIME: {
                        map.put(column.getName(), column.getLabel() + ",格式类型: " + getDatePattern(column));
                        break;
                    }
                    //选择项
                    case Column.TYPE_SELECT:
                    case Column.TYPE_MULTI_SELECT:
                    case Column.TYPE_BITAND_SELECT: {
                        StringBuilder stringBuilder = new StringBuilder();
                        List<WorkflowModel> workflowModels = new LinkedList<>();
                        for (Iterator<OptionItem> it = column.getInputOptionManager().getItems(); it.hasNext();) {
                            OptionItem opItm = it.next();
                            if (stringBuilder.length() > 0){
                                stringBuilder.append("、");
                            }
                            stringBuilder.append(opItm.getValue()+"|" + opItm.getNote());
                            workflowModels.add(new WorkflowModel(opItm.getValue(), opItm.getNote()));
                        }
                        fields.put(column.getName(), workflowModels);
                        map.put(column.getName(), column.getLabel() + ",选择项: " + stringBuilder.toString());
                        break;
                    }
                    //关联对象
                    case Column.TYPE_REFOBJ:
                    case Column.TYPE_MULTI_REFOBJ: {
                        if (column.getControl() == 5){
                            List<WorkflowModel> workflowModels = new LinkedList<>();
                            StringBuilder stringBuilder = new StringBuilder();
                            FormObject refObj = column.getRefObj();
                            DefaultObjectModel model = new ObjectModelRender(user, column.getRefObj()).getObjectItemModel(column.getRefTable(),
                                    refObj);
                            ReactOptionGridRender reactOptionGridRender = createGridRender(ContextUtil.getRequest(), column.getRefObj(), column);
                            for (GridRecord gridRecord : reactOptionGridRender.getRecords()){
                                if (stringBuilder.length() > 0){
                                    stringBuilder.append("、");
                                }
                                String idCol = gridRecord.get(model.getIdCol()).toString();
                                String display = gridRecord.get(model.getDisplayCol()).toString();
                                workflowModels.add(new WorkflowModel(idCol, display));
                                stringBuilder.append(idCol+ "|" + display);
                            }
                            fields.put(column.getName(), workflowModels);
                            map.put(column.getName(), column.getLabel() + ",选择项: " + stringBuilder.toString());
                        }else {
                            map.put(column.getName(), column.getLabel());
                        }

                    }
                    break;
                    //表格
                    case Column.TYPE_HYPOOBJ:
                    case Column.TYPE_TEMPLET_GRID:
                        map.put(column.getName(), column.getLabel());
                        break;
                    //布尔型
                    case Column.TYPE_BOOLEAN: {
                        map.put(column.getName(), column.getLabel());
                    }
    //                break;
                    default:
                        map.put(column.getName(), column.getLabel());
                        break;
                }
            } catch (Exception e) {
                logger.error(column.getName() + column.getDataType() + column.getLabel());
                logger.error(column.getDataType());
                logger.error(column.getLabel());
                logger.error("AI调用函数错误：" + e.getMessage());
            }
        }
        functionCallRequest.getArguments().put("fields", map);
        String newFiled = JsonObjectUtil.mapper.writeValueAsString(functionCallRequest);
        message = String.format("请根据以下提供的信息，按照指定格式进行智能转化并输出\n'%s'\n请将上述信息转化适配为以下格式：请将上述信息转化适配为以下格式:\n" +
                "            ===FUNCTION_START===\n" +
                "%s" +
                "            ===FUNCTION_END===" + "\n 特别说明：\n" +
                "对于时间相关字段，请严格按照指定的格式，将原始消息中的时间准确转化填写。\n" +
                "对于具有选择项的字段,请根据原始消息内容，准确选择并填写对应的选项值,不要输出中文；若原始消息中无对应内容，则填充空值即可。注意：上班时间为，上午: 08:00-12:00, 下午: 14:00-18:00, 注意时间如果从下午开始，那么将持续到第二天上午结束才是一天，一天半代表到第二天结束，以此类推时间关系", message, newFiled);

        logger.error("二次数据为***" + message + "***");
        String functionJson = buildSendMessage(message, "请直接给出最终答案，不要解释思路，不要展示任何过程。注意函数必须以===FUNCTION_START===开头和===FUNCTION_END===结尾，没有数据也要显示格式，默认值直接为空就好了", user, AIConstant.PARAM_OA_CODE);
        logger.error("二次数据为***" + functionJson + "***");
        try {
            dataAccumulator.get().append(JsonObjectUtil.toJson(functionJson));
        } catch (Exception e) {
            e.printStackTrace();
        }
        String result = buildRecord(fields, formType, objectInfo, object, functionJson);
        return result;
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

    /**
     * 构建流程表单结构
     * @param object
     * @param objectInfo
     * @param formObject
     * @param functionJson
     * @throws Exception
     */
    private String buildRecord(Map<String, List<WorkflowModel>> field, String object, ObjectInfo objectInfo, FormObject formObject, String functionJson) throws Exception {
        String title = "发起流程";
        if (objectInfo != null){
            title = objectInfo.getDescribe();
        }

        StringBuilder text = new StringBuilder();
//        text.append("<div >");
        text.append( "<div style=\" color:var(--text-primary) !important;\">" );

        String topTitle = "<div class=\"form\" style=\"border: 1px solid var(--border); background: var(--dark-screen-input-bg, #fff);padding: 0.6rem;border-radius: 6px; margin: 5px; display: flex; flex-direction: column; gap: 1rem;box-shadow: 0px 1px 9px rgba(0,0,0,.1);\n" + "\">" +
                "<div class=\"hint\" style=\"\n" +
                "    width: 100%;\n" +
                "    display: flex;\n" +
                "    font-size: 1rem;\n" +
                "    /* justify-content: flex-end; */\n" +
                "    font-weight: bold;\n" +
                "\">《"+ title + "》</div>";
        text.append(topTitle);

        FunctionCallRequest functionCallRequest = JsonObjectUtil.toObject(functionJson, FunctionCallRequest.class);
        Map<String, Object> fields = (Map<String, Object>) functionCallRequest.getArguments().get("fields");
        Map<String, String> map = new LinkedHashMap<>();
        Map<String, Object> displayMap = new LinkedHashMap<>();
        for (Column column : formObject.getAllColumns()){
            if (column.isHidden()){
                continue;
            }
            if (fields.get(column.getName()) != null && !Util.isEmpty(fields.get(column.getName()).toString())){
                switch (column.getDataType()) {
                    //选择项
                    case Column.TYPE_SELECT:
                    case Column.TYPE_MULTI_SELECT:
                    case Column.TYPE_BITAND_SELECT: {
                        WorkflowModel workflowModel = buildWorkflowModel(column.getName(), field, fields.get(column.getName()).toString());
                        if (workflowModel != null){
                            map.put(column.getName(), workflowModel.getName());
                            displayMap.put(column.getName(), workflowModel.getDescription());
                        }else {
                            map.put(column.getName(), fields.get(column.getName()).toString());
                            displayMap.put(column.getName(), fields.get(column.getName()));
                        }
                        break;
                    }
                    //关联对象
                    case Column.TYPE_REFOBJ:
                    case Column.TYPE_MULTI_REFOBJ: {
                        if (column.getControl() == 5){
                            WorkflowModel workflowModel = buildWorkflowModel(column.getName(), field, fields.get(column.getName()).toString());
                            if (workflowModel != null){
                                map.put(column.getName(), workflowModel.getName());
                                displayMap.put(column.getName(), workflowModel.getDescription());
                            }else {
                                map.put(column.getName(), fields.get(column.getName()).toString());
                                displayMap.put(column.getName(), fields.get(column.getName()));
                            }
                        }else {
                            map.put(column.getName(), fields.get(column.getName()).toString());
                            displayMap.put(column.getName(), fields.get(column.getName()));
                        }
                    }
                    break;
                    default:
                        map.put(column.getName(), fields.get(column.getName()).toString());
                        displayMap.put(column.getName(), fields.get(column.getName()));
                        break;
                }
            }
        }
        String closeUrl = HttpUrl.build().setServerUrl(Core.getHelper().getServerUrl()).setNeedContextPath(true).setUri(AIConstant.JSP_CLOSE).toUrl();
        map.put(OperHyperLink.PARAM_RETURL, closeUrl);
        String url =  LBUtil.startWorkflow(object, map, false);
        if (isControl()){
            url = getHttpUrl() + url;
            url = OpenLinkBuilder.build(url).setProperty(AIConstant.COLUMN_TITLE, title).setTarget(OpenLink.TARGET_NEW_WINDOW2).toLinkFunction();
        }else{
            url = OpenLinkBuilder.build(url).setProperty(AIConstant.COLUMN_TITLE, title).setTarget(OpenLink.TARGET_DIALOG).toLinkFunction();
        }

        for (String key : displayMap.keySet()){
            Column column = formObject.getColumn(key);
            String value = (String) displayMap.get(key);
            text.append( "<div class=\"field\" style=\" display: flex; gap: .5rem;align-items: center; height: 2rem;\">" +
                    "<div class=\"label\" style=\" width: 65px; min-width: 50px;text-align: right;height: 100%;padding-top: .5rem;white-space: pre;align-items: center;ustify-content: flex-end;overflow: hidden; white-space  : nowrap; text-overflow: ellipsis;\">"+ column.getLabel() + ":</div>" +
                    "<div class=\"content\" style=\"flex: 1; background: var(--dark-screen-active-bg, #F7F9FC);border: 1px solid var(--dark-screen-divider, #E8ECF1); padding: .5rem;border-radius: 6px;\">"+ value +"</div>" +
                    "</div>");
        }

        text.append( "<div class=\"hint\" style=\"\n" +
                "    width: 100%;\n" +
                "    display: flex;\n" +
                "    justify-content: flex-end;\n" +
                "\">" +
                "<button onclick=\""+ url + "\" class=\"link\" style=\"border: none;margin-right: 10px;cursor: pointer;color: var(--dark-screen-hover-text,#fff);background: var(--dark-screen-btn-bg,var(--primary-main));border-radius: 4px;padding: .5rem;\">查看</button> </div>");
        text.append("</div>");
        text.append( "<span style=\"color: red;\">已为您创建《" + title + "》表单，您可以点击上方查看按钮直接打开表单进行填写</span>");
        return wrapWithHtmlTags(text.toString());
    }

    /**
     * 验证选择项是否对应
     * @param key
     * @param field
     * @param value
     * @return
     */
    private WorkflowModel buildWorkflowModel(String key, Map<String, List<WorkflowModel>> field, String value){
       if (field != null){
           List<WorkflowModel> workflowModels = field.get(key);
           if (workflowModels!= null){
               for (WorkflowModel workflowModel : workflowModels){
                   if (Objects.equals(workflowModel.getDescription(), value)
                           || Objects.equals(workflowModel.getName(), value)
                   || Objects.equals(workflowModel.buildWorkflowContent(),value)){
                       return workflowModel;
                   }
               }
           }
       }
       return null;
    }

    private String getDatePattern(Column column) {
        if (column.getDataType() == Column.TYPE_DATE_NUMBER) {
            return TimeUtil.YYYY_MM_DD;// "Y-m-d"
        } else {
            if (column.getControl() == Column.CTRL_DATEANDTIME || column.getControl() == Column.CTRL_DATEANDTIME_MASKED){
                return TimeUtil.YYYY_MM_DD_HH_mm_ss;// "Y-m-d"
            } else if (column.getControl() == Column.CTRL_DATEANDTIME_SELECTOR){
                return TimeUtil.YYYY_MM_DD_HH_mm;
            } else if (column.getLength() <= 10) {
                return TimeUtil.YYYY_MM_DD_HH_mm_ss;// "Y-m-d"
            } else if (column.getLength() <= 16){
                return TimeUtil.YYYY_MM_DD_HH_mm;
            } else{
                return TimeUtil.YYYY_MM_DD_HH_mm_ss;// "Y-m-d"
            }
        }
    }

}
