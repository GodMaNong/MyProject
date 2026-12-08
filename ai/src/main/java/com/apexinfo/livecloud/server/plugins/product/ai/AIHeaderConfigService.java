package com.apexinfo.livecloud.server.plugins.product.ai;

import com.apex.form.User;
import com.apex.form.ui.render.RenderException;
import com.apex.i18n.ResourceString;
import com.apex.livebos.config.HeaderItem;
import com.apex.livebos.ui.react.HeaderItemModel;
import com.apex.livebos.ui.react.ReactHeaderRender;
import com.apex.livebos.ui.react.mvc.WelcomePageContext;
import com.apexinfo.livecloud.server.core.Core;
import com.apexinfo.livecloud.server.core.param.ParamConfig;
import com.apexinfo.livecloud.server.plugins.product.ai.server.AIService;
import com.apexinfo.livecloud.server.plugins.product.uischeme.UserProject;
import com.apexinfo.livecloud.server.plugins.product.uischeme.model.UISchemeWelcomePageModel;
import com.apexinfo.livecloud.server.plugins.product.uischeme.mvc.render.header.AbstractHeaderConfigService;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName: AIHeaderConfigService
 * @Description:
 * @Author xiewei
 * @Date 2023/3/9 14:51
 * @Version 1.0
 */
public class AIHeaderConfigService extends AbstractHeaderConfigService {

    @Override
    public List<HeaderItemModel> getIconItems(User user, UISchemeWelcomePageModel welcome, UserProject userProject, WelcomePageContext welcomePageContext) throws Exception {
        try {
            ReactHeaderRender render = new ReactHeaderRender(user, getLiveCloudHeaderItems(user, welcome, userProject, welcomePageContext));
            return render.renderModel();
        } catch (RenderException e) {
            throw new RuntimeException(e);
        }
    }

    private List<HeaderItem> getLiveCloudHeaderItems(User user, UISchemeWelcomePageModel welcome, UserProject userProject, WelcomePageContext welcomePageContext) {
        List<HeaderItem> headerItems = new ArrayList<>();
        if (AIService.getInstance().isAIEnable(user)){
            HeaderItem headerItem = new HeaderItem();
            headerItem.setName(AIConstant.PARAM_AI);
            headerItem.setIconCls(AIConstant.PARAM_AI);
//            headerItem.setUrl(AIService.getInstance().getMasterUrl());
//            HeaderItemRestriction restriction = new HeaderItemRestriction();
//            restriction.addArg("mode", ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_SHOW_MODE, AIConstant.DEFAULT_MODE, String.class));
//            restriction.addArg("url", AIService.getInstance().getIndexUrl());
//            headerItem.setRestriction(restriction);
//            headerItem.setType(ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_SHOW_MODE, AIConstant.DEFAULT_MODE, Integer.class));
            headerItem.setAttribute(ParamConfig.getInstance().getParam(AIConstant.PARAM_AI_SHOW_MODE, AIConstant.DEFAULT_MODE, Integer.class));
            if (headerItem.getAttribute() == 1){
                headerItem.setUrl(AIService.getInstance().getMasterUrl());
            }else {
                headerItem.setUrl(AIService.getInstance().getIndexUrl());
            }
//            headerItem.setUrl(AIService.getInstance().getIndexUrl());
            headerItem.setPlugin(AIConstant.PARAM_TOOLBAR_CODE);

            headerItem.setI18NLabel(new ResourceString(Core.i18n().format(AIConstant.I18N_INTELLIGENT_ASSISTANT)));
            headerItems.add(headerItem);
        }
        return headerItems;
    }
}
