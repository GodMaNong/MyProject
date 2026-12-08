package com.apexinfo.livecloud.server.plugins.product.ai;

import com.apexinfo.livecloud.server.common.HttpUrl;
import com.apexinfo.livecloud.server.core.livebos.object.ObjectDefine;
import com.apexinfo.livecloud.server.core.livebos.object.ObjectService;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIFactory;

import java.util.ArrayList;
import java.util.List;

public class AIObjectService extends ObjectService {
    public static final String NAME = "livecloud.server.plugins.product.AI";

    @Override
    public List<ObjectDefine> getMenuObjectDefines() {
        return getObjectDefines();
    }

    @Override
    public List<ObjectDefine> getAuthObjectDefines() {
        return getObjectDefines();
    }

    public List<ObjectDefine> getObjectDefines() {
        return toObjectDefines();
    }
    private List<ObjectDefine> toObjectDefines(){
        List<ObjectDefine> defs = new ArrayList<>();
        ObjectDefine objectDefine = new ObjectDefine();
        objectDefine.setName("AI");
        objectDefine.setDescribe("AI基础功能");
        objectDefine.setUrl(encodeUrl());
        defs.add(objectDefine);
        defs.addAll(AIFactory.getInstance().getObjectDefines());
        return defs;
    }

    private String encodeUrl() {
        return HttpUrl.build()
                .setUri(AIConstant.CONTROLLER_INDEX)
                .setNeedContextPath(false)
                .toUrl();
    }
}