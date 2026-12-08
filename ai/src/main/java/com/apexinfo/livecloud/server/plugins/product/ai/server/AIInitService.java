package com.apexinfo.livecloud.server.plugins.product.ai.server;

import com.apex.form.*;
import com.apexinfo.livecloud.common.util.JsonObjectUtil;
import com.apexinfo.livecloud.common.util.Util;
import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.common.LBUtil;
import com.apexinfo.livecloud.server.common.exporter.Response;
import com.apexinfo.livecloud.server.core.param.ParamConfig;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.Util.HttpUtils;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.AgentConfigModel;
import com.apexinfo.livecloud.server.plugins.product.ai.mapper.impl.AIMapperImpl;
import com.apexinfo.livecloud.server.plugins.product.ai.model.AgentModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.unifyApi.AgentControlModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.unifyApi.AgentFile;
import com.apexinfo.livecloud.server.plugins.product.unify.config.service.ClientService;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItem;
import org.apache.log4j.Logger;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.commons.CommonsMultipartFile;

import java.util.List;
import java.util.Objects;


/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName AIService
 * @date 2025/2/17 12:01
 * @Description: AI服务控制类
 */
public class AIInitService extends AIService{
    private static AIInitService instance = null;
    private static final Logger logger = Logger.getLogger(AIInitService.class);
    private static final String FILE_TABLE_AGENT_CONFIG = "T_AI_AgentConfig";
    private static final String FIELD_PICTURE = "FPicture";
    private static final String FIELD_CODE = "FCode";
    private static final String FIELD_ID = "ID";
    private static final String FIELD_MDS = "FMd5";


    public static AIInitService getInstance() {
        if (instance == null) {
            instance = new AIInitService();
        }
        return instance;
    }

    protected AIInitService() {
        init();
    }

    private void init() {
        aiMapper = new AIMapperImpl();
    }



    public void initPicture(List<AgentModel> agentModelList){
        if (agentModelList == null){
            return;
        }

        List<AgentConfigModel> agentConfigModels = aiMapper.getAgentConfigs();
        for (AgentModel agentModel : agentModelList) {
            try {
                if (Util.isEmpty(agentModel.getPictureMd5())){
                    agentModel.setPicture(ContextUtil.getContextPath() + AIConstant.PARAM_AI_DEFAULT_AI);
                    continue;
                }
                AgentConfigModel agentConfigModel = getAgentConfigModelByCode(agentModel.getCode(), agentConfigModels);
                //不存在，需要新增
                if (agentConfigModel == null){
                    AgentControlModel config = new AgentControlModel(agentModel.getCode(), ClientService.getInstance().getAppId());

                    String response = HttpUtils.post(buildrAgentPictureUrl(), JsonObjectUtil.toJson(config), 10000);
                    Response resp = JsonObjectUtil.toObject(response, Response.class);
                    AgentFile agentFile = JsonObjectUtil.toObject(JsonObjectUtil.mapper.writeValueAsString(resp.getData()), AgentFile.class);
                    FileItem fileItem = new DiskFileItem("file", "application/octet-stream", false, agentFile.getFileName(), 10240, null);
                    fileItem.getOutputStream().write(agentFile.getData());
                    MultipartFile file = new CommonsMultipartFile(fileItem);
                    FormBuilder fb = FormBuilder.create(FILE_TABLE_AGENT_CONFIG);
                    FormObject formObject = fb.getFormObject();
                    Column codeCol = formObject.getColumn(FIELD_CODE);
                    codeCol.setValue(agentModel.getCode());
                    Column md5Col = formObject.getColumn(FIELD_MDS);
                    md5Col.setValue(agentModel.getPictureMd5());

                    Column idCol = formObject.getColumn(FIELD_ID);
                    String id = Util.getRandomID();
                    idCol.setValue(id);

                    CommonsMultipartFile cmfile = (CommonsMultipartFile) file;
                    FileItem fileitem = cmfile.getFileItem();

                    UploadDocument doc = new UploadDocument(fileitem);
                    Column colFile = formObject.getColumn(FIELD_PICTURE);
                    colFile.setValue(fileitem.getName());
                    colFile.setDocument(doc);
                    formObject.setOperate(FormConstant.OP_ADD_STRING);
                    fb.doOperate(formObject);
                    agentModel.setPicture(LBUtil.getFileViewLink(FILE_TABLE_AGENT_CONFIG, FIELD_PICTURE, id, null));
                    continue;
                }

                //md5值不同，需要更新
                if (!Objects.equals(agentConfigModel.getMd5(), agentModel.getPictureMd5())){
                    AgentControlModel config = new AgentControlModel(agentModel.getCode(), ClientService.getInstance().getAppId());

                    String response = HttpUtils.post(buildrAgentPictureUrl(), JsonObjectUtil.toJson(config), 10000);
                    Response resp = JsonObjectUtil.toObject(response, Response.class);
                    AgentFile agentFile = JsonObjectUtil.toObject(JsonObjectUtil.mapper.writeValueAsString(resp.getData()), AgentFile.class);
                    FileItem fileItem = new DiskFileItem("file", "application/octet-stream", false, agentFile.getFileName(), 10240, null);
                    fileItem.getOutputStream().write(agentFile.getData());
                    MultipartFile file = new CommonsMultipartFile(fileItem);

                    FormBuilder fb = FormBuilder.create(FILE_TABLE_AGENT_CONFIG);
                    FormObject formObject = fb.getFormObject(agentConfigModel.getId());
                    Column codeCol = formObject.getColumn(FIELD_CODE);
                    codeCol.setValue(agentModel.getCode());
                    Column md5Col = formObject.getColumn(FIELD_MDS);
                    md5Col.setValue(agentModel.getPictureMd5());

                    CommonsMultipartFile cmfile = (CommonsMultipartFile) file;
                    FileItem fileitem = cmfile.getFileItem();

                    UploadDocument doc = new UploadDocument(fileitem);
                    Column colFile = formObject.getColumn(FIELD_PICTURE);
                    colFile.setValue(fileitem.getName());
                    colFile.setDocument(doc);
                    formObject.setOperate(FormConstant.OP_UPDATE_STRING);
                    fb.doOperate(formObject);
                }
                agentModel.setPicture(LBUtil.getFileViewLink(FILE_TABLE_AGENT_CONFIG, FIELD_PICTURE, agentConfigModel.getId(), null));
            } catch (Exception e) {
                logger.error(e, e);
                e.printStackTrace();
            }

        }

    }

    /**
     * 根据code获取模型配置改变图片
     * @param code
     * @param agentConfigModels
     * @return
     */
    private AgentConfigModel getAgentConfigModelByCode(String code, List<AgentConfigModel> agentConfigModels){
        for (AgentConfigModel agentConfigModel : agentConfigModels){
            if (Objects.equals(code, agentConfigModel.getCode())){
                return agentConfigModel;
            }
        }
        return null;
    }

    /**
     * 获取智能体图片
     * @return
     */
    private String buildrAgentPictureUrl(){
        String url = ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_CONNECT_URL, "", String.class);
        if (Util.isEmpty(url)){
            return url;
        }
        url = url + "/api/getAgentPicture";
        return url.replaceAll("(?<!:)/+", "/");
    }

}