package com.naiterui.ehp.bs.jinshuju.callback.handler;

import java.util.Map;

import com.naiterui.ehp.bs.jinshuju.bean.JinshujuCallback;
import com.naiterui.ehp.bs.jinshuju.bean.JinshujuInfo;
import com.naiterui.ehp.bs.jinshuju.exception.JinshujuException;
import com.naiterui.ehp.bs.jinshuju.service.JinshujuService;

/**
 * 处理金数据回调实际业务逻辑
 *
 */
public interface CallbackHandler {

    JinshujuInfo handle(JinshujuCallback jinshujuCallback,
                        Map<String, Object> context,
                        JinshujuService jinshujuService) throws JinshujuException;

}
