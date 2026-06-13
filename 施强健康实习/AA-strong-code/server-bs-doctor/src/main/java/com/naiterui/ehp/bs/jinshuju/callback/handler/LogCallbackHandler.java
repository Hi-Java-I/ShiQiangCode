package com.naiterui.ehp.bs.jinshuju.callback.handler;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.naiterui.ehp.bs.jinshuju.bean.JinshujuCallback;
import com.naiterui.ehp.bs.jinshuju.bean.JinshujuInfo;
import com.naiterui.ehp.bs.jinshuju.exception.JinshujuException;
import com.naiterui.ehp.bs.jinshuju.service.JinshujuService;

/**
 * 金数据-默认回调日志打印
 */
@Component
public class LogCallbackHandler extends AbstractCallbackHandler {

    @Override
    public JinshujuInfo handle(JinshujuCallback jinshujuCallback, Map<String, Object> context, JinshujuService jinshujuService) throws JinshujuException {
        this.LOGGER.info("量表回调结果：{}", jinshujuCallback);

        return null;
    }
}
