package com.naiterui.ehp.bs.cms.modules.mq.controller;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ExportTaskMqMsg;
import com.drstrong.health.eventtrace.mq.model.GeneralMessage;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.excel.mq.controller.MqController;
import com.naiterui.ehp.bs.cms.modules.excel.service.IExcelService;
import com.naiterui.ehp.bs.cms.modules.mq.service.IMqService;
import com.naiterui.ehp.bs.cms.modules.represent.service.RepresentCommonService;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ModifyClientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @Author: liuyi
 * @CreateTime: 2024-09-03
 * @Description: MQ
 * @Version: 1.0
 */
@Slf4j
@RestController
@RequestMapping("/inner/mq/")
public class InnerMqController {

    @Autowired
    private IMqService mqService;

    @PostMapping("/common/adModifyClient")
    public void adModifyClient(@RequestBody GeneralMessage message) {
        log.info("【{}】---【事件中心回调】---【异步处理换绑】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        mqService.adModifyClient(message);
        log.info("【{}】---【事件中心回调处理成功】---异步处理换绑成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }
}
