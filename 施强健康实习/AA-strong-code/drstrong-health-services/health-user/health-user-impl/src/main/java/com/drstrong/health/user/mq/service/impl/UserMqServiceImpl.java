package com.drstrong.health.user.mq.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.AgentStatusInquiryMsg;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.finance.model.enums.AuditStatusEnum;
import com.drstrong.health.finance.model.enums.TaxStatusEnum;
import com.drstrong.health.finance.model.request.QueryFaceDataRequest;
import com.drstrong.health.finance.model.request.UpdateTaxStatusRequest;
import com.drstrong.health.finance.model.response.TaxStatusResponse;
import com.drstrong.health.finance.model.response.UcFaceResponse;
import com.drstrong.health.third.party.enums.LinLongBizEnum;
import com.drstrong.health.third.party.model.tax.linlong.request.*;
import com.drstrong.health.third.party.model.tax.linlong.response.BizStatusModel;
import com.drstrong.health.user.cache.SignProtocolCacheManager;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.entity.DrLicenceEntity;
import com.drstrong.health.user.entity.UcUserContractEntity;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.enums.*;
import com.drstrong.health.user.handler.MqMessageHandler;
import com.drstrong.health.user.mq.service.UserMqService;
import com.drstrong.health.user.properties.contract.ContractProperties;
import com.drstrong.health.user.remote.FinanceRemotePlus;
import com.drstrong.health.user.remote.LinLongTaxFacadePlus;
import com.drstrong.health.user.remote.TaxStatusRemotePlus;
import com.drstrong.health.user.service.agreement.IContractAgreementTemplateService;
import com.drstrong.health.user.service.contract.IUcUserContractService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.IDrLicenceService;
import com.drstrong.health.user.service.doctor.IDrRecordRelationService;
import com.drstrong.health.user.service.ucenter.IUcUserService;
import com.drstrong.health.user.utils.LinLongUtils;
import com.drstrong.health.user.utils.StatusUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/20
 */
@Slf4j
@Service
public class UserMqServiceImpl implements UserMqService {

    @Autowired
    private LinLongTaxFacadePlus linLongTaxFacadePlus;

    @Autowired
    private IUcUserService ucUserService;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private IDrRecordRelationService drRecordRelationService;

    @Resource
    private IDrLicenceService drLicenceService;

    @Autowired
    private TaxStatusRemotePlus taxStatusRemotePlus;

    @Autowired
    private StatusUtils statusUtils;

    @Autowired
    private IUcUserContractService ucUserContractService;

    @Autowired
    private IContractAgreementTemplateService contractAgreementTemplateService;

    @Resource
    private ContractProperties contractProperties;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private SignProtocolCacheManager signProtocolCacheManager;

    @Resource
    private FinanceRemotePlus financeRemotePlus;

    @Resource
    private LinLongUtils linLongUtils;

    @Value("${img.url}")
    private String imgUrl;

    @Value("${doctor.licence.prefix}")
    private String prefix;

    @Value("${user.audit.delay.second}")
    private Long userAuditDelaySecond;

    @Value("${user.audit.max.times:10}")
    private Long userAuditMaxTimes;

    @Value("${health.rocketmq.topic.backlog}")
    private String backlogTopic;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void realNameInformationAuthentication(AgentStatusInquiryMsg msg) {
        Long ucUserId = msg.getUcUserId();
        List<DoctorSimpleUserInfoResponse> doctorList = doctorService.selectDoctorSimpleUserInfoByUcUserIds(Collections.singletonList(ucUserId));
        if (CollectionUtil.isEmpty(doctorList)) {
            throw new BusinessException("用户不存在");
        }
        DoctorSimpleUserInfoResponse doctorEntity = doctorList.get(0);
        Long doctorId = Long.valueOf(doctorEntity.getDoctorId());
        Integer agencyId = msg.getTenantId() != null ? msg.getTenantId() : drRecordRelationService.selectAgencyIdByDoctorId(doctorId);
        DrLicenceEntity drLicenceEntity = drLicenceService.selectByDoctorIdAndType(doctorId, LicenceTypeEnum.ID_CARD.getCode());
        UcUserEntity ucUserEntity = ucUserService.getById(ucUserId);
        String[] idNo = drLicenceEntity.getUrl().split(StrUtil.COMMA);
        UserAuditRequest userAuditRequest = new UserAuditRequest();
        userAuditRequest.setUserName(doctorEntity.getName());
        userAuditRequest.setMobile(ucUserEntity.getMobile());
        userAuditRequest.setIdNo(doctorEntity.getIdCard());
        userAuditRequest.setIdFront(downloadDoctorUrlBase64(idNo[0]));
        userAuditRequest.setIdBack(downloadDoctorUrlBase64(idNo[1]));

        QueryFaceDataRequest queryFaceDataRequest = new QueryFaceDataRequest();
        queryFaceDataRequest.setUcUserId(doctorEntity.getUcDoctorId());
        queryFaceDataRequest.setAccountType(AccountTypeEnum.DOCTOR.getValue());
        queryFaceDataRequest.setIsSuccess(true);
        UcFaceResponse ucFaceResponse = financeRemotePlus.queryFaceData(queryFaceDataRequest);

        userAuditRequest.setFacePic(ucFaceResponse != null && ucFaceResponse.getFaceUrl() != null ? downloadUrlBase64(ucFaceResponse.getFaceUrl()) : downloadDoctorUrlBase64(doctorEntity.getHeadUrl()));
        userAudit(userAuditRequest, agencyId, msg.getUcUserId());
//        //海南医生，需要查询海南+桐庐，flag为1时 程序调用时，
//        if (AgencyEnum.isHaiNan(agencyId) && YesNoEnum.isYes(msg.getFlag())) {
//            userAudit(userAuditRequest, AgencyEnum.TONGLU.getCode(), msg.getUcUserId());
//        }
        AgentStatusInquiryMsg request = new AgentStatusInquiryMsg();
        request.setUcUserId(ucUserId);
        request.setFlag(msg.getFlag());
        request.setIdNo(doctorEntity.getIdCard());
        request.setTenantId(agencyId);
        //默认8分钟后发起静默签署
        mqMessageHandler.sendSelfDefineDelayMsg(contractProperties.getProtocolTopic(), contractProperties.getProtocolTag(), userAuditDelaySecond, request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signProtocol(AgentStatusInquiryMsg msg) {
        //自然人代办状态查询
        List<BizStatusModel> bizResult = Lists.newArrayList();
        bizResult.add(userBizAudit(msg));
//        if (AgencyEnum.isHaiNan(msg.getTenantId()) && YesNoEnum.isYes(msg.getFlag())) {
//            //海南医生，需要查询海南+桐庐
//            AgentStatusInquiryMsg tongluMsg = BeanUtil.toBean(msg, AgentStatusInquiryMsg.class);
//            tongluMsg.setTenantId(AgencyEnum.TONGLU.getCode());
//            bizResult.add(userBizAudit(tongluMsg));
//        }

        if (statusUtils.isIng(bizResult)) {
            long retryTimes = signProtocolCacheManager.incrTimes(msg.getUcUserId());
            if (userAuditMaxTimes >= retryTimes) {
                log.info("三方未返回结果，用户调取意愿认证接口进行重试, 重试次数：{}, params:{}", retryTimes, msg);
                mqMessageHandler.sendSelfDefineDelayMsg(contractProperties.getProtocolTopic(), contractProperties.getProtocolTag(), userAuditDelaySecond, msg);
            } else {
                log.error("三方未返回结果，用户调取意愿认证接口已达到最大重试次数:{}, params:{}", retryTimes, msg);
                taxStatusRemotePlus.updateAuditStatus(msg.getUcUserId(), msg.getTenantId(), AuditStatusEnum.AUDIT_FAILED.getValue(), "三方结果未返回");
            }
            return;
        }

        if (statusUtils.isAllSuccess(bizResult)) {
            signProtocolCacheManager.delTimes(msg.getUcUserId());
            String templateCode = contractAgreementTemplateService.queryLastTemplateCodeBySceneType(SceneTypeEnum.LICENSE_COOPERATION.getCode());
            //获取委托合作协议
            UcUserContractEntity aSignContract = ucUserContractService.getContract(msg.getUcUserId(), templateCode,
                    ContractStatusEnum.SIGNATURE_SUCCESS.getCode(), AgencyIdEnum.TONG_LU_NEW.getCode());
            //调用霖珑云，上传合同
            uploadUserContract(msg, aSignContract);
//            //调用霖珑云，签署委托代签协议
//            userFile(msg, aSignContract);
//            //调用霖珑云，生成静默授权协议
//            contractApply(msg, aSignContract);
        } else {
            signProtocolCacheManager.setBizAuditError(bizResult);
        }
    }

    private void userAudit(UserAuditRequest userAuditRequest, Integer agencyId, Long ucUserId) {
        userAuditRequest.setTenantId(agencyId);
        //判断是否意愿认证成功
        TaxStatusResponse taxStatusResponse = taxStatusRemotePlus.selectByUcUserIdAndAgencyId(ucUserId, agencyId);
        if (AuditStatusEnum.AUDITING.getValue().equals(taxStatusResponse.getAuditStatus())) {
            log.info("用户【{}】,税务状态已存在【{}】状态,不重新意愿认证", ucUserId, AuditStatusEnum.getDescriptionByValue(taxStatusResponse.getAuditStatus()));
            return;
        }
        //单个自然人代办申请
        UserAuditRequest request = BeanUtil.toBean(userAuditRequest, UserAuditRequest.class);
        request.setTenantId(linLongUtils.convertTenantId(userAuditRequest.getTenantId()));
        linLongTaxFacadePlus.userAudit(request);
        log.info("单个自然人代办申请成功，申请人【{}】，关联企业【{}】，TenantId【{}】", ucUserId, AgencyEnum.getDescriptionByValue(agencyId), request.getTenantId());
        //更新税务状态表
        taxStatusRemotePlus.updateAuditStatus(ucUserId, agencyId, AuditStatusEnum.AUDITING.getValue(), AuditStatusEnum.AUDITING.getDesc());

    }

    private void uploadUserContract(AgentStatusInquiryMsg msg, UcUserContractEntity aSignContract) {
        //调用霖珑云签署
        boolean success = contractUpload(msg, aSignContract);
        log.info("上传已签署的合同，申请人【{}】，关联企业【{}】，状态【{}】", msg.getUcUserId(), AgencyEnum.getDescriptionByValue(msg.getTenantId()), success);
        //更改状态为 审核中
        if (success) {
            updateTaxStatus(msg);
        }
    }

    private void contractApply(AgentStatusInquiryMsg msg, UcUserContractEntity aSignContract) {
        //1.查询霖珑云 对接 合同是否存在
        List<UcUserContractEntity> linLongContractList = ucUserContractService.getContractList(msg.getUcUserId(), Collections.singletonList(TemplateCodeEnum.AUTHORIZED_AGENCY_AGREEMENT.getCode()),
                Arrays.asList(ContractStatusEnum.SIGNATURE_SUCCESS.getCode(), ContractStatusEnum.SIGNING.getCode(), ContractStatusEnum.WAITING_SIGNATURE.getCode()), AgencyIdEnum.TRIPARTITE_COMPANY.getCode());
        //2.授权代理协议
        if (CollUtil.isEmpty(linLongContractList)) {
            authorizedAgencyAgreement(msg, aSignContract, null);
        } else if (ContractStatusEnum.WAITING_SIGNATURE.getCode().equals(linLongContractList.get(0).getContractStatus())) {
            authorizedAgencyAgreement(msg, aSignContract, linLongContractList.get(0));
        } else {
            String contractName = contractAgreementTemplateService.queryTemplateByCode(linLongContractList.get(0).getTemplateCode()).getTemplateName();
            log.info("存在【{}】，【合同编号】：{}，【合同状态】：{}", contractName, linLongContractList.get(0).getContractNo(), ContractStatusEnum.getValueByCode(linLongContractList.get(0).getContractStatus()));
        }
        List<UcUserContractEntity> medicalList = ucUserContractService.getContractList(msg.getUcUserId(), Collections.singletonList(TemplateCodeEnum.MEDICAL_COOPERATION_AGREEMENT.getCode()),
                Arrays.asList(ContractStatusEnum.SIGNATURE_SUCCESS.getCode(), ContractStatusEnum.SIGNING.getCode(), ContractStatusEnum.WAITING_SIGNATURE.getCode()), null);

        Map<Integer, UcUserContractEntity> agencyContractMap = medicalList.stream().collect(Collectors.toMap(UcUserContractEntity::getAgencyId, v -> v, (v1, v2) -> v1));
        //3.医疗合作协议 海南医生，需要签署海南+桐庐
        medicalCooperationAgreement(msg, aSignContract, agencyContractMap.get(linLongUtils.convertTenantId(msg.getTenantId())));
        //4.更改税务状态
        updateTaxStatus(msg);
//        if (AgencyEnum.isHaiNan(msg.getTenantId()) && YesNoEnum.isYes(msg.getFlag())) {
//            AgentStatusInquiryMsg tongluMsg = BeanUtil.toBean(msg, AgentStatusInquiryMsg.class);
//            tongluMsg.setTenantId(AgencyEnum.TONGLU.getCode());
//            medicalCooperationAgreement(tongluMsg, aSignContract, agencyContractMap.get(tongluMsg.getTenantId()));
//            updateTaxStatus(tongluMsg);
//        }
    }

    /**
     * 授权代理协议 签署
     */
    private void authorizedAgencyAgreement(AgentStatusInquiryMsg msg, UcUserContractEntity aSignContract, UcUserContractEntity contractEntity) {
        UcUserContractEntity ucUserContractEntity = contractEntity == null ? saveContract(TemplateCodeEnum.AUTHORIZED_AGENCY_AGREEMENT.getCode(), aSignContract.getUserId(), AgencyIdEnum.TRIPARTITE_COMPANY.getName(), aSignContract.getSecondParty(), AgencyIdEnum.TRIPARTITE_COMPANY.getCode()) : contractEntity;
        //调用霖珑云签署
        boolean success = contractApply(msg, aSignContract.getSecondParty(), TemplateCodeEnum.AUTHORIZED_AGENCY_AGREEMENT.getCode());
        log.info("签署授权代理协议，申请人【{}】，关联企业【{}】，状态【{}】", msg.getUcUserId(), AgencyEnum.getDescriptionByValue(msg.getTenantId()), success);
        //更改状态为 审核中
        if (success) {
            updateContract(ucUserContractEntity);
        }
    }

    /**
     * 医疗合作协议 签署
     */
    private void medicalCooperationAgreement(AgentStatusInquiryMsg msg, UcUserContractEntity aSignContract, UcUserContractEntity agencyContract) {
        if (agencyContract == null || ContractStatusEnum.WAITING_SIGNATURE.getCode().equals(agencyContract.getContractStatus())) {
            UcUserContractEntity ucUserContractEntity = agencyContract == null ? saveContract(TemplateCodeEnum.MEDICAL_COOPERATION_AGREEMENT.getCode(), aSignContract.getUserId(), aSignContract.getSecondParty(), AgencyIdEnum.getNameByCode(linLongUtils.convertTenantId(msg.getTenantId())), linLongUtils.convertTenantId(msg.getTenantId())) : agencyContract;
            //调用霖珑云签署
            boolean success = contractApply(msg, aSignContract.getSecondParty(), TemplateCodeEnum.MEDICAL_COOPERATION_AGREEMENT.getCode());
            log.info("签署医疗合作协议，申请人【{}】，关联企业【{}】，状态【{}】", msg.getUcUserId(), AgencyEnum.getDescriptionByValue(msg.getTenantId()), success);
            if (success) {
                //更改状态为 审核中
                updateContract(ucUserContractEntity);
            }
        } else {
            String contractName = contractAgreementTemplateService.queryTemplateByCode(agencyContract.getTemplateCode()).getTemplateName();
            log.info("存在【{}】，【合同编号】：{}，【合同状态】：{}", contractName, agencyContract.getContractNo(), ContractStatusEnum.getValueByCode(agencyContract.getContractStatus()));
        }
    }

    private void updateTaxStatus(AgentStatusInquiryMsg msg) {
        //更改税务状态
        TaxStatusResponse taxStatusResponse = taxStatusRemotePlus.selectByUcUserIdAndAgencyId(msg.getUcUserId(), msg.getTenantId());
        if (TaxStatusEnum.WAIT.getValue().equals(taxStatusResponse.getTaxStatus())) {
            UpdateTaxStatusRequest updateTaxStatusRequest = UpdateTaxStatusRequest.builder().beforeTaxStatus(TaxStatusEnum.WAIT.getValue())
                    .afterTaxStatus(TaxStatusEnum.FACE_WAIT.getValue())
                    .operateId(Long.valueOf(OperateTypeEnum.SYSTEM.getCode()))
                    .operateName(OperateTypeEnum.SYSTEM.getValue())
                    .operateType(OperateTypeEnum.SYSTEM.getCode())
                    .id(taxStatusResponse.getId())
                    .flag(YesNoEnum.YES.getValue()).build();
            taxStatusRemotePlus.updateTaxStatus(updateTaxStatusRequest);
        } else {
            log.info("不支持税务状态修改，用户【{}】，关联企业【{}】，当前税服务状态【{}】", msg.getUcUserId(), AgencyEnum.getDescriptionByValue(msg.getTenantId()), TaxStatusEnum.getDescriptionByValue(taxStatusResponse.getTaxStatus()));
        }
    }

    private boolean contractApply(AgentStatusInquiryMsg msg, String userName, String templateCode) {
        ContractApplyRequest contractApplyRequest = new ContractApplyRequest();
        contractApplyRequest.setTenantId(linLongUtils.convertTenantId(msg.getTenantId()));
        contractApplyRequest.setContractTemplateCode(templateCode);
        contractApplyRequest.setUserName(userName);
        contractApplyRequest.setIdNo(msg.getIdNo());
        return linLongTaxFacadePlus.contractApply(contractApplyRequest);
    }

    private boolean contractUpload(AgentStatusInquiryMsg msg, UcUserContractEntity ucUserContractEntity) {
        ContractUploadRequest contractUploadRequest = new ContractUploadRequest();
        contractUploadRequest.setTenantId(linLongUtils.convertTenantId(msg.getTenantId()));
        //原CODE 随便一个即可
        contractUploadRequest.setContractTemplateCode(TemplateCodeEnum.AUTHORIZED_AGENCY_AGREEMENT.getCode());
        contractUploadRequest.setUserName(ucUserContractEntity.getSecondParty());
        contractUploadRequest.setIdNo(msg.getIdNo());
        contractUploadRequest.setFileUrl(ucUserContractEntity.getContractUrl());
        return linLongTaxFacadePlus.contractUpload(contractUploadRequest);
    }


    private void userFile(AgentStatusInquiryMsg msg, UcUserContractEntity ucUserContractEntity) {
        UserFileRequest userFileRequest = new UserFileRequest();
        userFileRequest.setUserName(ucUserContractEntity.getSecondParty());
        userFileRequest.setIdNo(msg.getIdNo());
        userFileRequest.setFile(downloadUrlBase64(ucUserContractEntity.getContractUrl()));
        userFileRequest.setTenantId(linLongUtils.convertTenantId(msg.getTenantId()));
        linLongTaxFacadePlus.userFile(userFileRequest);
        log.info("签署委托代签协议成功，申请人【{}】，关联企业【{}】", msg.getUcUserId(), AgencyEnum.getDescriptionByValue(msg.getTenantId()));
    }

    private BizStatusModel userBizAudit(AgentStatusInquiryMsg msg) {
        UserBizStatusRequest userBizStatusRequest = BeanUtil.toBean(msg, UserBizStatusRequest.class);
        userBizStatusRequest.setTenantId(linLongUtils.convertTenantId(msg.getTenantId()));
        BizStatusModel bizStatusModel = linLongTaxFacadePlus.userBizAudit(userBizStatusRequest);
        if (bizStatusModel == null) {
            return new BizStatusModel();
        }
        log.info("自然人代办状态登记，申请人【{}】，关联企业【{}】，登记状态【{}】", msg.getUcUserId(), AgencyEnum.getDescriptionByValue(msg.getTenantId()), LinLongBizEnum.getDescriptionByValue(bizStatusModel.getCode()));
        //更新税务状态表
        taxStatusRemotePlus.updateAuditStatus(msg.getUcUserId(), msg.getTenantId(), LinLongBizEnum.getStrongValueByValue(bizStatusModel.getCode()), LinLongBizEnum.getDescriptionByValue(bizStatusModel.getCode()));

        return bizStatusModel;
    }

    private UcUserContractEntity saveContract(String templateCode, Long ucUserId, String secondParty, String firstParty, Integer agencyId) {
        UcUserContractEntity ucUserContractEntity = new UcUserContractEntity();
        ucUserContractEntity.setTemplateCode(templateCode);
        ucUserContractEntity.setContractStatus(ContractStatusEnum.WAITING_SIGNATURE.getCode());
        ucUserContractEntity.setPlatformType(CompanyTypeEnum.LIN_LONG_YUN.getCode());
        ucUserContractEntity.setUserId(ucUserId);
        ucUserContractEntity.setSecondParty(secondParty);
        ucUserContractEntity.setFirstParty(firstParty);
        ucUserContractEntity.setAgencyId(agencyId);
        ucUserContractService.save(ucUserContractEntity);
        return ucUserContractEntity;
    }

    private void updateContract(UcUserContractEntity ucUserContractEntity) {
        ucUserContractEntity.setContractStatus(ContractStatusEnum.SIGNING.getCode());
        ucUserContractService.updateById(ucUserContractEntity);
    }


    public String downloadDoctorUrlBase64(String url) {
        byte[] bytes = HttpUtil.downloadBytes(imgUrl + prefix + url);
        return Base64.getEncoder().encodeToString(bytes);
    }

    public String downloadUrlBase64(String url) {
        byte[] bytes = HttpUtil.downloadBytes(url);
        return Base64.getEncoder().encodeToString(bytes);
    }
}
