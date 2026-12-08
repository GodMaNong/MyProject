package com.apexinfo.livecloud.server.plugins.product.ai.agent;

import com.apex.form.User;
import com.apexinfo.livecloud.server.plugins.product.ai.model.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public interface AgentService {
    /**
     * 构建代理机器人模型
     * @return
     */
    public AgentModel buildAgentModel();

    /**
     * 构建代理机器人模型
     * @return
     */
    public List<VectorQuantity> register();

    /**
     * 前置处理服务
     * @param requestBody
     * @param user
     */
    public void preprocessing(RequestBodyModel requestBody, User user);

    /**
     *
     * @param function
     * @param user
     * @param dataAccumulator
     * @return
     */
    public String processFunction(String function, User user, AtomicReference<StringBuilder> dataAccumulator) throws Exception;

    /**
     *
     * @return
     * @throws Exception
     */
    public String initMessage(String message);

    /**
     *
     * @return
     * @throws Exception
     */
    public List<SessionRecordData> initSessionRecordData();

    /**
     * 可以根据用户信息，初始化提示词
     * @param user
     * @return
     */
    public Map<String, String> initPromptMap(User user, String bonusData);


    /**
     * 构建附件内容
     * @param user
     * @return
     */
    public List<ContentItem> buildAttachContent(User user, String message);

    /**
     * AI用户数据处理（场景，通用智能填表等），非必填
     * @param user
     * @return
     */
    public void parseAIMessage(User user, String message);

}
