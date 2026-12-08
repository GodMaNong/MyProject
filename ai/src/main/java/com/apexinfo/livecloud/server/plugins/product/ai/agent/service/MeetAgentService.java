package com.apexinfo.livecloud.server.plugins.product.ai.agent.service;

import com.apex.form.User;
import com.apex.form.UserContext;
import com.apex.livebos.common.util.Utils;
import com.apex.livebos.uri.OperHyperLink;
import com.apex.util.F;
import com.apex.util.Util;
import com.apexinfo.livecloud.common.util.JsonObjectUtil;
import com.apexinfo.livecloud.server.common.*;
import com.apexinfo.livecloud.server.core.Core;
import com.apexinfo.livecloud.server.plugins.product.ai.AIConstant;
import com.apexinfo.livecloud.server.plugins.product.ai.agent.AbstractAgentService;
import com.apexinfo.livecloud.server.plugins.product.ai.mapper.AIMapper;
import com.apexinfo.livecloud.server.plugins.product.ai.mapper.impl.AIMapperImpl;
import com.apexinfo.livecloud.server.plugins.product.ai.model.AgentModel;
import com.apexinfo.livecloud.server.plugins.product.ai.model.FunctionCallRequest;
import com.apexinfo.livecloud.server.plugins.product.ai.model.VectorQuantity;
import com.apexinfo.livecloud.server.plugins.product.ai.model.record.*;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * @author Youhai Yan
 * @version V1.0
 * @ClassName OAAgentService
 * @date 2025/3/11 11:46
 * @Description: todo
 */
public class MeetAgentService extends AbstractAgentService {

    @Override
    public AgentModel buildAgentModel() {
        return new AgentModel(AIConstant.PARAM_MEET_CODE
                , AIConstant.I18N_MEET_ASSISTANT
                , AIConstant.I18N_MEET_ASSISTANT_DESCRIPTION
                , ContextUtil.getContextPath() + AIConstant.PARAM_AI_DEFAULT_AI);
    }
    @Override
    public List<VectorQuantity> register() {
        List<VectorQuantity> vectorQuantities = new LinkedList<>();
        List<MeetRoom> meetRoomList = LBUtil.getBridger().getObjectDataService().getObjects(MeetRoom.class, 1, Integer.MAX_VALUE);
        for (MeetRoom meetRoom : meetRoomList) {
            String content = meetRoom.buildMeetRoom();
            String md5 = Utils.getMD5Digest(content);
            vectorQuantities.add(new VectorQuantity(md5, "meeting", content));
        }
        return vectorQuantities;
    }
    @Override
    public String processFunction(String function, User user, AtomicReference<StringBuilder> dataAccumulator) throws Exception {

        ObjectMapper objectMapper = new ObjectMapper();
        FunctionCallRequest request = objectMapper.readValue(function, FunctionCallRequest.class);
        String formType = (String) request.getArguments().get("formType");
        Map<String, Object> fields = (Map<String, Object>) request.getArguments().get("fields");

        UserContext.getContext().setUser(user);
        String theme = (String)fields.get("theme");
        String startDate = (String)fields.get("FStartDate");
        if (Util.isEmpty(startDate)){
            startDate = TimeUtil.getLunarDate(new Date()).getLunarDate();
        }

        String startTime = (String)fields.get("FStartTime");
        String endTime = (String)fields.get("FEndTime");
        String roomId = (String)fields.get("roomId");
        String type = (String)fields.get("type");//会议类别
        String attendee = (String)fields.get("attendee");//出席人员

        String place = (String)fields.get("attendee");//会议室名称
        List<MeetRoomTime> meetRoomTimes = LBUtil.getBridger().getObjectDataService().getObjects(MeetRoomTime.class, 1, Integer.MAX_VALUE);
        List<MeetType> meetTypes = LBUtil.getBridger().getObjectDataService().getObjects(MeetType.class, 1, Integer.MAX_VALUE);
        type = buildMeetType(meetTypes, type);
//        Map<String, Object> map = new LinkedHashMap<>();
        Map<String, String> map = new LinkedHashMap<>();
        map.put("FType", type);
        if (Util.isEmpty(attendee)){
            map.put("FUser_A", user.getId());
        }else {
            AIMapper aiMapper = new AIMapperImpl();
            List<String> userNames = Arrays.asList(attendee.split(";"));
            List<String> userIds = aiMapper.queryUserByUserName(userNames);
            if (!userIds.contains(user.getId())){
                userIds.add(user.getId());
            }
            map.put("FUser_A", userIds.stream().collect(Collectors.joining(AIConstant.SEP_2)));
        }

        if (!Util.isEmpty(theme)){
            map.put("FSubject", theme);
        }
        map.put("FMeetRoom", roomId);
        map.put("FStartDate", startDate);
        if (!Util.isEmpty(startTime)){
            Optional<MeetRoomTime> result = meetRoomTimes.stream()
                    .filter(roomTime -> Objects.equals(roomTime.getTime(), startTime))
                    .findFirst();
            if (result.isPresent()) {
                MeetRoomTime meetRoomTime = result.get();
                map.put("FStartTime", meetRoomTime.getId());
            }else {
                map.put("FStartTime", startTime);
            }
        }
        if (!Util.isEmpty(endTime)){
            Optional<MeetRoomTime> result = meetRoomTimes.stream()
                    .filter(roomTime -> Objects.equals(roomTime.getTime(), endTime))
                    .findFirst();
            if (result.isPresent()) {
                MeetRoomTime meetRoomTime = result.get();
                map.put("FEndTime", meetRoomTime.getId());
            }else {
                map.put("FEndTime", endTime);
            }
        }
        map.put("FUser_C", user.getId());
        map.put("FUser_S", user.getId());
        StringBuilder text = new StringBuilder();


        List<MeetRoomRecord> meetRoomRecords = LBUtil.getBridger().getObjectDataService().getObjects(MeetRoomRecord.class, 1, Integer.MAX_VALUE
                , new SimpleParam("FStartDate", startDate)
                , new SimpleParam("FStartTime", startTime)
                , new SimpleParam("FEndTime", endTime)
                , new SimpleParam("FUser",user.getId()));

        if (!Util.isEmpty(roomId)){
            meetRoomRecords = buildMeetRoomRecord(meetRoomRecords, roomId);
        }
        if (!Util.isEmpty(place) && meetRoomRecords.size() > 1){
            meetRoomRecords = buildMeetRoomRecord(meetRoomRecords, place);
        }
        try {
            dataAccumulator.get().append(JsonObjectUtil.toJson(meetRoomRecords));
        } catch (Exception e) {
            e.printStackTrace();
        }
        buildMeetRoomRecordTop(text);
        List<MeetRoomType> meetRoomTypes = LBUtil.getBridger().getObjectDataService().getObjects(MeetRoomType.class, 1, Integer.MAX_VALUE);

        for (MeetRoomRecord meetRoomRecord : meetRoomRecords){
            Optional<MeetRoomType> result = meetRoomTypes.stream()
                    .filter(roomType -> Objects.equals(roomType.getId(), meetRoomRecord.getType()))
                    .findFirst();
            if (result.isPresent()) {
                MeetRoomType meetRoomType = result.get();
                meetRoomRecord.setType(meetRoomType.getName());
            }
            map.put("FMeetRoom", meetRoomRecord.getId());
            buildMeetRoomRecord(meetRoomRecord, text, map, meetRoomTypes);
        }
        return text.toString();
    }

    private List<MeetRoomRecord> buildMeetRoomRecord(List<MeetRoomRecord> meetRoomRecords, String roomId){
        List<MeetRoomRecord> meetRoomRecordList = new LinkedList<>();
        if (meetRoomRecords == null){
            return meetRoomRecordList;
        }
        for (MeetRoomRecord meetRoomRecord : meetRoomRecords){
            if (Objects.equals(meetRoomRecord.getId(), roomId) || Objects.equals(meetRoomRecord.getName(), roomId)){
                meetRoomRecordList.add(meetRoomRecord);
                return meetRoomRecordList;
            }
        }
        return meetRoomRecords;
    }
    private String buildMeetType(List<MeetType> meetTypes, String type){
        if (meetTypes == null){
            return type;
        }
        for (MeetType meetType : meetTypes){
            if (Objects.equals(meetType.getName(), type)){
                return meetType.getId();
            }
        }
        for (MeetType meetType : meetTypes){
            if (F.toInt(meetType.getType()) == 2){
                return meetType.getId();
            }
        }
        return type;
    }

    /**
     * 构建会议室列表样式
     * @param text
     */
    private void buildMeetRoomRecordTop(StringBuilder text){
//        text.append( "<div style=\" color:var(--text-primary) !important;\">" );
        text.append("<div class=\"form\" style=\"border: 1px solid var(--border); color:var(--text-primary) !important;background: var(--dark-screen-input-bg, #fff);padding: 0.6rem;border-radius: 6px; margin: 5px; display: flex; flex-direction: column; gap: 1rem;box-shadow: 0px 1px 9px rgba(0,0,0,.1);\n" + "\">" +
                "<div class=\"hint\" style=\"\n" +
                "    width: 100%;\n" +
                "    display: flex;\n" +
                "    font-size: 1rem;\n" +
                "    /* justify-content: flex-end; */\n" +
                "    font-weight: bold;\n" +
                "\">《会议室列表》</div>");
    }


    /**
     * 构建会议室记录样式
     * @param meetRoomRecord
     * @param text
     */
    private void buildMeetRoomRecord(MeetRoomRecord meetRoomRecord, StringBuilder text, Map<String, String> map, List<MeetRoomType> meetRoomTypes){
        String closeUrl = HttpUrl.build().setServerUrl(Core.getHelper().getServerUrl()).setNeedContextPath(true).setUri(AIConstant.JSP_CLOSE).toUrl();

        map.put(OperHyperLink.PARAM_RETURL, closeUrl);

        String url = LBUtil.startWorkflow("WF_OA_MeetApply", map, false);

        url = OpenLinkBuilder.build(url).setProperty(AIConstant.COLUMN_TITLE, "会议申请").setTarget(OpenLink.TARGET_DIALOG).toLinkFunction();


//        String url = JsUtil.getInstance().generateStartupWorkflowURI("WF_OA_MeetApply", map, null);
//        url = String.format("window.livecloud.open('%s' , 2, {'title':'会议申请'}, null, null, null, null);", url);
        text.append("<div style=\" display: flex; flex-direction: column; gap: 8px;\"><div class=\"field\" style=\" display: flex; gap: .5rem;align-items: center; height: 2rem;\">" +
                "<div class=\"label\" style=\" width: 65px; min-width: 50px;text-align: right;height: 100%;padding-top: .5rem;white-space: pre;align-items: center;ustify-content: flex-end;overflow: hidden; white-space  : nowrap; text-overflow: ellipsis;\">会议室名称:</div>" +
                "<div class=\"content\" style=\"flex: 1; background: var(--dark-screen-active-bg, #F7F9FC);border: 1px solid var(--dark-screen-divider, #E8ECF1); padding: .5rem;border-radius: 6px;\">"+ meetRoomRecord.getName() +"</div>" +
                "</div>"+
                "<div class=\"field\" style=\" display: flex; gap: .5rem;align-items: center; height: 2rem;\">" +
                "<div class=\"label\" style=\" width: 65px; min-width: 50px;text-align: right;height: 100%;padding-top: .5rem;white-space: pre;align-items: center;ustify-content: flex-end;overflow: hidden; white-space  : nowrap; text-overflow: ellipsis;\">类别:</div>" +
                "<div class=\"content\" style=\"flex: 1; background: var(--dark-screen-active-bg, #F7F9FC);border: 1px solid var(--dark-screen-divider, #E8ECF1); padding: .5rem;border-radius: 6px;\">"+ meetRoomRecord.getType() +"</div>" +
                "</div>" +
                "<div class=\"field\" style=\" display: flex; gap: .5rem;align-items: center; height: 2rem;\">" +
                "<div class=\"label\" style=\" width: 65px; min-width: 50px;text-align: right;height: 100%;padding-top: .5rem;white-space: pre;align-items: center;ustify-content: flex-end;overflow: hidden; white-space  : nowrap; text-overflow: ellipsis;\">详细地点:</div>" +
                "<div class=\"content\" style=\"flex: 1; background: var(--dark-screen-active-bg, #F7F9FC);border: 1px solid var(--dark-screen-divider, #E8ECF1); padding: .5rem;border-radius: 6px;\">"+ meetRoomRecord.getDetailSite() +"</div>" +
                "</div>" +
                "<div class=\"field\" style=\" display: flex; gap: .5rem;align-items: center; height: 2rem;\">" +
                "<div class=\"label\" style=\" width: 65px; min-width: 50px;text-align: right;height: 100%;padding-top: .5rem;white-space: pre;align-items: center;ustify-content: flex-end;overflow: hidden; white-space  : nowrap; text-overflow: ellipsis;\">会议室规格:</div>" +
                "<div class=\"content\" style=\"flex: 1; background: var(--dark-screen-active-bg, #F7F9FC);border: 1px solid var(--dark-screen-divider, #E8ECF1); padding: .5rem;border-radius: 6px;\">"+ meetRoomRecord.getSize() +"</div>" +
                "</div>" +
                "<div class=\"field\" style=\" display: flex; gap: .5rem;align-items: center; height: 2rem;\">" +
                "<div class=\"label\" style=\" width: 65px; min-width: 50px;text-align: right;height: 100%;padding-top: .5rem;white-space: pre;align-items: center;ustify-content: flex-end;overflow: hidden; white-space  : nowrap; text-overflow: ellipsis;\">座位数:</div>" +
                "<div class=\"content\" style=\"flex: 1; background: var(--dark-screen-active-bg, #F7F9FC);border: 1px solid var(--dark-screen-divider, #E8ECF1); padding: .5rem;border-radius: 6px;\">"+ meetRoomRecord.getSeatNum() +"</div>" +
                "</div>" +
                "<div class=\"hint\" style=\"\n" +
                "    width: 100%;\n" +
                "    display: flex;\n" +
                "    justify-content: flex-end;\n" +
                "\">" +
                "<button onclick=\""+ url + "\" class=\"link\" style=\"border: none;margin-right: 10px;cursor: pointer;color: var(--dark-screen-hover-text,#fff);background: var(--dark-screen-btn-bg,var(--primary-main));border-radius: 4px;padding: .5rem;\">预定</button> </div>");
    }

    private String buildMeetRoom(List<MeetRoom> meetRoomList, String id) {
        for (MeetRoom meetRoom : meetRoomList) {
            if (meetRoom.getId().equals(id)) {
                return meetRoom.buildMeetRoom();
            }
        }
        return id;
    }
}
