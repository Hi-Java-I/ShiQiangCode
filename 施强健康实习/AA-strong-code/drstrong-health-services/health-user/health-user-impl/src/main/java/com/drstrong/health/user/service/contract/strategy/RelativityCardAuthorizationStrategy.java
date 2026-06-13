package com.drstrong.health.user.service.contract.strategy;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.enums.BacklogOperationEnum;
import com.drstrong.health.common.enums.BacklogTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.user.dto.BankCardInfoDTO;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.enums.ContractStatusEnum;
import com.drstrong.health.user.enums.SceneTypeEnum;
import com.drstrong.health.user.enums.TemplateCodeEnum;
import com.drstrong.health.user.handler.MqMessageHandler;
import com.drstrong.health.user.service.contract.IUcUserContractService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/11/9
 */
@Slf4j
@Service
public class RelativityCardAuthorizationStrategy extends ContractStrategy {

    @Autowired
    private IUcUserContractService ucUserContractService;

    @Autowired
    private IDoctorService doctorService;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Value("${health.rocketmq.topic.backlog}")
    private String backlogTopic;

    @Override
    public void agreeContract(Long ucUserId) {
        //关闭亲属卡待办
        try {
            BacklogMqMsg bankCardBacklogMqMsg = new BacklogMqMsg()
                    .setBacklogType(BacklogTypeEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT.getValue())
                    .setBacklogOperation(BacklogOperationEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT_CLOSE.getValue())
                    .setBusinessId(ucUserId);
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, bankCardBacklogMqMsg);
        } catch (Exception e) {
            log.error("关闭医生结算协议待办异常，businessId={}", ucUserId, e);
        }
    }

    @Override
    public SceneTypeEnum getSceneTypeEnum() {
        return SceneTypeEnum.RELATIVITY_CARD_AUTHORIZATION;
    }

    @Override
    public Integer preCheck(Long ucUserId) {
        List<DoctorSimpleUserInfoResponse> doctorList = doctorService.selectDoctorSimpleUserInfoByUcUserIds(Collections.singletonList(ucUserId));
        if (CollectionUtil.isEmpty(doctorList)) {
            throw new BusinessException("用户不存在");
        }
        DoctorSimpleUserInfoResponse doctorEntity = doctorList.get(0);
        //判断是否是亲属卡
        BankCardInfoDTO bankCardInfo = doctorService.getBankCardInfo(Long.valueOf(doctorEntity.getDoctorId()));
        if (bankCardInfo == null || StrUtil.isEmpty(bankCardInfo.getBankCardNum()) || !YesNoEnum.YES.getValue().equals(bankCardInfo.getCardType())) {
            throw new BusinessException("绑定银行卡为本人或已删除银行卡，无需签署合同");
        }
        boolean exist = ucUserContractService.getContractExistByStatus(ucUserId,
                TemplateCodeEnum.RELATIVITY_CARD_AUTHORIZATION_AGREEMENT.getCode(),
                Collections.singletonList(ContractStatusEnum.SIGNATURE_SUCCESS.getCode()));
        return exist ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue();
    }

    @Override
    public LinkedHashMap<String, String> buildParams(DoctorSimpleUserInfoResponse doctorEntity) {
        BankCardInfoDTO bankCardInfo = doctorService.getBankCardInfo(Long.valueOf(doctorEntity.getDoctorId()));
        if (bankCardInfo == null || StrUtil.isEmpty(bankCardInfo.getBankCardNum())) {
            throw new BusinessException("用户银行卡信息异常");
        }
        LinkedHashMap<String, String> entrustToSignTheAgreement = super.buildParams(doctorEntity);
        entrustToSignTheAgreement.put("账户名", bankCardInfo.getName());
        entrustToSignTheAgreement.put("账号", bankCardInfo.getBankCardNum());
        entrustToSignTheAgreement.put("开户行", bankCardInfo.getBankName());
        return entrustToSignTheAgreement;
    }

    @Override
    public Integer needCompanySign() {
        return YesNoEnum.NO.getValue();
    }
}
