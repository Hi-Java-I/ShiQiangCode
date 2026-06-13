package com.drstrong.health.user.service.contract.impl;

import com.drstrong.health.sleuth.utils.TraceUtil;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.mq.ThirdPartyMappingMqMsg;
import com.drstrong.health.user.handler.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/17 17:51
 */
@Slf4j
@Component
public class UserContractMappingProducer {
    @Value("${health.user.rocketmq.topic.third-party-mapping}")
    private String thirdPartyMappingTopic;


    @Resource
    private MqMessageHandler mqProducer;

    /**
     * 三方服务记录调用环境信息，用于回调
     *
     */
    public void sendContractMapping(String contractNo) {
        ThirdPartyMappingMqMsg message = new ThirdPartyMappingMqMsg();
        message.setBusinessId(contractNo);
        message.setCallbackType(RouteConstant.ASIGN_CONTRACT_RECEIVE);
        message.setEnv(TraceUtil.getCurrentEnv());
        message.setTargetEnv(TraceUtil.getTargetEnv());
        log.info("UserContractMappingProducer sendContractMapping, ThirdPartyMappingMqMsg={}", message);
        mqProducer.sendMsg(thirdPartyMappingTopic, message);
    }
}
