package com.apexinfo.livecloud.server.plugins.product.livelihood.appeal.mcp.service;

import com.apexinfo.livecloud.server.plugins.product.mcp.model.api.FunctionParam;
import com.apexinfo.livecloud.server.plugins.product.mcp.model.api.FunctionParamData;
import com.apexinfo.livecloud.server.plugins.product.mcp.model.api.FunctionType;
import com.apexinfo.livecloud.server.plugins.product.mcp.service.inputParam.AbstractMcpInputService;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName: McpAppealDataInputService
 * @Description: TODO
 * @Author chr
 * @Date 2026/07/28 17:03
 * @Version 1.0
 */
public class McpAppealDataInputService extends AbstractMcpInputService {

    public FunctionParam process() {
        FunctionParam functionParam = this.buildDefaultFunctionParam();
        Map<String, FunctionParamData> properties = new HashMap<>();
        properties.put("sql", new FunctionParamData("查询sql", FunctionType.STRING.getName(), "查询sql（必填）"));
        properties.put("description", new FunctionParamData("描述", FunctionType.STRING.getName(), "描述（必填）"));
        functionParam.setProperties(properties);
        return functionParam;
    }
}
