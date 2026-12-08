package com.apexinfo.livecloud.server.plugins.product.ai.operate;

import com.apexinfo.livecloud.server.plugins.product.ai.agent.model.RoleModelData;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public interface OperateService {

    public RoleModelData buildAgentModel(HttpServletRequest request, HttpServletResponse response, RoleModelData roleModelData);

}
