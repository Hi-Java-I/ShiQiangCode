package com.naiterui.ehp.bs.cms.modules.mq.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.mq.ModifyClientMqMsg;
import com.drstrong.health.eventtrace.model.inter.request.InterfaceCallRecordUpdateRequest;
import com.drstrong.health.eventtrace.mq.model.GeneralMessage;
import com.naiterui.ehp.bs.cms.modules.mq.plus.InterfaceCallRecordFacadePlus;
import com.naiterui.ehp.bs.cms.modules.mq.service.IMqService;
import com.naiterui.ehp.bs.cms.modules.represent.service.RepresentCommonService;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ModifyClientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author andy
 * @CDate 2024/11/29
 */
@Slf4j
@Service
public class MqServiceImpl implements IMqService {

    @Autowired
    private RepresentCommonService representCommonService;

    @Autowired
    private InterfaceCallRecordFacadePlus interfaceCallRecordFacadePlus;

    @Override
    public void adModifyClient(GeneralMessage message) {
        if (StrUtil.isEmpty(message.getSerialNumber()) || StrUtil.isEmpty(message.getMessageBody())) {
            log.info("异步处理换绑入参有误 不完整 message:{}", message);
            return;
        }
        ModifyClientMqMsg modifyClientMsg = JSON.parseObject(message.getMessageBody(), ModifyClientMqMsg.class);

        try {
            ModifyClientVO modifyClient = BeanUtil.toBean(modifyClientMsg, ModifyClientVO.class);
            representCommonService.modifyClient(modifyClient);
            representCommonService.modifyIMGroup(modifyClient.getBindCheck(), modifyClient.getOldRepresentId(), modifyClient.getNewRepresentId(), modifyClient.getClientIdList());
            representCommonService.exitGroup(modifyClient);

            interfaceCallRecordFacadePlus.updateInterfaceCallRecord(buildInterfaceCallRecordRequest(modifyClientMsg.getSerialNumber(), YesNoEnum.YES.getValue(), null));
        } catch (Exception e) {
            interfaceCallRecordFacadePlus.updateInterfaceCallRecord(buildInterfaceCallRecordRequest(modifyClientMsg.getSerialNumber(), YesNoEnum.NO.getValue(), StrUtil.sub(e.getMessage(), 0, 100)));

        }

    }

    public InterfaceCallRecordUpdateRequest buildInterfaceCallRecordRequest(String serialNumber, Integer successFlag, String remarks) {
        InterfaceCallRecordUpdateRequest interfaceCallRecordAddRequest = new InterfaceCallRecordUpdateRequest();
        interfaceCallRecordAddRequest.setSerialNumber(serialNumber);
        interfaceCallRecordAddRequest.setSuccessFlag(successFlag);
        interfaceCallRecordAddRequest.setRemarks(remarks);
        return interfaceCallRecordAddRequest;
    }
}