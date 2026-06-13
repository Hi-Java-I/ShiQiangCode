package com.drstrong.health.user.service.contract.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.AgentStatusInquiryMsg;
import com.drstrong.health.common.mq.AssistantNoticeMqMsg;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.finance.model.constant.EsignConstant;
import com.drstrong.health.finance.model.constant.TaxOperateConstant;
import com.drstrong.health.finance.model.enums.TaxStatusEnum;
import com.drstrong.health.finance.model.request.UpdateTaxStatusRequest;
import com.drstrong.health.finance.model.response.TaxStatusResponse;
import com.drstrong.health.third.party.model.esign.asign.constant.AsignConstant;
import com.drstrong.health.third.party.model.esign.asign.enums.SignResultEnum;
import com.drstrong.health.third.party.model.esign.asign.request.AddSignerRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CreateContractRequest;
import com.drstrong.health.third.party.model.tax.linlong.request.QueryUserStatusRequest;
import com.drstrong.health.third.party.model.tax.linlong.request.UserContractListQueryRequest;
import com.drstrong.health.third.party.model.tax.linlong.response.UserContractModel;
import com.drstrong.health.third.party.model.tax.linlong.response.UserStatusResponse;
import com.drstrong.health.user.cache.ContractSyncJobCacheManager;
import com.drstrong.health.user.constants.AssistantNoticeConstant;
import com.drstrong.health.user.dao.BsUserInfoDao;
import com.drstrong.health.user.dao.UcUserContractMapper;
import com.drstrong.health.user.domain.face.FaceContext;
import com.drstrong.health.user.dto.request.ContractSyncJobRequest;
import com.drstrong.health.user.dto.request.contract.AsignContractReceiveRequest;
import com.drstrong.health.user.dto.request.contract.ContractListRequest;
import com.drstrong.health.user.dto.request.contract.ContractReceiveRequest;
import com.drstrong.health.user.dto.request.contract.PushFaceBacklogRequest;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.dto.response.FaceResponse;
import com.drstrong.health.user.entity.ContractAgreementTemplateEntity;
import com.drstrong.health.user.entity.QueryUserContractResultEntity;
import com.drstrong.health.user.entity.UcUserContractEntity;
import com.drstrong.health.user.entity.criteria.UcUserContractCriteria;
import com.drstrong.health.user.enums.*;
import com.drstrong.health.user.feign.IDoctorFeignClient;
import com.drstrong.health.user.handler.MqMessageHandler;
import com.drstrong.health.user.mq.service.UserMqService;
import com.drstrong.health.user.remote.AsignRemotePlus;
import com.drstrong.health.user.remote.LinLongTaxFacadePlus;
import com.drstrong.health.user.remote.TaxStatusRemotePlus;
import com.drstrong.health.user.service.agreement.IContractAgreementTemplateService;
import com.drstrong.health.user.service.contract.IUcUserContractService;
import com.drstrong.health.user.service.contract.strategy.TemplateFactory;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.IDrRecordRelationService;
import com.drstrong.health.user.service.face.IFaceService;
import com.drstrong.health.user.utils.LinLongUtils;
import com.drstrong.health.user.utils.LocalDateUtil;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.ContractAgreeVO;
import com.drstrong.health.user.vo.contract.UcContractDetailVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import jodd.util.ThreadUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


/**
 * <p>
 * 用户合同信息表 服务实现类
 * </p>
 *
 * @author liuqiuyi
 * @since 2022-09-16
 */
@Service
@Slf4j
public class UcUserContractServiceImpl extends ServiceImpl<UcUserContractMapper, UcUserContractEntity> implements IUcUserContractService {

    @Resource
    UcUserContractMapper ucUserContractMapper;

    @Autowired
    private AsignRemotePlus asignRemotePlus;

    @Autowired
    private IDoctorService doctorService;

    @Resource
    private IContractAgreementTemplateService contractAgreementTemplateService;

    @Resource
    private LinLongTaxFacadePlus linLongTaxFacadePlus;

    @Resource
    private ContractSyncJobCacheManager contractSyncJobCacheManager;

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private IFaceService faceService;

    @Resource
    private TemplateFactory templateFactory;

    @Resource
    private UserContractMappingProducer userContractMappingProducer;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private IDrRecordRelationService drRecordRelationService;

    @Resource
    private TaxStatusRemotePlus taxStatusRemotePlus;

    @Resource
    private BsUserInfoDao bsUserInfoDao;

    @Resource
    private UserMqService userMqService;

    @Resource
    private LinLongUtils linLongUtils;

    @Value("${health.rocketmq.topic.backlog}")
    private String backlogTopic;

    @Value("${backlog.expire.days:1}")
    public int backlogExpireDays;

    @Value("${backlog.tax.update.expire.days:7}")
    public int backlogTaxUpdateExpireDays;

    @Value("${send.doctor.backLog.switch:true}")
    public boolean sendDoctorBackLogSwitch;

    @Value("${send.assistant.notice.switch:true}")
    public boolean sendAssistantNoticeSwitch;

    @Value(value = "${health.user.rocketmq.topic.sync-notice}")
    private String syncNoticeTopic;

    @Value("${asign.callback.url}")
    private String callback;

    @Value("${sign.limit.version}")
    private String limitVersion;

    @Value("${push.sleep:200}")
    private long pushSleep;

    /**
     * 根据条件分页查询合同信息
     *
     * @param contractListRequest 查询入参
     * @return 合同列表
     * @author liuqiuyi
     * @date 2022/9/17 11:19
     */
    @Override
    public Page<QueryUserContractResultEntity> pageContractList(ContractListRequest contractListRequest) {
        Page<UcUserContractEntity> entityPage = new Page<>(contractListRequest.getPageNo(), contractListRequest.getPageSize());
        return ucUserContractMapper.pageContractList(entityPage, contractListRequest);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public ContractAgreeVO agree(String templateCode, Integer sceneType) {
        if (StrUtil.isNotEmpty(templateCode)) {
            ContractAgreementTemplateEntity contractAgreementTemplateEntity = contractAgreementTemplateService.queryTemplateByCode(templateCode);
            sceneType = contractAgreementTemplateEntity.getSceneType();
        } else if (StrUtil.isEmpty(templateCode) && sceneType == null) {
            throw new BusinessException("场景类型不能为空");
        }
        templateCode = contractAgreementTemplateService.queryLastTemplateCodeBySceneType(sceneType);

        ContractAgreeVO contractAgreeVO = new ContractAgreeVO();
        FaceResponse process = getFaceResponse();
        if (Boolean.TRUE.equals(process.isNeedFace())) {
            contractAgreeVO.setFaceResponse(process);
            contractAgreeVO.setStatus(ContractAgreeStatusEnum.FACE_RECOGNITION.getCode());
            return contractAgreeVO;
        }

        Long userId = UserUtil.getUserId();
        Integer roleId = UserUtil.getRole();
        log.info("用户同意 签署场景 【{}】，userId：{}", SceneTypeEnum.getNameByCode(sceneType), userId);
        List<DoctorSimpleUserInfoResponse> doctorList = doctorService.selectDoctorSimpleUserInfoByUcUserIds(Collections.singletonList(userId));
        if (CollectionUtil.isEmpty(doctorList)) {
            throw new BusinessException("用户不存在");
        }
        DoctorSimpleUserInfoResponse doctorEntity = doctorList.get(0);
        Boolean ifAuthorizeSign = doctorFeignClient.ifAuthorizeSign(Long.valueOf(doctorEntity.getDoctorId())).getData().get(0);
        List<UcUserContractEntity> contractList = this.getContractList(userId, Collections.singletonList(templateCode),
                Arrays.asList(ContractStatusEnum.WAITING_SIGNATURE.getCode(), ContractStatusEnum.SIGNING.getCode(), ContractStatusEnum.SIGNATURE_SUCCESS.getCode()),
                AgencyIdEnum.TONG_LU_NEW.getCode());
        //未生成合同
        String contractNo = CharSequenceUtil.EMPTY;
        if (CollectionUtil.isEmpty(contractList)) {
            contractNo = createContract(templateCode, sceneType, contractAgreeVO, userId, roleId, doctorEntity, ifAuthorizeSign);
        } else if (ContractStatusEnum.WAITING_SIGNATURE.getCode().equals(contractList.get(0).getContractStatus()) || ContractStatusEnum.SIGNING.getCode().equals(contractList.get(0).getContractStatus())) {
            //判断是否已经存在待签署,签署中协议
            contractNo = existContract(templateCode, sceneType, contractAgreeVO, userId, roleId, doctorEntity, ifAuthorizeSign, contractList.get(0));
        }
        userContractMappingProducer.sendContractMapping(contractNo);
        return contractAgreeVO;
    }

    private FaceResponse getFaceResponse() {
        FaceContext faceContext = new FaceContext();
        faceContext.setUcUserId(UserUtil.getUserId());
        faceContext.setRole(UserUtil.getRole());
        faceContext.setFaceSceneSwitch(FaceSceneSwitchEnum.SIGN_CONTRACT.getValue());

        return faceService.process(faceContext);
    }

    private String existContract(String templateCode, Integer sceneType, ContractAgreeVO contractAgreeVO, Long userId, Integer roleId, DoctorSimpleUserInfoResponse doctorEntity, Boolean ifAuthorizeSign, UcUserContractEntity ucUserContractEntity) {
        //判断用户是否开启免密
        if (ifAuthorizeSign && !checkOldVersion()) {
            log.info("用户【{}】，已存在【{}】合同【{}】，开启免签，重新签署", userId, ContractStatusEnum.getValueByCode(ucUserContractEntity.getContractStatus()), ucUserContractEntity.getContractNo());
            //1.逻辑删除先有合同
            baseMapper.deleteById(ucUserContractEntity);
            //2.重新生成合同，免密签署
            createContract(templateCode, sceneType, contractAgreeVO, userId, roleId, doctorEntity, ifAuthorizeSign);
        } else {
            contractAgreeVO.setPwdSignUrl(asignRemotePlus.getContractPwdSignUrl(ucUserContractEntity.getContractNo()));
            contractAgreeVO.setStatus(ContractAgreeStatusEnum.PASSWORD.getCode());
            log.info("用户【{}】，已存在【{}】合同，爱签密码签署URL：{}", userId, ContractStatusEnum.getValueByCode(ucUserContractEntity.getContractStatus()), contractAgreeVO.getPwdSignUrl());
        }
        return ucUserContractEntity.getContractNo();
    }

    private String createContract(String templateCode, Integer sceneType, ContractAgreeVO contractAgreeVO, Long userId, Integer roleId, DoctorSimpleUserInfoResponse doctorEntity, boolean ifAuthorizeSign) {
        //获取协议编号
        String contractNo = newContractNo(userId, roleId, CompanyTypeEnum.SHI_QIANG.getCode());
        String contractName = contractAgreementTemplateService.queryTemplateByCode(templateCode).getTemplateName();
        LinkedHashMap<String, String> param = templateFactory.getContractStrategy(sceneType).buildParams(doctorEntity);
        CreateContractRequest createContractRequest = CreateContractRequest.buildParamsForCreateContract(contractNo, contractName, templateCode, null, param, callback);
        //调用爱签生成合同
        asignRemotePlus.createContract(createContractRequest);
        //生成 uc_user_contract 用户合同信息
        saveContract(templateCode, contractNo, doctorEntity);
        String account = doctorEntity.getIdCard();
        String sealNo = EsignConstant.getTaxSignCode(userId);
        //默认签名类型为 有感知签章
        if (ifAuthorizeSign && !checkOldVersion()) {
            //若开启免签，则无感知签章
            AddSignerRequest addSignerRequest = AddSignerRequest.buildParamsForAddSignerRequest(contractNo, account, sealNo, null, templateFactory.getContractStrategy(sceneType).needCompanySign(), AsignConstant.SIGNATURE_WITHOUT_PERCEPTION);
            //调用爱签签署合同
            asignRemotePlus.addSigner(addSignerRequest);
            contractAgreeVO.setStatus(ContractAgreeStatusEnum.UN_PASSWORD.getCode());
            log.info("用户【{}】，爱签免签签署完成", userId);
        } else {
            AddSignerRequest addSignerRequest = AddSignerRequest.buildParamsForAddSignerRequest(contractNo, account, sealNo, null, templateFactory.getContractStrategy(sceneType).needCompanySign(), AsignConstant.WITH_PERCEPTUAL_SIGNATURE);
            //调用爱签签署合同
            contractAgreeVO.setPwdSignUrl(asignRemotePlus.addSigner(addSignerRequest));
            contractAgreeVO.setStatus(ContractAgreeStatusEnum.PASSWORD.getCode());
            log.info("用户【{}】，爱签密码签署URL：{}", userId, contractAgreeVO.getPwdSignUrl());
        }
        //更改状态 待签名 到 签署中
        List<UcUserContractEntity> ucUserContractList = getContractListByContractNoAndStatus(contractNo, Collections.singletonList(ContractStatusEnum.WAITING_SIGNATURE.getCode()));
        UcUserContractEntity ucUserContractEntity = ucUserContractList.get(0);
        ucUserContractEntity.setContractStatus(ContractStatusEnum.SIGNING.getCode());
        baseMapper.updateById(ucUserContractEntity);
        return contractNo;
    }

    @Override
    public boolean getContractExist(Long ucUserId, String templateCode) {
        //校验是否存在签署失败和签署成功合同
        LambdaQueryWrapper<UcUserContractEntity> lambdaQueryWrapper = Wrappers.<UcUserContractEntity>lambdaQuery()
                .eq(UcUserContractEntity::getUserId, ucUserId)
                .eq(UcUserContractEntity::getTemplateCode, templateCode)
                .in(UcUserContractEntity::getContractStatus, Arrays.asList(ContractStatusEnum.SIGNATURE_SUCCESS.getCode(), ContractStatusEnum.SIGNATURE_FAIL.getCode()))
                .eq(UcUserContractEntity::getPlatformType, CompanyTypeEnum.SHI_QIANG.getCode())
                .eq(UcUserContractEntity::getDelFlag, YesNoEnum.NO.getValue());
        Integer count = baseMapper.selectCount(lambdaQueryWrapper);
        return count > 0;
    }

    @Override
    public boolean getContractExist(Long ucUserId, Integer sceneType) {
        String templateCode = contractAgreementTemplateService.queryLastTemplateCodeBySceneType(sceneType);
        return getContractExist(ucUserId, templateCode);
    }

    @Override
    public UcUserContractEntity selectByUcUserIdAndTemplateCode(Long ucUserId, String templateCode) {
        LambdaQueryWrapper<UcUserContractEntity> lambdaQueryWrapper = Wrappers.<UcUserContractEntity>lambdaQuery()
                .eq(UcUserContractEntity::getUserId, ucUserId)
                .eq(UcUserContractEntity::getTemplateCode, templateCode)
                .eq(UcUserContractEntity::getDelFlag, YesNoEnum.NO.getValue())
                .orderByDesc(UcUserContractEntity::getCreatedAt)
                .last("limit 1");
        return baseMapper.selectOne(lambdaQueryWrapper);
    }

    /**
     * 爱签合同回调入库
     */
    @Override
    public String asignContractReceive(AsignContractReceiveRequest asignContractReceiveRequest) {
        log.info("爱签合同回调入库，asignContractReceiveRequest：{}", asignContractReceiveRequest);
        String contractNo = asignContractReceiveRequest.getContractNo();
        Long ucUserId = Long.valueOf(contractNo.split(StrUtil.UNDERLINE)[1]);
        List<UcUserContractEntity> ucUserContractList = getContractListByContractNoAndStatus(contractNo, Collections.singletonList(ContractStatusEnum.SIGNING.getCode()));
        if (CollectionUtil.isNotEmpty(ucUserContractList)) {
            UcUserContractEntity ucUserContractEntity = ucUserContractList.get(0);
            ucUserContractEntity.setContractUrl(asignContractReceiveRequest.getContractUrl());
            ucUserContractEntity.setSignedTime(LocalDateTimeUtil.of(asignContractReceiveRequest.getSignTime()));
            ucUserContractEntity.setContractStatus(signStateTransition(asignContractReceiveRequest.getStatus()));
            baseMapper.updateById(ucUserContractEntity);
            ContractAgreementTemplateEntity contractAgreementTemplateEntity = contractAgreementTemplateService.queryTemplateByCode(ucUserContractEntity.getTemplateCode());
            templateFactory.getContractStrategy(contractAgreementTemplateEntity.getSceneType()).agreeContract(ucUserId);
        }

        return "ok";
    }

    @Override
    public List<UcUserContractEntity> selectByCriteria(UcUserContractCriteria ucUserContractCriteria) {
        Ensure.that(ucUserContractCriteria).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectByCriteria(ucUserContractCriteria);
    }

    @Override
    public List<UcContractDetailVO> selectByUserIdAndAgencyId(Long ucUserId, Set<Integer> agencyIds) {
        UcUserContractCriteria criteria = new UcUserContractCriteria();
        criteria.setUserId(ucUserId);
        criteria.setAgencyIds(agencyIds);
        return selectByCondition(criteria);
    }

    @Override
    public UcUserContractEntity getContract(Long ucUserId, String templateCode, Integer contractStatus, Integer agencyId) {
        LambdaQueryWrapper<UcUserContractEntity> lambdaQueryWrapper = Wrappers.<UcUserContractEntity>lambdaQuery()
                .eq(UcUserContractEntity::getUserId, ucUserId)
                .eq(UcUserContractEntity::getTemplateCode, templateCode)
                .eq(UcUserContractEntity::getContractStatus, contractStatus)
                .eq(UcUserContractEntity::getAgencyId, agencyId)
                .eq(UcUserContractEntity::getDelFlag, YesNoEnum.NO.getValue())
                .last("limit 1");
        return baseMapper.selectOne(lambdaQueryWrapper);
    }

    @Override
    public List<UcUserContractEntity> getContractList(Long ucUserId, List<String> templateCode, List<Integer> contractStatus, Integer agencyId) {
        LambdaQueryWrapper<UcUserContractEntity> lambdaQueryWrapper = Wrappers.<UcUserContractEntity>lambdaQuery()
                .eq(UcUserContractEntity::getUserId, ucUserId)
                .in(UcUserContractEntity::getTemplateCode, templateCode)
                .in(contractStatus != null, UcUserContractEntity::getContractStatus, contractStatus)
                .eq(agencyId != null, UcUserContractEntity::getAgencyId, agencyId)
                .eq(UcUserContractEntity::getDelFlag, YesNoEnum.NO.getValue());
        return baseMapper.selectList(lambdaQueryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void contractSyncJob(ContractSyncJobRequest contractSyncJobRequest) {
        try {
            if (Boolean.TRUE.equals(contractSyncJobCacheManager.isUnLocked())) {
                contractSyncJobCacheManager.lock();
                Ensure.that(contractSyncJobRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
                Ensure.that(contractSyncJobRequest.getContractStatusList()).isNotEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
                Ensure.that(contractSyncJobRequest.getTemplateCodeList()).isNotEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);

                UcUserContractCriteria ucUserContractCriteria = new UcUserContractCriteria();
                ucUserContractCriteria.setContractStatusList(contractSyncJobRequest.getContractStatusList());
                ucUserContractCriteria.setTemplateCodeList(contractSyncJobRequest.getTemplateCodeList());
                ucUserContractCriteria.setPlatformType(1);
                // 需要重新拉取状态
                List<UcUserContractEntity> needGetStatusList = selectByCriteria(ucUserContractCriteria);

                if (CollUtil.isEmpty(needGetStatusList)) {
                    return;
                }

                // 创建查询霖珑合同接口对象
                List<Long> ucUserIdList = needGetStatusList.stream().map(UcUserContractEntity::getUserId).collect(Collectors.toList());
                List<UserContractListQueryRequest> requests = buildQueryContractRequest(ucUserIdList, needGetStatusList);

                if (CollUtil.isEmpty(requests)) {
                    return;
                }

                List<List<UserContractListQueryRequest>> split = CollUtil.split(requests, contractSyncJobRequest.getBatchSize());
                split.forEach(this::syncData);
            }
        } catch (Exception e) {
            log.error("同步霖拢云状态失败", e);
        } finally {
            contractSyncJobCacheManager.unLock();
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void syncData(List<UserContractListQueryRequest> requests) {
        List<ContractReceiveRequest> results = Lists.newArrayList();

        requests.forEach(x -> {
            List<UserContractModel> userContractModels = linLongTaxFacadePlus.userContractListQuery(x);
            // 将霖珑云查询对象转换成回调对象
            results.addAll(convertToContractReceiveRequest(userContractModels, x.getIdNo()));
        });

        // 回调更新合同状态
        contractReceive(results);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void contractSyncSingle(UserContractListQueryRequest contractSyncJobRequest) {
        Ensure.that(contractSyncJobRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(contractSyncJobRequest.getTenantId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(contractSyncJobRequest.getUserName()).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(contractSyncJobRequest.getIdNo()).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        List<UserContractModel> userContractModels = linLongTaxFacadePlus.userContractListQuery(contractSyncJobRequest);
        if (CollUtil.isNotEmpty(userContractModels)) {
            List<ContractReceiveRequest> contractReceiveRequests = convertToContractReceiveRequest(userContractModels, contractSyncJobRequest.getIdNo());
            contractReceive(contractReceiveRequests);
        }

    }

    /**
     * 根据 id 获取合同详情
     *
     * @param contractId 主键 id
     * @return 合同详情
     * @author liuqiuyi
     * @date 2022/9/26 14:53
     */
    @Override
    public QueryUserContractResultEntity getContractDetailById(Long contractId) {
        if (Objects.isNull(contractId)) {
            return null;
        }
        return ucUserContractMapper.getContractDetailById(contractId);
    }

    @Override
    public List<UcContractDetailVO> selectByTemplateCode(String templateCode) {
        UcUserContractCriteria criteria = new UcUserContractCriteria();
        criteria.setTemplateCode(templateCode);
        criteria.setDelFlag(YesNoEnum.NO.getValue());
        return selectByCondition(criteria);
    }

    @Override
    public List<UcContractDetailVO> selectByTemplateCodeAndContractStatus(String templateCode, Integer contractStatus) {
        return selectByTemplateCodeAndContractStatus(Lists.newArrayList(), templateCode, contractStatus);
    }

    @Override
    public List<UcContractDetailVO> selectByTemplateCodeAndContractStatus(List<Long> ucDoctorIds, String templateCode, Integer contractStatus) {
        UcUserContractCriteria criteria = new UcUserContractCriteria();
        if (CollUtil.isNotEmpty(ucDoctorIds)) {
            criteria.setUcUserIds(new HashSet<>(ucDoctorIds));
        }
        criteria.setTemplateCode(templateCode);
        criteria.setContractStatus(contractStatus);
        criteria.setDelFlag(YesNoEnum.NO.getValue());
        return selectByCondition(criteria);
    }

    @Override
    public void repealContract(Long ucUserId, String templateCode) {
       repealContract(Collections.singletonList(ucUserId), templateCode);
    }

    @Override
    public void repealContract(List<Long> ucUserId, String templateCode) {
        String templateName = contractAgreementTemplateService.queryTemplateByCode(templateCode).getTemplateName();
        log.info("系统自动作废【{}】，用户【{}】", templateName, ucUserId);
        //查询合同信息
        LambdaQueryWrapper<UcUserContractEntity> lambdaQueryWrapper = Wrappers.<UcUserContractEntity>lambdaQuery()
                .in(UcUserContractEntity::getUserId, ucUserId)
                .eq(UcUserContractEntity::getTemplateCode, templateCode)
                .in(UcUserContractEntity::getContractStatus, Arrays.asList(ContractStatusEnum.WAITING_SIGNATURE.getCode(), ContractStatusEnum.SIGNING.getCode(), ContractStatusEnum.SIGNATURE_SUCCESS.getCode()))
                .eq(UcUserContractEntity::getPlatformType, CompanyTypeEnum.SHI_QIANG.getCode())
                .eq(UcUserContractEntity::getDelFlag, YesNoEnum.NO.getValue())
                .orderByDesc(UcUserContractEntity::getCreatedAt)
                .last("limit 1");
        //目前只支持自动作废最近一个 待签名，签署中，签署成功 合同
        UcUserContractEntity ucUserContractEntity = baseMapper.selectOne(lambdaQueryWrapper);
        if (ucUserContractEntity != null) {
            log.info("用户【{}】，合同【{}】,原合同状态【{}】————》作废", ucUserId, ucUserContractEntity.getContractNo(), ContractStatusEnum.getValueByCode(ucUserContractEntity.getContractStatus()));
            ucUserContractEntity.setContractStatus(ContractStatusEnum.EXPIRED.getCode());
            baseMapper.updateById(ucUserContractEntity);
        } else {
            log.info("用户【{}】未存在待作废合同", ucUserId);
        }
    }

    @Override
    public List<UcContractDetailVO> selectByTemplateCodeAndUserId(String templateCode, Long ucUserId) {
        UcUserContractCriteria criteria = new UcUserContractCriteria();
        criteria.setTemplateCode(templateCode);
        criteria.setUserId(ucUserId);
        return selectByCondition(criteria);
    }

    @Override
    public Integer contractPreCheck(Integer businessType) {
        Long userId = UserUtil.getUserId();
        if (BacklogBusinessTypeEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT.getValue() == businessType) {
            return templateFactory.getContractStrategy(SceneTypeEnum.RELATIVITY_CARD_AUTHORIZATION.getCode()).preCheck(userId);
        }
        return YesNoEnum.NO.getValue();
    }

    private List<UcContractDetailVO> selectByCondition(UcUserContractCriteria criteria) {
        List<UcUserContractEntity> ucUserContractEntities = this.selectByCriteria(criteria);
        if (CollectionUtils.isEmpty(ucUserContractEntities)) {
            return Lists.newArrayList();
        }
        Set<String> templateCodeList = ucUserContractEntities.stream().map(UcUserContractEntity::getTemplateCode).collect(Collectors.toSet());
        List<ContractAgreementTemplateEntity> templateEntityList = contractAgreementTemplateService.queryTemplateByCode(templateCodeList);
        Map<String, String> templateCodeAndName = templateEntityList.stream().collect(Collectors.toMap(ContractAgreementTemplateEntity::getTemplateCode, ContractAgreementTemplateEntity::getTemplateName, (k1, k2) -> k1));
        List<UcContractDetailVO> resultList = Lists.newArrayList();
        ucUserContractEntities.forEach(ucUserContractEntity -> {
            UcContractDetailVO ucContractDetailVO = new UcContractDetailVO();
            BeanUtils.copyProperties(ucUserContractEntity, ucContractDetailVO);
            String contractName = templateCodeAndName.get(ucUserContractEntity.getTemplateCode());
            ucContractDetailVO.setContractName(contractName);
            ucContractDetailVO.setCreateTime(ucUserContractEntity.getCreatedAt());
            ucContractDetailVO.setContractStatusStr(ContractStatusEnum.getValueByCode(ucUserContractEntity.getContractStatus()));
            ucContractDetailVO.setContractId(ucUserContractEntity.getId());
            resultList.add(ucContractDetailVO);
        });
        return resultList;
    }

    private List<ContractReceiveRequest> convertToContractReceiveRequest(List<UserContractModel> userContractModels, String idCard) {
        List<ContractReceiveRequest> result = Lists.newArrayList();

        userContractModels.forEach(x -> {
            ContractReceiveRequest contractReceiveRequest = new ContractReceiveRequest();
            if (null != x.getSignTime()) {
                contractReceiveRequest.setSignedTime(LocalDateUtil.dateToLocalDateTime(new Date(x.getSignTime())));
            }

            if (null != x.getCreateTime()) {
                contractReceiveRequest.setCreatedTime(LocalDateUtil.dateToLocalDateTime(new Date(x.getCreateTime())));
            }
            contractReceiveRequest.setContractUrl(x.getContractUrl());
            contractReceiveRequest.setTemplateCode(x.getContractTemplateCode());
            contractReceiveRequest.setContractNo(x.getContractNo());
            contractReceiveRequest.setContractEffectTime(CharSequenceUtil.isNotEmpty(x.getContractFrom()) ? DateUtil.parse(x.getContractFrom(), LocalDateUtil.yyyy_MM_ddHHmmss_DF) : null);
            contractReceiveRequest.setContractLoseEffectTime(CharSequenceUtil.isNotEmpty(x.getContractTo()) ? DateUtil.parse(x.getContractTo(), LocalDateUtil.yyyy_MM_ddHHmmss_DF) : null);
            contractReceiveRequest.setAgencyId(x.getTenantId());
            contractReceiveRequest.setContractStatus(ContractStatusEnum.SIGNATURE_SUCCESS.getCode());
            contractReceiveRequest.setIdCard(idCard);
            result.add(contractReceiveRequest);
        });
        return result;
    }


    public List<UserContractListQueryRequest> buildQueryContractRequest(List<Long> ucUserIdList, List<UcUserContractEntity> needGetStatusList) {
        List<DoctorSimpleUserInfoResponse> doctorSimpleUserInfoResponses = doctorService.selectDoctorSimpleUserInfoByUcUserIds(ucUserIdList);
        if (CollUtil.isEmpty(doctorSimpleUserInfoResponses)) {
            return Lists.newArrayList();
        }
        Map<Long, DoctorSimpleUserInfoResponse> doctorSimpleUserInfoMap = doctorSimpleUserInfoResponses.stream().collect(Collectors.toMap(DoctorSimpleUserInfoResponse::getUcDoctorId, v -> v, (v1, v2) -> v1));

        List<UserContractListQueryRequest> requests = Lists.newArrayList();
        needGetStatusList.forEach(x -> {
            UserContractListQueryRequest UserContractListQueryRequestList = new UserContractListQueryRequest();
            UserContractListQueryRequestList.setTenantId(linLongUtils.convertTenantId(AgencyIdEnum.TONG_LU.getCode()));
            UserContractListQueryRequestList.setUserName(Optional.ofNullable(doctorSimpleUserInfoMap).map(y -> y.get(x.getUserId())).map(DoctorSimpleUserInfoResponse::getName).orElse(CharSequenceUtil.EMPTY));
            UserContractListQueryRequestList.setIdNo(Optional.ofNullable(doctorSimpleUserInfoMap).map(y -> y.get(x.getUserId())).map(DoctorSimpleUserInfoResponse::getIdCard).orElse(CharSequenceUtil.EMPTY));
            requests.add(UserContractListQueryRequestList);
        });

        return requests.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(UserContractListQueryRequest::getIdNo))), ArrayList::new));
    }

    /**
     * 保存用户合同信息
     */
    public void saveContract(String templateCode, String contractNo, DoctorSimpleUserInfoResponse doctorEntity) {
        UcUserContractEntity ucUserContractEntity = new UcUserContractEntity();
        ucUserContractEntity.setTemplateCode(templateCode);
        ucUserContractEntity.setContractNo(contractNo);
        ucUserContractEntity.setContractStatus(ContractStatusEnum.WAITING_SIGNATURE.getCode());
        ucUserContractEntity.setPlatformType(CompanyTypeEnum.SHI_QIANG.getCode());
        ucUserContractEntity.setUserId(doctorEntity.getUcDoctorId());
        ucUserContractEntity.setSecondParty(doctorEntity.getName());
        ucUserContractEntity.setAgencyId(AgencyIdEnum.TONG_LU_NEW.getCode());
        ucUserContractEntity.setFirstParty(AgencyIdEnum.TONG_LU_NEW.getName());
        baseMapper.insert(ucUserContractEntity);
    }

    /**
     * 根据合同编号和状态获取用户合同
     */
    public List<UcUserContractEntity> getContractListByContractNoAndStatus(String contractNo, List<Integer> status) {
        LambdaQueryWrapper<UcUserContractEntity> lambdaQueryWrapper = Wrappers.<UcUserContractEntity>lambdaQuery()
                .eq(UcUserContractEntity::getContractNo, contractNo)
                .in(UcUserContractEntity::getContractStatus, status)
                .eq(UcUserContractEntity::getDelFlag, YesNoEnum.NO.getValue());
        return baseMapper.selectList(lambdaQueryWrapper);
    }

    /**
     * 签署状态转换
     */
    public Integer signStateTransition(Integer status) {
        if (SignResultEnum.SIGNED.getCode().equals(status)) {
            status = ContractStatusEnum.SIGNATURE_SUCCESS.getCode();
        } else if (SignResultEnum.EXPIRED.getCode().equals(status)) {
            status = ContractStatusEnum.EXPIRED.getCode();
        } else {
            status = ContractStatusEnum.SIGNATURE_FAIL.getCode();
        }
        return status;
    }

    /**
     * 生成合同编号 用 _ 分割
     * 用户类型 + 用户中心ID + 企业 + UUID（4位）
     * 如：D_6033060_SQ_0510
     */
    public String newContractNo(Long ucUserId, Integer roleId, Integer companyId) {
        StringBuilder contractNo = new StringBuilder();
        contractNo.append(AccountTypeEnum.getUserTypeAbbreviation(roleId)).append(StrUtil.UNDERLINE)
                .append(ucUserId).append(StrUtil.UNDERLINE)
                .append(CompanyTypeEnum.getByCode(companyId).getValue()).append(StrUtil.UNDERLINE)
                .append(RandomUtil.randomNumbers(4));
        return contractNo.toString();
    }


    /**
     * 目前仅支持霖珑的合同
     *
     * @param contractReceiveRequestList
     */
    @Override
    public void contractReceive(List<ContractReceiveRequest> contractReceiveRequestList) {
        if (CollUtil.isEmpty(contractReceiveRequestList)) {
            log.info("接收合同信息集合为空");
            return;
        }

        Map<String, List<ContractReceiveRequest>> groupByIdCard = contractReceiveRequestList.stream().filter(x -> CharSequenceUtil.isNotEmpty(x.getIdCard())).collect(Collectors.groupingBy(ContractReceiveRequest::getIdCard));

        // 1. 获取身份证和用户中心ID的关联关系
        Map<String, List<Long>> idCardsMap = doctorService.selectDoctorUcUserIDsByIdCard(Lists.newArrayList(groupByIdCard.keySet()));

        // 2.查出所有用户的待签名的霖珑合同
        List<UcUserContractEntity> ucUserContractEntities = getLinLongWaitSignUcUserContractEntities(idCardsMap);
        if (CollUtil.isEmpty(ucUserContractEntities)) {
            return;
        }

        // 3. remote Key ucUserId-templateCode-agencyId
        Map<String, ContractReceiveRequest> userIdAgencyIdContractMap = getContractMap(groupByIdCard, idCardsMap);

        // 4. 需要更新的用户
        List<UcUserContractEntity> needUpdateList = getNeedUpdateList(ucUserContractEntities, userIdAgencyIdContractMap);

        // 5. 批量更新
        updateBatchById(needUpdateList);

        // 6. 推送医生代办
        sendDoctorBackLog(needUpdateList);

        // 7. 推送销售通知
        sendAssistantNotice(needUpdateList);
    }

    private void sendAssistantNotice(List<UcUserContractEntity> needUpdateList) {
        log.info("已接收霖珑云合同 , 开始触发推送销售通知");
        if (sendAssistantNoticeSwitch && CollectionUtil.isNotEmpty(needUpdateList)) {
            List<Long> ucUserIds = needUpdateList.stream().map(UcUserContractEntity::getUserId).distinct().collect(Collectors.toList());
            List<BsUserInfoVO> bsUserInfos = bsUserInfoDao.selectBDByUcDoctorIds(ucUserIds);
            Map<Long, List<BsUserInfoVO>> map = bsUserInfos.stream().collect(Collectors.groupingBy(BsUserInfoVO::getUcUserId));

            map.forEach((key, value) -> {
                for (BsUserInfoVO bsUserInfoVO : value) {
                    List<UcUserContractEntity> ucUserContractEntities = baseMapper.selectList(Wrappers.<UcUserContractEntity>lambdaQuery()
                            .eq(UcUserContractEntity::getUserId, bsUserInfoVO.getUcDoctorId())
                            .ne(UcUserContractEntity::getContractStatus, ContractStatusEnum.SIGNATURE_SUCCESS.getCode()));
                    if (CollectionUtil.isEmpty(ucUserContractEntities)){
                        AssistantNoticeMqMsg build = AssistantNoticeMqMsg.builder()
                                .ucUserId(key)
                                .businessId(bsUserInfoVO.getUcUserId())
                                .noticeInfoTitle(AssistantNoticeConstant.FACIAL_RECOGNITION_TITLE)
                                .noticeInfoContent(String.format(AssistantNoticeConstant.FACIAL_RECOGNITION_CONTENT, bsUserInfoVO.getDoctorName()))
                                .noticeInfoSource(AssistantNoticeConstant.FACIAL_RECOGNITION_SOURCE)
                                .noticeInfoSendTime(com.drstrong.health.common.utils.DateUtil.getCurrentDate())
                                .noticeInfoClientType(AccountTypeEnum.ASSISTANT.getValue())
                                .noticeTypeId(AssistantNoticeConstant.FACIAL_RECOGNITION_FORMS)
                                .build();
                        mqMessageHandler.sendMsg(syncNoticeTopic, null, build);
                    }
                }
            });
        }
    }


    private void sendDoctorBackLog(List<UcUserContractEntity> needUpdateList) {
        log.info("已接收霖珑云合同 , 开始触发推送医生代办");
        if (sendDoctorBackLogSwitch && CollectionUtil.isNotEmpty(needUpdateList)) {
            List<Long> ucUserIds = needUpdateList.stream().map(UcUserContractEntity::getUserId).distinct().collect(Collectors.toList());
            Map<Long, Long> doctorMap = doctorService.getDoctorIdsByUcDoctorIds(ucUserIds);

            for (Long ucUserId : ucUserIds) {
                List<UcUserContractEntity> ucUserContractEntities = baseMapper.selectList(Wrappers.<UcUserContractEntity>lambdaQuery()
                        .eq(UcUserContractEntity::getUserId, ucUserId)
                        .ne(UcUserContractEntity::getContractStatus, ContractStatusEnum.SIGNATURE_SUCCESS.getCode()));
                if (CollectionUtil.isEmpty(ucUserContractEntities)) {
                    log.info("用户{} 合同全部签署成功, 推送医生待办", ucUserId);
                    try {
                        mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, generateFacialRecognitionBacklog(doctorMap.get(ucUserId), ucUserId));
                    } catch (Exception e) {
                        log.error("生成医生人脸识别待办异常，businessId={}", ucUserId, e);
                    }
                } else {
                    log.info("用户{} 所有合同未全部签署成功, 不推送医生待办", ucUserId);
                }
            }
        }
    }

    private BacklogMqMsg generateFacialRecognitionBacklog(Long doctorId, Long doctorUcUserId) {
        return new BacklogMqMsg()
                .setOwnerId(doctorId)
                .setUcOwnerId(doctorUcUserId)
                .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                .setBacklogType(BacklogTypeEnum.DOCTOR_FACIAL_RECOGNITION.getValue())
                .setBusinessType(BacklogBusinessTypeEnum.DOCTOR_FACIAL_RECOGNITION.getValue())
                //防止重复消费，设BusinessId为医生id
                .setBusinessId(doctorId)
                .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .setBacklogTitle(BacklogConstant.BACKLOG_TITLE_DOCTOR_FACIAL_RECOGNITION)
                .setBacklogContent(BacklogConstant.BACKLOG_CONTENT_DOCTOR_FACIAL_RECOGNITION)
                .setBacklogOperation(BacklogOperationEnum.DOCTOR_FACIAL_RECOGNITION_GENERATE.getValue())
                .setBacklogToIdentity(UserTypeEnum.DOCTOR.getValue())
                .setExpiredTime(DateUtils.addDays(new Date(), backlogExpireDays))
                .setRemindTime(DateUtils.addDays(new Date(), backlogExpireDays))
                .setCreatedByIdentity(UserTypeEnum.DOCTOR.getValue())
                .setCreatedBy(doctorUcUserId)
                .setChangedBy(doctorUcUserId);
    }

    /**
     * 初始化之后注释掉
     * @param contractReceiveRequestList
     */
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void initContractReceive(List<ContractReceiveRequest> contractReceiveRequestList) {
//        if (CollUtil.isEmpty(contractReceiveRequestList)) {
//            log.info("接收合同信息集合为空");
//            return;
//        }
//
//        Map<String, List<ContractReceiveRequest>> groupByIdCard = contractReceiveRequestList.stream().filter(x -> CharSequenceUtil.isNotEmpty(x.getIdCard())).collect(Collectors.groupingBy(ContractReceiveRequest::getIdCard));
//
//        // 1. 获取身份证和用户中心ID的关联关系
//        Map<String, List<Long>> idCardsMap = doctorService.selectDoctorUcUserIDsByIdCard(Lists.newArrayList(groupByIdCard.keySet()));
//
//        // 2.查出所有用户的待签名的霖珑合同
//        List<UcUserContractEntity> ucUserContractEntities = getLinLongWaitSignUcUserContractEntities(idCardsMap, false);
//        if (CollUtil.isEmpty(ucUserContractEntities)) {
//            ucUserContractEntities = Lists.newArrayList();
//        }
//
//        // 3. remote Key ucUserId-templateCode-agencyId
//        Map<String, ContractReceiveRequest> userIdAgencyIdContractMap = getContractMap(groupByIdCard, idCardsMap);
//
////        // 4. 需要更新的用户
////        List<UcUserContractEntity> needUpdateList = getNeedUpdateList(ucUserContractEntities, userIdAgencyIdContractMap);
////
////        // 5. 批量更新
////        updateBatchById(needUpdateList);
//
//        // 6. 获取需要新增的List
//        List<UcUserContractEntity> needInsertList = getNeedInsertList(ucUserContractEntities, userIdAgencyIdContractMap);
//
//        // 7. 新增合同
//        saveBatch(needInsertList);
//    }


//    public List<UcUserContractEntity> getNeedInsertList(List<UcUserContractEntity> ucUserContractEntities, Map<String, ContractReceiveRequest> userIdAgencyIdContractMap) {
//        List<UcUserContractEntity> finalInsertList = Lists.newArrayList();
//        Map<String, UcUserContractEntity> userIdAgencyIdContractMapInDB = ucUserContractEntities.stream().collect(Collectors.toMap(v1 -> generateUcUserIdTemplateCodeAgencyIdKey(v1.getUserId(), v1.getTemplateCode(), v1.getAgencyId()), value -> value, (v1, v2) -> v1));
//        userIdAgencyIdContractMap.forEach((key, value) -> {
//            UcUserContractEntity ucUserContractEntity = userIdAgencyIdContractMapInDB.get(key);
//            if (null == ucUserContractEntity && 0 != value.getUserId()) {
//                UcUserContractEntity newEntity = new UcUserContractEntity();
//                newEntity.setTemplateCode(value.getTemplateCode());
//                newEntity.setContractNo(value.getContractNo());
//                newEntity.setContractUrl(value.getContractUrl());
//                newEntity.setContractStatus(value.getContractStatus());
//                newEntity.setPlatformType(1);
//                newEntity.setUserId(value.getUserId());
//                newEntity.setSignedTime(value.getSignedTime());
//                newEntity.setAgencyId(value.getAgencyId());
//                newEntity.setCreatedBy("999");
//                newEntity.setCreatedAt(value.getCreatedTime());
//
//                DoctorEntity doctorByUcUserId = doctorService.getDoctorByUcUserId(value.getUserId());
//                if (TemplateCodeEnum.AUTHORIZED_AGENCY_AGREEMENT.getCode().equalsIgnoreCase(value.getTemplateCode())) {
//                    newEntity.setSecondParty("三方公司");
//                    newEntity.setFirstParty(Optional.ofNullable(doctorByUcUserId).map(DoctorEntity::getName).orElse(CharSequenceUtil.EMPTY));
//                } else if (TemplateCodeEnum.MEDICAL_COOPERATION_AGREEMENT.getCode().equalsIgnoreCase(value.getTemplateCode())) {
//                    newEntity.setSecondParty(Optional.ofNullable(doctorByUcUserId).map(DoctorEntity::getName).orElse(CharSequenceUtil.EMPTY));
//                    newEntity.setFirstParty(AgencyTypeEnum.getDescriptionByValue(value.getAgencyId()));
//                }
//
//                if (null != value.getContractEffectTime()) {
//                    newEntity.setContractEffectTime(LocalDateUtil.dateToLocalDateTime(value.getContractEffectTime()));
//                }
//
//                if (null != value.getContractLoseEffectTime()) {
//                    newEntity.setContractLoseEffectTime(LocalDateUtil.dateToLocalDateTime(value.getContractLoseEffectTime()));
//                }
//                finalInsertList.add(newEntity);
//
//            }
//        });
//        return finalInsertList;
//    }


    // 获取需要更新的合同对象
    public List<UcUserContractEntity> getNeedUpdateList(List<UcUserContractEntity> ucUserContractEntities, Map<String, ContractReceiveRequest> userIdAgencyIdContractMap) {
        List<UcUserContractEntity> finalUpdateList = Lists.newArrayList();
        Map<String, UcUserContractEntity> userIdAgencyIdContractMapInDB = ucUserContractEntities.stream().collect(Collectors.toMap(v1 -> generateUcUserIdTemplateCodeAgencyIdKey(v1.getUserId(), v1.getTemplateCode(), v1.getAgencyId()), value -> value, (v1, v2) -> v1));
        userIdAgencyIdContractMap.forEach((key, value) -> {
            UcUserContractEntity ucUserContractEntity = userIdAgencyIdContractMapInDB.get(key);
            if (null != ucUserContractEntity && null != value && !Objects.equals(value.getContractUrl(), ucUserContractEntity.getContractUrl())) {
                ucUserContractEntity.setContractNo(value.getContractNo());
                ucUserContractEntity.setContractUrl(value.getContractUrl());
                ucUserContractEntity.setContractStatus(value.getContractStatus());
                ucUserContractEntity.setSignedTime(value.getSignedTime());
                if (null != value.getContractEffectTime()) {
                    ucUserContractEntity.setContractEffectTime(LocalDateUtil.dateToLocalDateTime(value.getContractEffectTime()));
                }

                if (null != value.getContractLoseEffectTime()) {
                    ucUserContractEntity.setContractLoseEffectTime(LocalDateUtil.dateToLocalDateTime(value.getContractLoseEffectTime()));
                }
                finalUpdateList.add(ucUserContractEntity);

            }
        });
        return finalUpdateList;
    }

    private Map<String, ContractReceiveRequest> getContractMap(Map<String, List<ContractReceiveRequest>> groupByIdCard, Map<String, List<Long>> idCardsMap) {
        Map<Long, List<ContractReceiveRequest>> userContractMap = Maps.newHashMap();
        groupByIdCard.keySet().forEach(idCard -> {
            List<Long> ucUserId = idCardsMap.get(idCard);
            if (CollUtil.isNotEmpty(ucUserId)) {
                ucUserId.forEach(id -> userContractMap.put(id, groupByIdCard.get(idCard)));
            }
        });

        List<ContractReceiveRequest> newRequests = Lists.newArrayList();
        userContractMap.forEach((key, value) -> value.forEach(x -> {
            ContractReceiveRequest contractReceiveRequest = ContractReceiveRequest.deepCopy(x);
            contractReceiveRequest.setUserId(key);
            newRequests.add(contractReceiveRequest);
        }));

        return newRequests.stream().collect(Collectors.toMap(v1 -> generateUcUserIdTemplateCodeAgencyIdKey(v1.getUserId(), v1.getTemplateCode(), v1.getAgencyId()), value -> value, (v1, v2) -> {
            if (null != v1.getSignedTime() && null != v2.getSignedTime()) {
                return v1.getSignedTime().isBefore(v2.getSignedTime()) ? v2 : v1;
            } else {
                return v1;
            }
        }));
    }

    private String generateUcUserIdTemplateCodeAgencyIdKey(Long ucUserId, String templateCode, Integer agencyId) {
        return String.format("%s-%s-%s", ucUserId, templateCode, agencyId);
    }

    private List<UcUserContractEntity> getLinLongWaitSignUcUserContractEntities(Map<String, List<Long>> idCardsMap) {
        HashSet<Long> userIdSet = Sets.newHashSet();
        Collection<List<Long>> values = idCardsMap.values();
        values.forEach(userIdSet::addAll);
        UcUserContractCriteria ucUserContractCriteria = new UcUserContractCriteria();
        ucUserContractCriteria.setUcUserIds(userIdSet);
        // 时间问题，目前仅支持霖珑的合同
        ucUserContractCriteria.setPlatformType(1);
        ucUserContractCriteria.setContractStatus(ContractStatusEnum.SIGNING.getCode());
        return selectByCriteria(ucUserContractCriteria);
    }

    private List<UcUserContractEntity> getLinLongWaitSignUcUserContractEntities(Map<String, List<Long>> idCardsMap, Boolean needStatus) {
        HashSet<Long> userIdSet = Sets.newHashSet();
        Collection<List<Long>> values = idCardsMap.values();
        values.forEach(userIdSet::addAll);
        UcUserContractCriteria ucUserContractCriteria = new UcUserContractCriteria();
        ucUserContractCriteria.setUcUserIds(userIdSet);
        // 时间问题，目前仅支持霖珑的合同
        ucUserContractCriteria.setPlatformType(1);
        if (needStatus) {
            ucUserContractCriteria.setContractStatus(ContractStatusEnum.SIGNING.getCode());
        }
        return selectByCriteria(ucUserContractCriteria);
    }


    private Boolean checkOldVersion() {
        String v = RequestContextHolderUtil.getRequest().getHeader("_v");
        if (StringUtils.isBlank(v)) {
            return Boolean.FALSE;
        }
        String replace = v.replace(".", "");
        int version = Integer.parseInt(replace);
        if (version >= Integer.parseInt(limitVersion)) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    @Override
    public boolean getContractExistByStatus(Long ucUserId, String templateCode, List<Integer> contractStatus) {
        //校验是否存在签署失败和签署成功合同
        LambdaQueryWrapper<UcUserContractEntity> lambdaQueryWrapper = Wrappers.<UcUserContractEntity>lambdaQuery()
                .eq(UcUserContractEntity::getUserId, ucUserId)
                .eq(UcUserContractEntity::getTemplateCode, templateCode)
                .in(UcUserContractEntity::getContractStatus, contractStatus)
                .eq(UcUserContractEntity::getDelFlag, YesNoEnum.NO.getValue());
        Integer count = baseMapper.selectCount(lambdaQueryWrapper);
        return count > 0;
    }

    @Override
    public Integer cancelContract(Long ucUserId, List<String> templateCodes) {
        return baseMapper.cancelContract(ucUserId, templateCodes);
    }

    @Override
    public UcContractDetailVO selectLastContractBySceneCodeAndUserId(Integer sceneCode, Long ucUserId) {
        String templateCode = contractAgreementTemplateService.queryLastTemplateCodeBySceneType(sceneCode);
        UcUserContractEntity ucUserContractEntity = selectByUcUserIdAndTemplateCode(ucUserId, templateCode);
        List<ContractAgreementTemplateEntity> templateEntityList = contractAgreementTemplateService.queryTemplateByCode(Sets.newHashSet(templateCode));
        Map<String, String> templateCodeAndName = templateEntityList.stream().collect(Collectors.toMap(ContractAgreementTemplateEntity::getTemplateCode, ContractAgreementTemplateEntity::getTemplateName, (k1, k2) -> k1));
        UcContractDetailVO ucContractDetailVO = new UcContractDetailVO();
        BeanUtils.copyProperties(ucUserContractEntity, ucContractDetailVO);
        String contractName = templateCodeAndName.get(ucUserContractEntity.getTemplateCode());
        ucContractDetailVO.setContractName(contractName);
        ucContractDetailVO.setCreateTime(ucUserContractEntity.getCreatedAt());
        ucContractDetailVO.setContractStatusStr(ContractStatusEnum.getValueByCode(ucUserContractEntity.getContractStatus()));
        ucContractDetailVO.setContractId(ucUserContractEntity.getId());
        return ucContractDetailVO;
    }

    @Override
    public List<UcContractDetailVO> selectContractBySceneCodeAndUserId(Integer sceneCode, List<Long> ucUserIds) {
        List<String> templateCode = contractAgreementTemplateService.queryTemplateCodeListBySceneType(sceneCode);


        LambdaQueryWrapper<UcUserContractEntity> lambdaQueryWrapper = Wrappers.<UcUserContractEntity>lambdaQuery()
                .in(CollUtil.isNotEmpty(ucUserIds), UcUserContractEntity::getUserId, ucUserIds)
                .in(CollUtil.isNotEmpty(templateCode), UcUserContractEntity::getTemplateCode, templateCode)
                .eq(UcUserContractEntity::getDelFlag, YesNoEnum.NO.getValue());
        List<UcUserContractEntity> ucUserContractEntities = baseMapper.selectList(lambdaQueryWrapper);
        List<UcContractDetailVO> result = Lists.newArrayList();

        ucUserContractEntities.forEach(x -> {
            UcContractDetailVO ucContractDetailVO = BeanUtil.toBean(x, UcContractDetailVO.class);
            ucContractDetailVO.setCreateTime(x.getCreatedAt());
            result.add(ucContractDetailVO);
        });
        return result;

    }

    @Override
    public String queryUserThirdAuthUrl() {
        DoctorSimpleUserInfoResponse doctorSimpleUserInfoResponse = getDoctorEntity(UserUtil.getUserId());
        Integer agencyId = getAgencyIdByDoctorId(Long.valueOf(doctorSimpleUserInfoResponse.getDoctorId()));


        String thirdAuthUrl = getThirdAuthUrl(doctorSimpleUserInfoResponse, agencyId);
        if (StrUtil.isEmpty(thirdAuthUrl)) {
            throw new BusinessException(ResultStatus.ERROR.getCode(), "未查询到人脸识别信息, 请稍后再试");
        }

        TaxStatusResponse taxStatusResponse = validateTaxStatusForFacialRecognition(doctorSimpleUserInfoResponse.getUcDoctorId(), agencyId, TaxStatusEnum.FACE_WAIT, TaxStatusEnum.FACE_ING);

        updateTaxStatus(taxStatusResponse, doctorSimpleUserInfoResponse, TaxStatusEnum.FACE_ING, TaxOperateConstant.TAX_OPERATE_CONTENT_FACIAL_RECOGNITION, TaxOperateConstant.TAX_OPERATE_REMARK_FACIAL_RECOGNITION_ING, UserUtil.getUserId());

//        if (AgencyEnum.isHaiNan(agencyId)) {
//
//            TaxStatusResponse tongLuTaxStatusResponse = validateTaxStatusForFacialRecognition(doctorSimpleUserInfoResponse.getUcDoctorId(), AgencyEnum.TONGLU.getCode(), TaxStatusEnum.FACE_WAIT, TaxStatusEnum.FACE_ING);
//
//            updateTaxStatus(tongLuTaxStatusResponse, doctorSimpleUserInfoResponse, TaxStatusEnum.FACE_ING, TaxOperateConstant.TAX_OPERATE_CONTENT_FACIAL_RECOGNITION, TaxOperateConstant.TAX_OPERATE_REMARK_FACIAL_RECOGNITION_ING, UserUtil.getUserId());
//        }

        return thirdAuthUrl;
    }

    @Override
    public void completeFacialRecognition(Long ucUserId, Integer agencyId) {
        ucUserId = ucUserId == null ? UserUtil.getUserId() : ucUserId;
        DoctorSimpleUserInfoResponse doctorSimpleUserInfoResponse = getDoctorEntity(ucUserId);
        agencyId = agencyId == null ? getAgencyIdByDoctorId(Long.valueOf(doctorSimpleUserInfoResponse.getDoctorId())) : agencyId;

        String thirdAuthUrl = getThirdAuthUrl(doctorSimpleUserInfoResponse, agencyId);
        log.info("暂未完成人脸识别 return doctorId:{}", doctorSimpleUserInfoResponse.getDoctorId());

        if (StrUtil.isEmpty(thirdAuthUrl)) {
            TaxStatusResponse taxStatusResponse = validateTaxStatusForFacialRecognition(doctorSimpleUserInfoResponse.getUcDoctorId(), agencyId, TaxStatusEnum.FACE_ING);

            updateTaxStatus(taxStatusResponse, doctorSimpleUserInfoResponse, TaxStatusEnum.ING, TaxOperateConstant.TAX_OPERATE_CONTENT_FACIAL_RECOGNITION, TaxOperateConstant.TAX_OPERATE_REMARK_FACIAL_RECOGNITION_COMPLETE, ucUserId);

//            if (AgencyEnum.isHaiNan(agencyId)) {
//
//                TaxStatusResponse tongLuTaxStatusResponse = validateTaxStatusForFacialRecognition(doctorSimpleUserInfoResponse.getUcDoctorId(), AgencyEnum.TONGLU.getCode(), TaxStatusEnum.FACE_ING);
//
//                updateTaxStatus(tongLuTaxStatusResponse, doctorSimpleUserInfoResponse, TaxStatusEnum.ING, TaxOperateConstant.TAX_OPERATE_CONTENT_FACIAL_RECOGNITION, TaxOperateConstant.TAX_OPERATE_REMARK_FACIAL_RECOGNITION_COMPLETE, ucUserId);
//            }

            expireBacklogForFacialRecognition(Long.valueOf(doctorSimpleUserInfoResponse.getDoctorId()));
        }
    }

    @Override
    public void pushFaceBacklog(PushFaceBacklogRequest pushFaceBacklogRequest) {
        int num = 0;
        List<UcUserContractEntity> ucUserContractList = baseMapper.selectList(Wrappers.<UcUserContractEntity>lambdaQuery()
                .eq(UcUserContractEntity::getTemplateCode, TemplateCodeEnum.LICENSE_COOPERATION_AGREEMENT.getCode())
                .eq(UcUserContractEntity::getContractStatus, ContractStatusEnum.EXPIRED.getCode())
                .eq(UcUserContractEntity::getDelFlag, YesNoEnum.NO.getValue())
                .in(CollectionUtil.isNotEmpty(pushFaceBacklogRequest.getContractNoList()), UcUserContractEntity::getContractNo, pushFaceBacklogRequest.getContractNoList())
                .in(CollectionUtil.isNotEmpty(pushFaceBacklogRequest.getUcDoctorId()), UcUserContractEntity::getUserId, pushFaceBacklogRequest.getUcDoctorId())
                .eq(StrUtil.isNotEmpty(pushFaceBacklogRequest.getRemark()), UcUserContractEntity::getRemark, pushFaceBacklogRequest.getRemark())
                .between(pushFaceBacklogRequest.getEndTime() != null, UcUserContractEntity::getCreatedAt, pushFaceBacklogRequest.getStarTime(), pushFaceBacklogRequest.getEndTime()));
        List<UcUserContractEntity> finalContractList = ucUserContractList.stream().distinct().collect(Collectors.toList());
        log.info("推送人脸识别医生代办数量 size:{}", finalContractList.size());
        Map<Long, Long> doctorMap = doctorService.getDoctorIdsByUcDoctorIds(finalContractList.stream().map(UcUserContractEntity::getUserId).collect(Collectors.toList()));
        for (UcUserContractEntity ucUserContractEntity : finalContractList) {
            try {
                log.info("开始处理第【{}】个, ID【{}】,用户中心ID【{}】", ++num, doctorMap.get(ucUserContractEntity.getUserId()), ucUserContractEntity.getUserId());
                mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, generateTaxUpdateBacklog(doctorMap.get(ucUserContractEntity.getUserId()), ucUserContractEntity.getUserId()));

            } catch (Exception e) {
                ucUserContractEntity.setRemark("操作失败");
                ucUserContractEntity.setChangedAt(LocalDateTime.now());
                baseMapper.updateById(ucUserContractEntity);
                log.info("用户中心ID【{}】处理失败  e:{}", ucUserContractEntity.getUserId(), e.getMessage());
            }
            ThreadUtil.sleep(pushSleep);
        }
    }

    private BacklogMqMsg generateTaxUpdateBacklog(Long doctorId, Long doctorUcUserId) {
        return new BacklogMqMsg()
                .setOwnerId(doctorId)
                .setUcOwnerId(doctorUcUserId)
                .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                .setBacklogType(BacklogTypeEnum.DOCTOR_TAX_UPDATE.getValue())
                .setBusinessType(BacklogBusinessTypeEnum.DOCTOR_TAX_UPDATE.getValue())
                //防止重复消费，设BusinessId为医生id
                .setBusinessId(doctorId)
                .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .setBacklogTitle(BacklogConstant.BACKLOG_TITLE_DOCTOR_TAX_UPDATE)
                .setBacklogContent(BacklogConstant.BACKLOG_CONTENT_DOCTOR_TAX_UPDATE)
                .setBacklogOperation(BacklogOperationEnum.DOCTOR_TAX_UPDATE_GENERATE.getValue())
                .setBacklogToIdentity(UserTypeEnum.DOCTOR.getValue())
                .setExpiredTime(DateUtils.addDays(new Date(), backlogTaxUpdateExpireDays))
                .setRemindTime(DateUtils.addDays(new Date(), backlogTaxUpdateExpireDays))
                .setCreatedByIdentity(UserTypeEnum.DOCTOR.getValue())
                .setCreatedBy(doctorUcUserId)
                .setChangedBy(doctorUcUserId);
    }

    @Override
    public void facialRecognitionSyncJob() {
        List<TaxStatusResponse> taxStatusResponses = taxStatusRemotePlus.selectByTaxStatus(Collections.singletonList(TaxStatusEnum.FACE_ING.getValue()));
        if (CollectionUtil.isEmpty(taxStatusResponses)) {
            log.info("暂无人脸识别中用户  return");
            return;
        }
        taxStatusResponses.forEach(o -> {
            completeFacialRecognition(o.getUcUserId(), o.getAgencyId());
        });
    }

    private void expireBacklogForFacialRecognition(Long doctorId) {
        try {
            BacklogMqMsg bankCardBacklogMqMsg = new BacklogMqMsg()
                    .setBacklogType(BacklogTypeEnum.DOCTOR_FACIAL_RECOGNITION.getValue())
                    .setBacklogOperation(BacklogOperationEnum.DOCTOR_FACIAL_RECOGNITION_CLOSE.getValue())
                    .setBusinessId(doctorId);
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, bankCardBacklogMqMsg);
            log.info("关闭医生人脸识别待办 doctorId:{}", doctorId);
        } catch (Exception e) {
            log.error("关闭医生人脸识别待办异常，businessId={}", doctorId, e);
        }
    }

    private DoctorSimpleUserInfoResponse getDoctorEntity(Long ucUserId) {
        List<DoctorSimpleUserInfoResponse> doctorList = doctorService.selectDoctorSimpleUserInfoByUcUserIds(Collections.singletonList(ucUserId));
        if (CollectionUtil.isEmpty(doctorList)) {
            throw new BusinessException(ResultStatus.ERROR.getCode(), "用户不存在");
        }
        return doctorList.get(0);
    }

    private Integer getAgencyIdByDoctorId(Long doctorId) {
        return drRecordRelationService.selectAgencyIdByDoctorId(doctorId);
    }

    private TaxStatusResponse validateTaxStatusForFacialRecognition(Long ucUserId, Integer agencyId, TaxStatusEnum... validStatuses) {
        TaxStatusResponse taxStatusResponse = taxStatusRemotePlus.selectByUcUserIdAndAgencyId(ucUserId, agencyId);
        if (Arrays.stream(validStatuses).noneMatch(status -> status.getValue().equals(taxStatusResponse.getTaxStatus()))) {
            throw new BusinessException(ResultStatus.ERROR.getCode(), "未处于有效的人脸识别阶段，无法进行人脸识别操作");
        }
        return taxStatusResponse;
    }

    private String getThirdAuthUrl(DoctorSimpleUserInfoResponse doctorSimpleUserInfoResponse, Integer agencyId) {
        QueryUserStatusRequest queryUserStatusRequest = new QueryUserStatusRequest();
        queryUserStatusRequest.setIdNo(doctorSimpleUserInfoResponse.getIdCard());
        queryUserStatusRequest.setUserName(doctorSimpleUserInfoResponse.getName());
        queryUserStatusRequest.setTenantId(linLongUtils.convertTenantId(agencyId));

        UserStatusResponse userStatusResponse = linLongTaxFacadePlus.queryUserStatus(queryUserStatusRequest);
        if (userStatusResponse == null) {
            log.info("[查询用户状态失败]  userName:{}  idNo:{}", doctorSimpleUserInfoResponse.getName(), doctorSimpleUserInfoResponse.getIdCard());
            return StrUtil.EMPTY;
        }
        return userStatusResponse.getThirdAuthUrl();
    }

    private void updateTaxStatus(TaxStatusResponse taxStatusResponse, DoctorSimpleUserInfoResponse doctorSimpleUserInfoResponse, TaxStatusEnum afterStatus, String content, String remark, Long ucUserId) {
        UpdateTaxStatusRequest updateTaxStatusRequest = UpdateTaxStatusRequest.builder()
                .beforeTaxStatus(taxStatusResponse.getTaxStatus())
                .afterTaxStatus(afterStatus.getValue())
                .operateId(ucUserId)
                .operateName(doctorSimpleUserInfoResponse.getName())
                .operateType(OperateTypeEnum.DOCTOR.getCode())
                .id(taxStatusResponse.getId())
                .flag(YesNoEnum.YES.getValue())
                .operateContent(content)
                .remark(remark)
                .build();
        taxStatusRemotePlus.updateTaxStatus(updateTaxStatusRequest);
    }
}
