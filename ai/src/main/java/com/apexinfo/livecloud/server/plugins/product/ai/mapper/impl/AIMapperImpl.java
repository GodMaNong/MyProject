package com.apexinfo.livecloud.server.plugins.product.ai.mapper.impl;

import com.apex.livebos.sysobject.util.Util;
import com.apex.util.ApexDao;
import com.apex.util.ApexRowSet;
import com.apex.util.F;
import com.apexinfo.livecloud.server.common.ContextUtil;
import com.apexinfo.livecloud.server.common.LBUtil;
import com.apexinfo.livecloud.server.core.GeneralMapper;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.AgentConfigModel;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.RoleModel;
import com.apexinfo.livecloud.server.plugins.product.ai.mapper.AIMapper;
import com.apexinfo.livecloud.server.plugins.product.ai.model.*;
import com.apexinfo.livecloud.server.plugins.product.ai.model.attachment.AgentAttachment;
import com.apexinfo.livecloud.server.plugins.product.ai.model.operate.ConversationData;

import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName LoginMapperImpl
 * @date 2023/5/16 9:10
 * @Description: todo
 */
public class AIMapperImpl extends GeneralMapper implements AIMapper {
    @Override
    public List<SessionRecord> getMessageRecordByUser(String user, int type) {
        List<SessionRecord> sessionRecordList = new LinkedList<>();
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FTitle, FMessageId, FAgent from T_Sys_SessionRecord where FUser = ? and FType = ? order by ID desc ");;
            dao.prepareStatement(sql.toString());
            dao.setString(1, user);
            dao.setInt(2, type);
            rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                SessionRecord sessionRecord = new SessionRecord();
                sessionRecord.setId(rs.getString("ID"));
                sessionRecord.setTitle(rs.getString("FTitle"));
                sessionRecord.setMessageId(rs.getString("FMessageId"));
                sessionRecord.setAgent(rs.getString("FAgent"));
                sessionRecordList.add(sessionRecord);
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return sessionRecordList;
    }
    @Override
    public List<SessionRecord> getMessageRecordByAgents(String user, List<String> agentList, int type) {
        List<SessionRecord> sessionRecordList = new LinkedList<>();
        if (agentList == null || agentList.isEmpty()) {
            return sessionRecordList;
        }
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            // 构建 IN 查询条件
            String placeholders = agentList.stream()
                    .map(agent -> "?")
                    .collect(Collectors.joining(", "));
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FTitle, FMessageId, FAgent from T_Sys_SessionRecord ");
            sql.append("where FUser = ? and FType = ? and FAgent in (").append(placeholders).append(") ");
            sql.append("order by ID desc");
            dao.prepareStatement(sql.toString());
            dao.setString(1, user);
            dao.setInt(2, type);
            for (int i = 0; i < agentList.size(); i++) {
                dao.setString(3 + i, agentList.get(i));
            }
            rs = dao.getRowSet(getDataSource());
            while (rs.next()) {
                SessionRecord sessionRecord = new SessionRecord();
                sessionRecord.setId(rs.getString("ID"));
                sessionRecord.setTitle(rs.getString("FTitle"));
                sessionRecord.setMessageId(rs.getString("FMessageId"));
                sessionRecord.setAgent(rs.getString("FAgent"));
                sessionRecordList.add(sessionRecord);
            }
        } catch (Exception e) {
            logger.error(e, e);
            e.printStackTrace();
        }
        return sessionRecordList;
    }
    @Override
    public SessionRecord getMessageRecord(String user, String code) {
        SessionRecord sessionRecord = new SessionRecord();
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FTitle, FMessageId, FAgent from T_Sys_SessionRecord where FMessageId = ? and FUser = ? ");
            dao.prepareStatement(sql.toString());
            dao.setString(1, code);
            dao.setString(2, user);
            rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                sessionRecord.setId(rs.getString("ID"));
                sessionRecord.setTitle(rs.getString("FTitle"));
                sessionRecord.setMessageId(rs.getString("FMessageId"));
                sessionRecord.setAgent(rs.getString("FAgent"));
                return sessionRecord;
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return null;
    }
    @Override
    public SessionRecord getShowMessageRecord(String user, String code) {
        SessionRecord sessionRecord = new SessionRecord();
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FTitle, FMessageId from T_Sys_ShowRecord where FMessageId = ? and FUser = ? ");;
            dao.prepareStatement(sql.toString());
            dao.setString(1, code);
            dao.setString(2, user);
            rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                sessionRecord.setId(rs.getString("ID"));
                sessionRecord.setTitle(rs.getString("FTitle"));
                sessionRecord.setMessageId(rs.getString("FMessageId"));
                return sessionRecord;
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<SessionRecordData> getMessageRecordData(String dataId) {
        List<SessionRecordData> sessionRecordDataLinkedList = new LinkedList<>();
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FType, FMessage from T_Sys_SessionRecord_Data where T_Sys_SessionRecord_ID = ? order by ID");;
            dao.prepareStatement(sql.toString());
            dao.setString(1, dataId);
            rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                SessionRecordData sessionRecordData = new SessionRecordData();
                sessionRecordData.setType(rs.getInt("FType"));
                sessionRecordData.setMessage(rs.getString("FMessage"));
                sessionRecordDataLinkedList.add(sessionRecordData);
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return sessionRecordDataLinkedList;
    }
    @Override
    public List<SessionRecordData> getShowMessageRecordData(String dataId) {
        List<SessionRecordData> sessionRecordDataLinkedList = new LinkedList<>();
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FType, FAttachment, FMessage, FStep from T_Sys_SessionRecord_FShow where T_Sys_SessionRecord_ID = ? order by ID");;
            dao.prepareStatement(sql.toString());
            dao.setString(1, dataId);
            rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                SessionRecordData sessionRecordData = new SessionRecordData();
                sessionRecordData.setId(rs.getString("ID"));
                sessionRecordData.setType(rs.getInt("FType"));
                sessionRecordData.setMessage(rs.getString("FMessage"));
                sessionRecordData.setAttachment(rs.getString("FAttachment"));
                sessionRecordData.buildStep(rs.getString("FStep"));
                sessionRecordDataLinkedList.add(sessionRecordData);
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return sessionRecordDataLinkedList;
    }
    @Override
    public List<RoleModel> getRoleModels() {
        List<RoleModel> roleModels = new LinkedList<>();
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FName, FPicture, FDescription from T_Sys_AIRole order by ID");;
            dao.prepareStatement(sql.toString());
            rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                RoleModel roleModel = new RoleModel();
                roleModel.setId(rs.getString("ID"));
                roleModel.setName(rs.getString("FName"));
                roleModel.setDescription(rs.getString("FDescription"));
                if (Util.isEmpty(rs.getString("FPicture"))){
                    roleModel.setPicture(ContextUtil.getContextPath() + AIConstant.PARAM_AI_DEFAULT_AI);
                }else {
                    roleModel.setPicture(LBUtil.getFileViewLink("T_Sys_AIRole", "FPicture", roleModel.getId(), null));
                }
                roleModels.add(roleModel);
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return roleModels;
    }
    @Override
    public List<RoleModel> getRoleModels(String user) {
        List<RoleModel> roleModels = new LinkedList<>();
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FName, FPicture, FDescription from T_Sys_AIRole where FUser = ? order by ID");;
            dao.prepareStatement(sql.toString());
            dao.setString(1, user);
            rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                RoleModel roleModel = new RoleModel();
                roleModel.setId(rs.getString("ID"));
                roleModel.setName(rs.getString("FName"));
                roleModel.setDescription(rs.getString("FDescription"));
                if (Util.isEmpty(rs.getString("FPicture"))){
                    roleModel.setPicture(ContextUtil.getContextPath() + AIConstant.PARAM_AI_DEFAULT_AI);
                }else {
                    roleModel.setPicture(LBUtil.getFileViewLink("T_Sys_AIRole", "FPicture", roleModel.getId(), null));
                }
                roleModels.add(roleModel);
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return roleModels;
    }

    @Override
    public long addRole(String name, String description) {
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("insert into T_Sys_AIRole ( ID, FName, FDescription) values ( ?, ?, ?) ");
            dao.prepareStatement(sql.toString());
            long LongID = getNextID("T_Sys_AIRole");
            dao.setLong(1, LongID);
            dao.setString(2, name);
            dao.setString(3, description);
            if (dao.executeUpdate(getDataSource()) > 0){
                return (int) LongID;
            }
        } catch (Exception e) {
            logger.error(e, e);
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public RoleModel buildRole(String id, String user) {
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FName, FDescription from T_Sys_AIRole where FUser = ? and ID = ? order by ID");;
            dao.prepareStatement(sql.toString());
            dao.setString(1, user);
            dao.setString(2, id);
            rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                RoleModel roleModel = new RoleModel();
                roleModel.setId(rs.getString("ID"));
                roleModel.setName(rs.getString("FName"));
                roleModel.setDescription(rs.getString("FDescription"));
                return roleModel;
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public int addMessageRecord(String user, String code, String title, int type, String agentCode) {
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("insert into T_Sys_SessionRecord (ID, FTitle, FMessageId, FUser, FType, FAgent, FDate) values ( ?, ?, ?, ?, ?, ?,");
            sql.append( getSQLFunction().getDate());
            sql.append( " ) ");

            dao.prepareStatement(sql.toString());
            long LongID = getNextID("T_Sys_SessionRecord");
            dao.setLong(1, LongID);
            dao.setString(2, title);
            dao.setString(3, code);
            dao.setString(4, user);
            dao.setInt(5, type);
            dao.setString(6, agentCode);
            if (dao.executeUpdate(getDataSource()) > 0){
                return (int) LongID;
            }
            return 0;
        } catch (Exception e) {
            logger.error(e, e);
            e.printStackTrace();
        }
        return 0;
    }
    @Override
    public boolean addMessageRecordData(int recordId, int type, String message) {
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("insert into T_Sys_SessionRecord_Data ( ID, FType, FMessage, T_Sys_SessionRecord_ID, FDate) ");
            sql.append(" values ( ?, ?, ?, ?, ");
            sql.append( getSQLFunction().getDate());
            sql.append( " ) ");

            dao.prepareStatement(sql.toString());
            dao.setLong(1, getNextID("T_Sys_SessionRecord_Data"));
            dao.setInt(2, type);
            dao.setString(3, message);
            dao.setInt(4, recordId);
            return dao.executeUpdate(getDataSource()) > 0;
        } catch (Exception e) {
            logger.error(e, e);
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public int addShowMessageRecordData(int recordId, int type, String message, String step) {
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("insert into T_Sys_SessionRecord_FShow ( ID, FType, FMessage, T_Sys_SessionRecord_ID, FStep, FDate) ");
            sql.append(" values ( ?, ?, ?, ?, ?, ");
            sql.append( getSQLFunction().getDate());
            sql.append( " ) ");

            long LongID = getNextID("T_Sys_SessionRecord_FShow");
            dao.prepareStatement(sql.toString());
            dao.setLong(1, LongID);
            dao.setInt(2, type);
            dao.setString(3, message + "  ");
            dao.setInt(4, recordId);
            dao.setString(5, step);
            if (dao.executeUpdate(getDataSource()) > 0){
                return (int) LongID;
            }
        } catch (Exception e) {
            logger.error(e, e);
            e.printStackTrace();
        }
        return 0;
    }
    @Override
    public String getShowMessage(String recordId) {
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select FMessage from T_Sys_SessionRecord_FShow where ID = ?");
            dao.prepareStatement(sql.toString());
            dao.setString(1, recordId);
            rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                return rs.getString("FMessage");
            }
        } catch (Exception e) {
            logger.error(e, e);
            e.printStackTrace();
        }
        return "";
    }

    @Override
    public String getMaxIdMessage(){
        try {
            ApexDao dao = new ApexDao();
            String sql = "SELECT MAX(id) AS latestId FROM T_Sys_SessionRecord_FShow ";
            dao.prepareStatement(sql);
            ApexRowSet rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                return String.valueOf(rs.getInt("latestId") + 1);
            }
        } catch (SQLException e) {

        }
        return null;
    }

    @Override
    public boolean updateRole(String id, String name, String description) {
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("update T_Sys_AIRole set FName = ?, FDescription = ?  where ID = ?");
            dao.prepareStatement(sql.toString());
            dao.setString(1, name);
            dao.setString(2, description);
            dao.setString(3, id);
            return dao.executeUpdate(getDataSource()) > 0;
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteRole(String id) {
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao =  new ApexDao();
            String sql = "delete from T_Sys_AIRole where ID = ? ";
            dao.prepareStatement(sql);
            dao.setString(1, id);
            int res = dao.executeUpdate(getDataSource());
            if (res>0){
                return true;
            }else {
                return false;
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean updateMessageRecordTitle(String id, String title) {
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("update T_Sys_SessionRecord set FTitle = ? where ID = ?");
            dao.prepareStatement(sql.toString());
            dao.setString(1, title);
            dao.setString(2, id);
            return dao.executeUpdate(getDataSource()) > 0;
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteRecord(String id) {
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao =  new ApexDao();
            String sql = "delete from T_Sys_SessionRecord where ID = ? ";
            dao.prepareStatement(sql);
            dao.setString(1, id);
            int res = dao.executeUpdate(getDataSource());
            if (res>0){
                return true;
            }else {
                return false;
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteRecordData(String recordId) {
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao =  new ApexDao();
            String sql = "delete from T_Sys_SessionRecord_Data where T_Sys_SessionRecord_ID = ? ";
            dao.prepareStatement(sql);
            dao.setString(1, recordId);
            int res = dao.executeUpdate(getDataSource());
            if (res>0){
                return true;
            }else {
                return false;
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public SessionRecord getMessageRecord(String id) {
        SessionRecord sessionRecord = new SessionRecord();
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FTitle, FMessageId, FAgent from T_Sys_SessionRecord where ID = ? ");;
            dao.prepareStatement(sql.toString());
            dao.setString(1, id);
            rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                sessionRecord.setId(rs.getString("ID"));
                sessionRecord.setTitle(rs.getString("FTitle"));
                sessionRecord.setMessageId(rs.getString("FMessageId"));
                sessionRecord.setAgent(rs.getString("FAgent"));
                return sessionRecord;
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return null;
    }
    @Override
    public SessionRecord getRecordByMessageId(String messageId) {
        SessionRecord sessionRecord = new SessionRecord();
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FTitle, FMessageId, FAgent from T_Sys_SessionRecord where FMessageId = ? ");;
            dao.prepareStatement(sql.toString());
            dao.setString(1, messageId);
            rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                sessionRecord.setId(rs.getString("ID"));
                sessionRecord.setTitle(rs.getString("FTitle"));
                sessionRecord.setMessageId(rs.getString("FMessageId"));
                sessionRecord.setAgent(rs.getString("FAgent"));
                return sessionRecord;
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<String> queryUserByUserName(List<String> userNames) {
        List<String> nameList = new LinkedList<>();
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            String placeholders = userNames.stream()
                    .map(unused -> "Name = ?")
                    .collect(Collectors.joining(" or "));
            String sql = "SELECT ID, Name FROM tUser WHERE " + placeholders;
            dao.prepareStatement(sql);
            for (int i = 0; i < userNames.size(); i++) {
                dao.setString(i + 1, userNames.get(i));
            }
            rs = dao.getRowSet(getDataSource());
            while (rs.next()) {
                nameList.add(rs.getString("ID"));
            }
            return nameList;
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public ObjectInfo queryModel(String objectName) {
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append(" select " + encodeFields("fid", "describe", "type", "srctab", "objectcode") +" from t_sys_objinfo where srctab = ? ");
            dao.prepareStatement(sql.toString());
            dao.setString(1, objectName);
            rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                ObjectInfo objectInfo = new ObjectInfo();
                objectInfo.setFid(rs.getString("fid"));
                objectInfo.setDescribe(rs.getString("describe"));
                objectInfo.setType(rs.getString("type"));
                objectInfo.setSrcTab(rs.getString("srctab"));
                objectInfo.setObjectCode(rs.getString("objectcode"));
                return objectInfo;
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<AgentAttachment> getAgentAttachment(String code) {
        List<AgentAttachment> attachments = new LinkedList<>();
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FCode, FAttachment from T_AI_AgentAttachment where FCode = ? ");;
            dao.prepareStatement(sql.toString());
            dao.setString(1, code);
            rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                AgentAttachment attachment = new AgentAttachment();
                attachment.setId(rs.getInt("ID"));
                attachment.setCode(rs.getString("FCode"));
                attachment.setAttachment(rs.getString("FAttachment"));
                attachments.add(attachment);
            }
        }catch (Exception e){
            logger.error(e, e);
            e.printStackTrace();
        }
        return attachments;
    }

    @Override
    public long insertContentItem() {
        ApexDao dao = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("insert into T_AI_AgentAttachment ( ID, FUploadTime ) ");
            sql.append(" values ( ?, ");
            sql.append( getSQLFunction().getDate());
            sql.append( " ) ");
            long LongID = getNextID("T_AI_AgentAttachment");
            dao.prepareStatement(sql.toString());
            dao.setLong(1, LongID);

            if (dao.executeUpdate(getDataSource()) > 0){
                return LongID;
            };
        } catch (Exception e) {
            logger.error(e, e);
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<String> getUseAgent() {
        ApexDao dao = null;
        ApexRowSet rs = null;
        List<String> agentList = new LinkedList<>();
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append(" SELECT sr.FAgent as FAgent, MAX(sfs.FDate) AS latest_use_time FROM T_Sys_SessionRecord sr JOIN T_Sys_SessionRecord_FShow sfs ");
            sql.append("  ON sr.ID = sfs.T_Sys_SessionRecord_ID GROUP BY sr.FAgent ORDER BY MAX(sfs.FDate) DESC; ");

            dao.prepareStatement(sql.toString());
            rs = dao.getRowSet(getDataSource());
            while (rs.next()){
                String agent = rs.getString("FAgent");
                agentList.add(agent);
            }
        } catch (Exception e) {
            logger.error(e, e);
            e.printStackTrace();
        }
        return agentList;
    }

    @Override
    public long getTableNextId(String tableName) {
        try {
            long LongID = getNextID(tableName);
            return LongID;
        } catch (SQLException e) {
            return 0;
        }
    }

    @Override
    public List<SysPreference> getSysPreferencesByRefId(String fRefId) {
        List<SysPreference> preferenceList = new LinkedList<>();
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FRefID, FKey, FValue from T_Sys_Preference where FRefID = ? and FKey = ?");
            dao.prepareStatement(sql.toString());
            dao.setString(1, fRefId);
            dao.setString(2, "AI_Agent");
            rs = dao.getRowSet(getDataSource());
            while (rs.next()) {
                SysPreference preference = new SysPreference();
                preference.setId(rs.getString("ID"));
                preference.setRefId(rs.getString("FRefID"));
                preference.setKey(rs.getString("FKey"));
                preference.setValue(rs.getString("FValue"));
                preferenceList.add(preference);
            }
        } catch (Exception e) {
            logger.error(e, e);
            e.printStackTrace();
        }
        return preferenceList;
    }
    @Override
    public List<SysPreference> getUnSysPreferencesByRefId(String fRefId) {
        List<SysPreference> preferenceList = new LinkedList<>();
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FRefID, FKey, FValue from T_Sys_Preference where FRefID = ? and FKey = ?");
            dao.prepareStatement(sql.toString());
            dao.setString(1, fRefId);
            dao.setString(2, "AI_Agent_Hide");
            rs = dao.getRowSet(getDataSource());
            while (rs.next()) {
                SysPreference preference = new SysPreference();
                preference.setId(rs.getString("ID"));
                preference.setRefId(rs.getString("FRefID"));
                preference.setKey(rs.getString("FKey"));
                preference.setValue(rs.getString("FValue"));
                preferenceList.add(preference);
            }
        } catch (Exception e) {
            logger.error(e, e);
            e.printStackTrace();
        }
        return preferenceList;
    }
    @Override
    public List<AgentConfigModel> getAgentConfigs() {
        List<AgentConfigModel> agentConfigModels = new LinkedList<>();
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FCode, FMd5 from T_AI_AgentConfig");
            dao.prepareStatement(sql.toString());
            rs = dao.getRowSet(getDataSource());
            while (rs.next()) {
                AgentConfigModel agentConfigModel = new AgentConfigModel();
                agentConfigModel.setId(rs.getString("ID"));
                agentConfigModel.setCode(rs.getString("FCode"));
                agentConfigModel.setMd5(rs.getString("FMd5"));
                agentConfigModels.add(agentConfigModel);
            }
        } catch (Exception e) {
            logger.error(e, e);
            e.printStackTrace();
        }
        return agentConfigModels;
    }

    @Override
    public ConversationData getConversationData(String id) {
        ApexDao dao = null;
        ApexRowSet rs = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("select ID, FName, FData from T_AI_ConversationData where ID = ?");
            dao.prepareStatement(sql.toString());
            dao.setString(1, id);
            rs = dao.getRowSet(getDataSource());
            while (rs.next()) {
                ConversationData conversationData = new ConversationData();
                conversationData.setId(rs.getInt("ID"));
                conversationData.setName(rs.getString("FName"));
                conversationData.setData(rs.getString("FData"));
                return conversationData;
            }
        } catch (Exception e) {
            logger.error(e, e);
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public int insertConversationData(String name, String data) {
        ApexDao dao = null;
        try {
            dao = new ApexDao();
            StringBuilder sql = new StringBuilder();
            sql.append("insert into T_AI_ConversationData ( ID, FName, FData )  values ( ?, ?, ? )  ");
            long LongID = getNextID("T_AI_ConversationData");
            dao.prepareStatement(sql.toString());
            dao.setLong(1, LongID);
            dao.setString(2, name);
            dao.setString(3, data);
            if (dao.executeUpdate(getDataSource()) > 0){
                return F.toInt(String.valueOf(LongID));
            };
        } catch (Exception e) {
            logger.error(e, e);
            e.printStackTrace();
        }
        return 0;
    }
}