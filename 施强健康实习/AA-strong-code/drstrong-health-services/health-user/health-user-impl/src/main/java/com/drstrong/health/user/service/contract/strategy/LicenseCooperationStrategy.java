package com.drstrong.health.user.service.contract.strategy;

import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.enums.BacklogOperationEnum;
import com.drstrong.health.common.enums.BacklogTypeEnum;
import com.drstrong.health.common.mq.AgentStatusInquiryMsg;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.finance.model.response.AuditStatusResponse;
import com.drstrong.health.third.party.model.esign.asign.request.CreateContractRequest;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.enums.SceneTypeEnum;
import com.drstrong.health.user.feign.IDoctorFeignClient;
import com.drstrong.health.user.handler.MqMessageHandler;
import com.drstrong.health.user.properties.contract.ContractProperties;
import com.drstrong.health.user.remote.TaxStatusRemotePlus;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.utils.StatusUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.List;


/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/11/9
 */
@Slf4j
@Service
public class LicenseCooperationStrategy extends ContractStrategy{

    @Autowired
    private TaxStatusRemotePlus taxStatusRemotePlus;

    @Autowired
    private StatusUtils statusUtils;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private ContractProperties contractProperties;

    @Autowired
    private IDoctorService doctorService;

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Value("${health.rocketmq.topic.backlog}")
    private String backlogTopic;

    @Override
    public void agreeContract(Long ucUserId) {
        //查询意愿认证状态
        List<AuditStatusResponse> status = taxStatusRemotePlus.getAuditStatusByUcUserId(ucUserId);
        log.info("意愿认证状态查询 ucUserId：{}，status：{}", ucUserId, status);
        AgentStatusInquiryMsg msg = new AgentStatusInquiryMsg();
        msg.setUcUserId(ucUserId);
        msg.setFlag(1);
        //若未 审核成功 则需要 实名信息认证
        if (statusUtils.isAuditSuccess(status)) {
            log.info("发起 霖珑云 静默签署 ucUserId：{}", msg.getUcUserId());
            //合作协议静默签署
            mqMessageHandler.sendMsg(contractProperties.getProtocolTopic(), contractProperties.getProtocolTag(), msg);
        } else {
            log.info("发起 霖珑云 实名信息认证 ucUserId：{}", msg.getUcUserId());
            //实名信息认证
            mqMessageHandler.sendMsg(contractProperties.getAuthenticationTopic(), contractProperties.getAuthenticationTag(), msg);
        }
        Long doctorId = doctorService.getDoctorIdByUcDoctorId(ucUserId);
        //关闭医生结算协议待办
        expireBacklogForSettlement(doctorId);
        //关闭医生添加银行卡待办
        expireBacklogForBankCard(doctorId);
        //关闭税务相关合同更新待办
        expireBacklogForTaxUpdate(doctorId);
    }

    @Override
    public SceneTypeEnum getSceneTypeEnum() {
        return SceneTypeEnum.LICENSE_COOPERATION;
    }

    @Override
    public Integer preCheck(Long ucUserId) {
        return null;
    }

    @Override
    public LinkedHashMap<String, String> buildParams(DoctorSimpleUserInfoResponse doctorEntity) {
        return super.buildParams(doctorEntity);
    }

    private void expireBacklogForSettlement(Long doctorId) {
        try {
            BacklogMqMsg bankCardBacklogMqMsg = new BacklogMqMsg()
                    .setBacklogType(BacklogTypeEnum.DOCTOR_CONFIRM_SETTLEMENT_AGREEMENT.getValue())
                    .setBacklogOperation(BacklogOperationEnum.DOCTOR_CONFIRM_SETTLEMENT_AGREEMENT_CLOSE.getValue())
                    .setBusinessId(doctorId);
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, bankCardBacklogMqMsg);
        } catch (Exception e) {
            log.error("关闭医生结算协议待办异常，businessId={}", doctorId, e);
        }
    }

    private void expireBacklogForBankCard(Long doctorId) {
        //判断是否已绑定银行卡
        Boolean isBindBankCard = doctorFeignClient.isBindBankCard(doctorId).getData().get(0);
        if (isBindBankCard) {
            try {
                BacklogMqMsg bankCardBacklogMqMsg = new BacklogMqMsg()
                        .setBacklogType(BacklogTypeEnum.DOCTOR_BIND_BANK_CARD.getValue())
                        .setBacklogOperation(BacklogOperationEnum.DOCTOR_BIND_BANK_CARD_CLOSE.getValue())
                        .setBusinessId(doctorId);
                mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, bankCardBacklogMqMsg);
            } catch (Exception e) {
                log.error("关闭医生银行卡待办异常，businessId={}", doctorId, e);
            }
        }
    }

    private void expireBacklogForTaxUpdate(Long doctorId) {
        try {
            BacklogMqMsg bankCardBacklogMqMsg = new BacklogMqMsg()
                    .setBacklogType(BacklogTypeEnum.DOCTOR_TAX_UPDATE.getValue())
                    .setBacklogOperation(BacklogOperationEnum.DOCTOR_TAX_UPDATE_CLOSE.getValue())
                    .setBusinessId(doctorId);
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, bankCardBacklogMqMsg);
            log.info("关闭医生税务相关合同更新待办 doctorId:{}", doctorId);
        } catch (Exception e) {
            log.error("关闭税务相关合同更新待办异常，businessId={}", doctorId, e);
        }
    }
}
