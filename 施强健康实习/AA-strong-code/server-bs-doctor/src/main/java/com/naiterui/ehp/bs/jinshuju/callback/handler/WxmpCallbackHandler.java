package com.naiterui.ehp.bs.jinshuju.callback.handler;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.naiterui.ehp.bs.jinshuju.bean.JinshujuCallback;
import com.naiterui.ehp.bs.jinshuju.bean.JinshujuInfo;
import com.naiterui.ehp.bs.jinshuju.constants.JinshujuConstants;
import com.naiterui.ehp.bs.jinshuju.exception.JinshujuException;
import com.naiterui.ehp.bs.jinshuju.service.JinshujuService;

/**
 * 金数据-限制服务号粉丝填处理策略
 *
 */
@Component
public class WxmpCallbackHandler extends AbstractCallbackHandler {

    @Override
    public JinshujuInfo handle(JinshujuCallback jinshujuCallback, Map<String, Object> context,
                               JinshujuService jinshujuService) throws JinshujuException {

        // 自定义扩展属性
        String openId = jinshujuCallback.getEntry().getOrDefault(JinshujuConstants.JINSHUJU_WX_OPENID_KEY, "").toString();
        String bizId = jinshujuCallback.getEntry().getOrDefault(JinshujuConstants.JINSHUJU_EXTRA_KEY, "").toString();
        String formId = jinshujuCallback.getForm();

        /*if (StringUtils.isAnyEmpty(openId, formId)) {
            throw new JinshujuException(JinshujuExceptionCodes.CALLBACK_NOT_COMPLETE);
        }
        */

        jinshujuCallback.setBizId(bizId);
        jinshujuCallback.setOpenId(openId);
        jinshujuCallback.setFormId(formId);

        return jinshujuService.convertToInfo(jinshujuCallback);

    }
}
