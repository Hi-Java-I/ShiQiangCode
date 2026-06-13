package com.drstrong.health.user.service.tax.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.enums.AgencyIdEnum;
import com.drstrong.health.common.enums.OperateTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.AgentStatusInquiryMsg;
import com.drstrong.health.finance.model.enums.AuditStatusEnum;
import com.drstrong.health.finance.model.enums.TaxStatusEnum;
import com.drstrong.health.finance.model.request.SendLogRequest;
import com.drstrong.health.finance.model.request.UpdateTaxStatusRequest;
import com.drstrong.health.finance.model.response.TaxStatusResponse;
import com.drstrong.health.user.dto.request.contract.AccountReSignRequest;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.entity.UcUserContractEntity;
import com.drstrong.health.user.enums.CompanyTypeEnum;
import com.drstrong.health.user.enums.ContractStatusEnum;
import com.drstrong.health.user.enums.SceneTypeEnum;
import com.drstrong.health.user.enums.TemplateCodeEnum;
import com.drstrong.health.user.mq.service.UserMqService;
import com.drstrong.health.user.remote.TaxStatusRemotePlus;
import com.drstrong.health.user.service.agreement.IContractAgreementTemplateService;
import com.drstrong.health.user.service.contract.IUcUserContractService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.IDrRecordRelationService;
import com.drstrong.health.user.service.tax.ITaxService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/24
 */
@Slf4j
@Service
public class TaxServiceImpl implements ITaxService {

    /**
     * 实名阶段
     */
    private static final Integer REAL_NAME_STAGE = 0;

    /**
     * 签署阶段
     */
    private static final Integer SIGN_STAGE = 1;

    @Autowired
    private UserMqService userMqService;

    @Autowired
    private IUcUserContractService ucUserContractService;

    @Autowired
    private TaxStatusRemotePlus taxStatusRemotePlus;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private IDrRecordRelationService drRecordRelationService;

    @Resource
    private IContractAgreementTemplateService contractAgreementTemplateService;

    @Override
    public void reCertify(String operatorUserName, Long taxId) {
        TaxStatusResponse statusResponse = taxStatusRemotePlus.selectById(taxId);
        // 查询意愿认证状态是否为审核失败
        if (AuditStatusEnum.AUDIT_FAILED.getValue().equals(statusResponse.getAuditStatus()) || AuditStatusEnum.PENDING.getValue().equals(statusResponse.getAuditStatus())) {
            auditStatusFail(operatorUserName, taxId);
        } else if (TaxStatusEnum.FAIL.getValue().equals(statusResponse.getTaxStatus())) {
            // 查询税务认证状态是否为审核失败
            taxStatusFail(operatorUserName, taxId);
        } else {
            throw new BusinessException("仅意愿认证状态为审核不通过或挂起，或税务状态为审核失败时才可操作");
        }
        Long ucUserId = statusResponse.getUcUserId();
        String templateCode = contractAgreementTemplateService.queryLastTemplateCodeBySceneType(SceneTypeEnum.LICENSE_COOPERATION.getCode());
        UcUserContractEntity ucUserContractEntity = ucUserContractService.getContract(ucUserId, templateCode, ContractStatusEnum.SIGNATURE_SUCCESS.getCode(), AgencyIdEnum.TONG_LU_NEW.getCode());
        if (ucUserContractEntity == null) {
            throw new BusinessException("此账户未签署授权合作协议");
        }
        // 拼装AgentStatusInquiryMsg
        AgentStatusInquiryMsg msg = new AgentStatusInquiryMsg();
        msg.setUcUserId(ucUserId);
        msg.setTenantId(statusResponse.getAgencyId());
        userMqService.realNameInformationAuthentication(msg);
    }

    @Override
    public void reSign(AccountReSignRequest accountReSignRequest) {
        List<Long> ucUserIds = accountReSignRequest.getUcUserIds();
        for (Long ucUserId : ucUserIds) {
            AgentStatusInquiryMsg msg = new AgentStatusInquiryMsg();
            msg.setFlag(accountReSignRequest.getFlag());
            if (accountReSignRequest.getAgencyId() != null) {
                msg.setTenantId(accountReSignRequest.getAgencyId());
            }
            Integer count = ucUserContractService.cancelContract(ucUserId, Arrays.asList(TemplateCodeEnum.AUTHORIZED_AGENCY_AGREEMENT.getCode(), TemplateCodeEnum.MEDICAL_COOPERATION_AGREEMENT.getCode()));
            log.info("已作废合同数量:{}", count);
            if (REAL_NAME_STAGE.equals(accountReSignRequest.getStage())) {
                msg.setUcUserId(ucUserId);
                userMqService.realNameInformationAuthentication(msg);
            } else {
                List<DoctorSimpleUserInfoResponse> doctorList = doctorService.selectDoctorSimpleUserInfoByUcUserIds(Collections.singletonList(ucUserId));
                if (CollectionUtil.isEmpty(doctorList)) {
                    log.warn("用户不存在,ucDoctorId:{}", ucUserId);
                }
                DoctorSimpleUserInfoResponse doctorEntity = doctorList.get(0);
                Integer agencyId = msg.getTenantId() != null ? msg.getTenantId() : drRecordRelationService.selectAgencyIdByDoctorId(doctorEntity.getDoctorId().longValue());
                msg.setUcUserId(ucUserId);
                msg.setIdNo(doctorEntity.getIdCard());
                msg.setTenantId(agencyId);
                userMqService.signProtocol(msg);
            }
        }
    }

    /**
     * 意愿认证失败
     */
    private void auditStatusFail(String operatorUserName, Long taxId) {
        log.info("意愿认证审核不通过或挂起，重新认证，taxId【{}】，操作人【{}】", taxId, operatorUserName);
        //生成操作记录
        SendLogRequest sendLogRequest = new SendLogRequest();
        sendLogRequest.setUcUserId(Long.valueOf(OperateTypeEnum.CMS.getCode()));
        sendLogRequest.setUserName(operatorUserName);
        sendLogRequest.setTaxId(taxId);
        sendLogRequest.setOperateContent("重新认证");
        sendLogRequest.setRemark("重新发起意愿状态认证");
        sendLogRequest.setUploaderType(OperateTypeEnum.CMS.getCode());
        taxStatusRemotePlus.sendLog(sendLogRequest);
    }

    /**
     * 税务认证失败
     */
    private void taxStatusFail(String operatorUserName, Long taxId) {
        log.info("税务认证失败，重新认证，taxId【{}】，操作人【{}】", taxId, operatorUserName);
        UpdateTaxStatusRequest updateTaxStatusRequest = UpdateTaxStatusRequest.builder().beforeTaxStatus(TaxStatusEnum.FAIL.getValue())
                .afterTaxStatus(TaxStatusEnum.ING.getValue())
                .operateId(Long.valueOf(OperateTypeEnum.CMS.getCode()))
                .operateName(operatorUserName)
                .operateType(OperateTypeEnum.CMS.getCode())
                .id(taxId)
                .flag(YesNoEnum.YES.getValue())
                .operateContent("重新认证")
                .remark("重新发起税务认证").build();
        taxStatusRemotePlus.updateTaxStatus(updateTaxStatusRequest);
    }
}
