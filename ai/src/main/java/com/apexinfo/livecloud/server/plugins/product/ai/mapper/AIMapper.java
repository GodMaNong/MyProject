package com.apexinfo.livecloud.server.plugins.product.ai.mapper;


import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.AgentConfigModel;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.RoleModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.*;
import com.apexinfo.livecloud.server.plugins.product.ai.model.attachment.AgentAttachment;
import com.apexinfo.livecloud.server.plugins.product.ai.model.operate.ConversationData;

import java.util.List;

public interface AIMapper {
    /**
     * 获取用户所有的会话记录
     * @param user
     * @return
     */
    List<SessionRecord> getMessageRecordByUser(String user, int type);
    /**
     * 根据agent列表查询会话记录
     * @param user 用户ID
     * @param agentList agent编码列表
     * @param type 会话类型
     * @return
     */
    List<SessionRecord> getMessageRecordByAgents(String user, List<String> agentList, int type);
    /**
     * 获取对话历史
     * @param user
     * @param code
     * @return
     */
    SessionRecord getMessageRecord(String user, String code);
    /**
     * 获取显示对话历史
     * @param user
     * @param code
     * @return
     */
    SessionRecord getShowMessageRecord(String user, String code);
    /**
     * 获取对话现象
     * @param dataId
     * @return
     */
    List<SessionRecordData> getMessageRecordData(String dataId);

    /**
     * 获取对话现象
     * @param dataId
     * @return
     */
    List<SessionRecordData> getShowMessageRecordData(String dataId);

    /**
     * 获取用户模型
     * @return
     */
    List<RoleModel> getRoleModels();

    /**
     * 查找用户所属的用户模型
     * @param user
     * @return
     */
    List<RoleModel> getRoleModels(String user);
    /**
     * 添加用户模型
     * @param name
     * @param description
     * @return
     */
    long addRole(String name, String description);

    /**
     * 获取用户模型
     * @param id
     * @return
     */
    RoleModel buildRole(String id, String user);
    /**
     * 插入对话
     * @param user
     * @param code
     * @return
     */
    int addMessageRecord(String user, String code, String title, int type, String agentCode);
    /**
     * 插入对话数据
     * @param recordId
     * @param type
     * @param message
     * @return
     */
    boolean addMessageRecordData(int recordId, int type, String message);
    /**
     * 插入对话数据
     * @param recordId
     * @param type
     * @param message
     * @return
     */
    int addShowMessageRecordData(int recordId, int type, String message, String step);
    /**
     * 获取展示会话数据
     * @param recordId
     * @return
     */
    String getShowMessage(String recordId);

    /**
     * 获取会话表最大id
     * @return
     */
    String getMaxIdMessage();

    /**
     * 修改用户模型
     * @param id
     * @param name
     * @param description
     * @return
     */
    boolean updateRole(String id, String name, String description);
    /**
     * 删除用户模型
     * @param id
     * @return
     */
    boolean deleteRole(String id);

    boolean updateMessageRecordTitle(String id, String title);
    /**
     * 删除用户模型
     * @param id
     * @return
     */
    boolean deleteRecord(String id);
    /**
     * 删除用户模型数据
     * @param recordId
     * @return
     */
    boolean deleteRecordData(String recordId);

    /**
     * 删除用户模型数据
     * @param id
     * @return
     */
    SessionRecord getMessageRecord(String id);
    /**
     * 删除用户模型数据
     * @param messageId
     * @return
     */
    SessionRecord getRecordByMessageId(String messageId);
    /**
     * 查询用户id
     * @param userNames
     * @return
     */
    List<String> queryUserByUserName(List<String> userNames);
    /**
     *
     * @param objectName
     * @return
     */
    ObjectInfo queryModel(String objectName);
    /**
     * 获取附件功能
     * @param code
     * @return
     */
    List<AgentAttachment> getAgentAttachment(String code);
    /**
     * 插入内容项
     * @return
     */
    long insertContentItem();
    /**
     *
     * @param tableName
     * @return
     */
    long getTableNextId(String tableName);

    /**
     * 获取智能体的使用情况（按时间排序）
     * @return
     */
    List<String> getUseAgent();

    /**
     * 根据FRefID查询系统偏好设置
     * @param fRefId
     * @return
     */
    List<SysPreference> getSysPreferencesByRefId(String fRefId);
    /**
     * 根据FRefID查询系统偏好设置
     * @param fRefId
     * @return
     */
    List<SysPreference> getUnSysPreferencesByRefId(String fRefId);

    /**
     * 获取智能体配置
     * @return
     */
    List<AgentConfigModel> getAgentConfigs();

    /**
     * 获取sql数据
     * @param id
     * @return
     */
    ConversationData getConversationData(String id);
    /**
     * 插入对话数据
     * @param data
     * @return
     */
    int insertConversationData(String name, String data);

}
