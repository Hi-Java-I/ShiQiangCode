package com.naiterui.ehp.bs.recommend.service.prescription.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.erp.query.model.StaffVo;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.common.mq.InvalidPrescriptionAuditMqMsg;
import com.drstrong.health.common.mq.PrescriptionAuditPassMqMsg;
import com.drstrong.health.common.request.prescription.BdModifyInvalidAgreementAuditReq;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.vo.prescription.PrescriptionDiagnosisVO;
import com.drstrong.health.common.vo.prescription.PrescriptionDraftVO;
import com.drstrong.health.common.vo.prescription.PrescriptionSkuVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.finance.model.request.policy.OldPolicySynRequest;
import com.drstrong.health.product.model.dto.DictDTO;
import com.drstrong.health.product.model.dto.product.GenerateCombinedProductCodeDTO;
import com.drstrong.health.product.model.entity.incentive.SkuIncentivePolicyEntity;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.prescription.*;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionDraftMapper;
import com.naiterui.ehp.bs.recommend.remote.ICmsFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IProductDictFeignClinet;
import com.naiterui.ehp.bs.recommend.remote.IStaffFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.service.ILogService;
import com.naiterui.ehp.bs.recommend.service.prescription.*;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.util.QiWeiMessageUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author huangpeng
 * @description PrescriptionDraftServiceImpl
 * @since 2024/10/9
 */
@Slf4j
@Service
public class PrescriptionDraftServiceImpl extends ServiceImpl<PrescriptionDraftMapper, PrescriptionDraftEntity> implements IPrescriptionDraftService {

    private static final String PRESCRIPTION_DRAFT_SN_PRIFX = "A";

    @Resource
    private IChinesePrescriptionInfoService chinesePrescriptionInfoService;

    @Resource
    private IPrescriptionDiagnosisService diagnosisService;

    @Resource
    private IPrescriptionSkuDetailService medicineDetailService;

    @Resource
    private ProductFeignPlus productFeignPlus;

    @Resource
    private IPrescriptionAuditRecordService prescriptionAuditRecordService;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private PrescriptionOperationLogService prescriptionOperationLogService;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private ILogService logService;

    @Resource
    private ICmsFeignClient cmsFeignClient;

    @Resource
    private FinanceFeignPlus financeFeignPlus;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private IStaffFeignClient iStaffFeignClient;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Autowired
    private IProductDictFeignClinet iProductDictFeignClinet;

    @Resource
    private Environment environment;

    @Value("${prescription.audit.bd.ucUserId:-1}")
    public Integer prescriptionAuditBdUcUserId;

    @Value("${recommend.prescription.audit.pass.event.topic}")
    private String prescriptionAuditPassEventTopic;

    @Value("${recommend.prescription.audit.pass.event.tag}")
    private String prescriptionAuditPassEventTag;

    @Value("${recommend.prescription.audit.bd.pass.event.topic}")
    private String prescriptionAuditBDPassEventTopic;

    @Value("${recommend.prescription.audit.bd.pass.event.tag}")
    private String prescriptionAuditBDPassEventTag;

    @Value("${recommend.prescription.audit.robot.url}")
    private String protocolRobotUrl;

    @Value("${recommend.prescription.audit.invalid.event.topic}")
    private String prescriptionAuditInvalidEventTopic;

    @Value("${recommend.prescription.audit.invalid.event.tag}")
    private String prescriptionAuditInvalidEventTag;

    @Value("${img.file.url}")
    private String prefixUrl;

    /**
     * 保存协定方快照信息
     * 目前只针对合作协定方
     *
     * @param dto
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveProtocolDraft(ProtocolPrescriptionDTO dto, Boolean auditFlag) {
        String prescriptionSn = dto.getPrescriptionSn();
        Boolean updateFlag = StrUtil.isNotEmpty(prescriptionSn);
        GenerateCombinedProductCodeDTO codeDTO = GenerateCombinedProductCodeDTO.builder().code(ProductTypeEnum.AGREEMENT_COMBINATION.getCode()).date(DateUtil.getCurrentDate()).build();
        GenerateCombinedProductCodeDTO productCodeDTO = productFeignPlus.generateCombinedProductCode(Arrays.asList(codeDTO)).stream().findFirst().get();
        String bussinessSn = PRESCRIPTION_DRAFT_SN_PRIFX + productCodeDTO.getSn();
        PrescriptionDraftEntity prescriptionDraftEntity = null;
        PrescriptionEntity prescriptionEntity = null;
        if (updateFlag) {
            prescriptionEntity = prescriptionService.buildUpdatePrescriptionEntity(dto);
            PrescriptionDraftEntity entity = BeanUtil.copyProperties(prescriptionEntity, PrescriptionDraftEntity.class);
            prescriptionDraftEntity = getLastByprescriptionSn(prescriptionSn);
            if (Objects.nonNull(prescriptionDraftEntity) && ObjectUtil.equals(prescriptionDraftEntity.getAuditStatus(), PrescriptionAuditStatusEnum.PROVINCIAL_AUDIT_NOT_PASS.getValue())) {
                //2.审核不通过后二次编辑协定方
                bussinessSn = prescriptionDraftEntity.getBussinessSn();
                entity.setId(prescriptionDraftEntity.getId());
                entity.setBussinessSn(prescriptionDraftEntity.getBussinessSn());
                entity.setAuditStatus(auditFlag ? PrescriptionAuditStatusEnum.WAIT_AUDIT.getValue() : prescriptionDraftEntity.getAuditStatus());
                this.updateById(entity);
                prescriptionDraftEntity = entity;
            } else {
                //1.编辑协定方(首次)
                prescriptionDraftEntity = BeanUtil.copyProperties(prescriptionEntity, PrescriptionDraftEntity.class);
                prescriptionDraftEntity.setBussinessSn(bussinessSn);
                this.save(prescriptionDraftEntity);
            }
        } else {
            //1.新增协定方
            prescriptionEntity = prescriptionService.saveProtocolPrescription(dto);
            prescriptionSn = productCodeDTO.getSn();
            prescriptionEntity.setPrescriptionSn(prescriptionSn);
            prescriptionDraftEntity = BeanUtil.copyProperties(prescriptionEntity, PrescriptionDraftEntity.class);
            prescriptionDraftEntity.setBussinessSn(bussinessSn);
            //保存协定方快照信息
            this.save(prescriptionDraftEntity);
        }
        //保存、修改中药处方扩展信息
        chinesePrescriptionInfoService.batchSaveChineseProtocolPrescriptionInfo(bussinessSn, dto);
        //保存处方诊断
        diagnosisService.batchSavePrescriptionDiagnosis(bussinessSn, dto.getDiagnosisList());
        //保存处方药品
        medicineDetailService.batchSavePrescriptionMedicine(bussinessSn, dto.getSkuList());
        //操作日志
        prescriptionOperationLogService.asyncAddOperationLog(prescriptionSn, dto.getOperatorUcName(), updateFlag ? OperateLogTypeEnum.UPDATE.getCode() : OperateLogTypeEnum.INSERT.getCode(), JSON.toJSONString(prescriptionService.queryPrescriptionDetailInfo(prescriptionSn, Boolean.TRUE)));
        if (auditFlag) {
            //插入待审核记录
            PrescriptionAuditRecordEntity auditRecordEntity = BeanUtil.copyProperties(prescriptionDraftEntity, PrescriptionAuditRecordEntity.class);
            prescriptionDraftEntity.setAuditStatus(PrescriptionAuditStatusEnum.WAIT_AUDIT.getValue());
            prescriptionAuditRecordService.save(auditRecordEntity);
            //发送审核MQ
            sendBDPrescriptionAuditMQ(prescriptionDraftEntity);
        }
        return bussinessSn;
    }

    /**
     * 首次编辑/更换协定方产权人 - 发送审核MQ
     *
     * @param prescriptionDraftEntity
     */
    private void sendBDPrescriptionAuditMQ(PrescriptionDraftEntity prescriptionDraftEntity) {
        StaffVo staffVo = checkSystemAlarm(prescriptionDraftEntity);
        if (Objects.nonNull(staffVo)) {
            SimpleUcUserVO simpleUcUserVO = ucUserFacadePlus.getSimpleUcUserInfoByEprId(staffVo.getStaffSn());
            if (Objects.nonNull(simpleUcUserVO)) {
                PrescriptionAuditPassMqMsg prescriptionAuditPassMqMsg = PrescriptionAuditPassMqMsg.builder()
                        .bussinessSn(prescriptionDraftEntity.getBussinessSn())
                        .prescriptionSn(prescriptionDraftEntity.getPrescriptionSn())
                        .prescriptionName(prescriptionDraftEntity.getPrescriptionName())
                        .bdUcUserId(simpleUcUserVO.getId())
                        .build();
                prescriptionAuditPassMqMsg.setUcDoctorId(prescriptionDraftEntity.getSourceUcId());
                mqMessageHandler.sendMsg(prescriptionAuditPassEventTopic, prescriptionAuditPassEventTag, prescriptionAuditPassMqMsg);
            }
        } else if (prescriptionAuditBdUcUserId != -1) {
            //灰度测试代码 后期去除
            PrescriptionAuditPassMqMsg prescriptionAuditPassMqMsg = PrescriptionAuditPassMqMsg.builder()
                    .bussinessSn(prescriptionDraftEntity.getBussinessSn())
                    .prescriptionSn(prescriptionDraftEntity.getPrescriptionSn())
                    .prescriptionName(prescriptionDraftEntity.getPrescriptionName())
                    .bdUcUserId(Long.valueOf(prescriptionAuditBdUcUserId))
                    .build();
            prescriptionAuditPassMqMsg.setUcDoctorId(prescriptionDraftEntity.getSourceUcId());
            mqMessageHandler.sendMsg(prescriptionAuditPassEventTopic, prescriptionAuditPassEventTag, prescriptionAuditPassMqMsg);
        }
    }

    /**
     * 企业微信告警
     *
     * @param prescriptionDraftEntity
     */
    @Override
    public StaffVo checkSystemAlarm(PrescriptionDraftEntity prescriptionDraftEntity) {
        String warnContent = StrUtil.EMPTY;
        BsUserInfoVO bsUserInfoVO = ucUserFacadePlus.selectBdByUcDoctorId(prescriptionDraftEntity.getSourceUcId());
        if (Objects.isNull(bsUserInfoVO)) {
            warnContent = Arrays.toString(environment.getActiveProfiles()) + String.format("  《%s》协定方所属医生未绑定BD,无法生成协定方待审核工单,协定方编码为:%s", prescriptionDraftEntity.getPrescriptionName(), prescriptionDraftEntity.getPrescriptionSn());
        } else {
            StaffVo staffVo = getProvincialStaffVo(bsUserInfoVO.getErpId());
            if (Objects.nonNull(staffVo)) {
                return staffVo;
            }
            warnContent = Arrays.toString(environment.getActiveProfiles()) + String.format("  《%s》协定方未找到对应省总,无法生成协定方待审核工单,协定方编码为:%s", prescriptionDraftEntity.getPrescriptionName(), prescriptionDraftEntity.getPrescriptionSn());
        }
        QiWeiMessageUtil.sendWithUrl(Collections.emptyList(), warnContent, protocolRobotUrl);
        return null;
    }

    /**
     * 医生换绑导致省总更换 -> 失效 + 生成新待办/工单
     *
     * @param bdModifyInvalidAgreementAuditReq
     */
    @Override
    public void bdModifyInvalidAgreementAudit(BdModifyInvalidAgreementAuditReq bdModifyInvalidAgreementAuditReq) {
        try {
            log.info("invoke PrescriptionDraftServiceImpl.bdModifyInvalidAgreementAudit bdModifyInvalidAgreementAuditReq:{}", JSON.toJSONString(bdModifyInvalidAgreementAuditReq));
            if (CollectionUtils.isEmpty(bdModifyInvalidAgreementAuditReq.getDoctorIdList()) || Objects.isNull(bdModifyInvalidAgreementAuditReq.getOldRepresentId())) {
                return;
            }
            Long oldBussinessId = bdModifyInvalidAgreementAuditReq.getOldRepresentId();
            BsUserInfoVO bsUserInfoVO = ucUserFacadePlus.selectById(oldBussinessId);
            StaffVo oldStaffVo = getProvincialStaffVo(bsUserInfoVO.getErpId());
            SimpleUcUserVO simpleUcUserVO = null;
            StaffVo newStaffVo = null;
            if (StrUtil.isNotEmpty(bdModifyInvalidAgreementAuditReq.getNewRepresentErpId()) && bdModifyInvalidAgreementAuditReq.getBindFlag()) {
                //换绑 - 获取新的BD省总信息
                String newBdErpId = bdModifyInvalidAgreementAuditReq.getNewRepresentErpId();
                newStaffVo = getProvincialStaffVo(newBdErpId);
                if (Objects.nonNull(newStaffVo)) {
                    simpleUcUserVO = ucUserFacadePlus.getSimpleUcUserInfoByEprId(newStaffVo.getStaffSn());
                }
            }
            log.info("oldStaffVo:{} newStaffVo:{}", JSON.toJSONString(oldStaffVo), JSON.toJSONString(newStaffVo));
            if (Objects.nonNull(oldStaffVo) && Objects.nonNull(newStaffVo) && oldStaffVo.getStaffSn().equals(newStaffVo.getStaffSn())) {
                return;
            }
            List<DoctorVO> doctorVOList = doctorFacadePlus.selectByDoctorIdList(bdModifyInvalidAgreementAuditReq.getDoctorIdList());
            List<PrescriptionDraftEntity> draftEntityList = this.baseMapper.selectList(new LambdaQueryWrapper<PrescriptionDraftEntity>()
                    .in(PrescriptionDraftEntity::getSourceUcId, doctorVOList.stream().map(DoctorVO::getUcUserId).collect(Collectors.toSet()))
                    .ne(PrescriptionDraftEntity::getAuditStatus, PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue())
                    .eq(PrescriptionDraftEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode()));
            if (CollectionUtils.isEmpty(draftEntityList)) {
                return;
            }
            if (Objects.nonNull(newStaffVo) && bdModifyInvalidAgreementAuditReq.getBindFlag()) {
                LocalDateTime now = LocalDateTime.now();
                for (PrescriptionDraftEntity draft : draftEntityList) {
                    //给新省总生成工单/待办
                    PrescriptionAuditPassMqMsg prescriptionAuditPassMqMsg = PrescriptionAuditPassMqMsg.builder()
                            .bussinessSn(draft.getBussinessSn())
                            .prescriptionSn(draft.getPrescriptionSn())
                            .prescriptionName(draft.getPrescriptionName())
                            .bdUcUserId(simpleUcUserVO.getId())
                            .build();
                    prescriptionAuditPassMqMsg.setUcDoctorId(draft.getSourceUcId());
                    mqMessageHandler.sendMsg(prescriptionAuditPassEventTopic, prescriptionAuditPassEventTag, prescriptionAuditPassMqMsg);
                    PrescriptionAuditRecordEntity recordEntity = PrescriptionAuditRecordEntity.builder()
                            .bussinessSn(draft.getBussinessSn())
                            .auditStatus(PrescriptionAuditStatusEnum.WAIT_AUDIT.getValue())
                            .createdAt(now)
                            .createdBy(draft.getCreatedBy())
                            .changedAt(now)
                            .changedBy(draft.getChangedBy())
                            .build();
                    prescriptionAuditRecordService.save(recordEntity);
                    draft.setAuditStatus(PrescriptionAuditStatusEnum.WAIT_AUDIT.getValue());
                    this.baseMapper.updateById(draft);
                }
            }
            if (Objects.isNull(newStaffVo) && bdModifyInvalidAgreementAuditReq.getBindFlag()) {
                for (PrescriptionDraftEntity draft : draftEntityList) {
                    String warnContent = Arrays.toString(environment.getActiveProfiles()) + String.format("  《%s》协定方未找到对应省总,无法生成协定方待审核工单,协定方编码为:%s", draft.getPrescriptionName(), draft.getPrescriptionSn());
                    QiWeiMessageUtil.sendWithUrl(Collections.emptyList(), warnContent, protocolRobotUrl);
                }
            }
            //失效BD工单/待办MQ
            if (Objects.nonNull(oldStaffVo)) {
                InvalidPrescriptionAuditMqMsg invalidPrescriptionAuditMqMsg = InvalidPrescriptionAuditMqMsg.builder()
                        .invalidLog(InvalidPrescriptionAuditMqMsg.BD_MODIFY_INVALIDLOG)
                        .prescriptionSnList(draftEntityList.stream().map(PrescriptionDraftEntity::getPrescriptionSn).collect(Collectors.toList()))
                        .build();
                invalidPrescriptionAuditMqMsg.setUcDoctorId(doctorVOList.iterator().next().getUcUserId());
                mqMessageHandler.sendMsg(prescriptionAuditInvalidEventTopic, prescriptionAuditInvalidEventTag, invalidPrescriptionAuditMqMsg);
            }
        } catch (Exception e) {
            log.error("医生换绑BD失效协定方审核工单/待异常,bdModifyInvalidAgreementAuditReq:{}", JSON.toJSONString(bdModifyInvalidAgreementAuditReq), e);
        }
    }

    /**
     * 根据 erpID 获取当前 BD 的省总信息
     *
     * @param erpId
     * @return
     */
    @Override
    public StaffVo getProvincialStaffVo(String erpId) {
        List<StaffVo> staffVoList = iStaffFeignClient.getAllLeaderByStaffNew(erpId).getData();
        log.info("invoke getProvincialStaffVo staffVoList:{} ", JSON.toJSONString(staffVoList));
        if (CollectionUtils.isEmpty(staffVoList)) {
            return null;
        }
        Map<String, StaffVo> staffVoMap = staffVoList.stream().collect(Collectors.toMap(StaffVo::getJobName, dt -> dt, (v1, v2) -> v1));
        return Stream.of("分公司负责人", "分公司总经理", "分公司副总经理").map(staffVoMap::get).filter(Objects::nonNull).findFirst().orElse(null);
    }

    /**
     * 医生绑定BD生成协定方审核工单/待办
     *
     * @param doctorId
     * @param erpId
     */
    @Override
    public void bdBindCreateAgreementAudit(Long doctorId, String erpId) {
        try {
            DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(doctorId);
            if (Objects.isNull(doctorVO)) {
                log.warn("医生信息不存在");
                return;
            }
            StaffVo staffVo = getProvincialStaffVo(erpId);
            if (Objects.isNull(staffVo)) {
                log.warn("未找到BD对应的省总");
                return;
            }
            SimpleUcUserVO simpleUcUserVO = ucUserFacadePlus.getSimpleUcUserInfoByEprId(staffVo.getStaffSn());
            List<PrescriptionDraftEntity> draftEntityList = this.baseMapper.selectList(new LambdaQueryWrapper<PrescriptionDraftEntity>()
                    .eq(PrescriptionDraftEntity::getSourceUcId, doctorVO.getUcUserId())
                    .ne(PrescriptionDraftEntity::getAuditStatus, PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue())
                    .eq(PrescriptionDraftEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode()));
            if (Objects.isNull(simpleUcUserVO) || CollectionUtils.isEmpty(draftEntityList)) {
                return;
            }
            LocalDateTime now = LocalDateTime.now();
            for (PrescriptionDraftEntity draft : draftEntityList) {
                //给新省总生成工单/待办
                PrescriptionAuditPassMqMsg prescriptionAuditPassMqMsg = PrescriptionAuditPassMqMsg.builder()
                        .bussinessSn(draft.getBussinessSn())
                        .prescriptionSn(draft.getPrescriptionSn())
                        .prescriptionName(draft.getPrescriptionName())
                        .bdUcUserId(simpleUcUserVO.getId())
                        .build();
                prescriptionAuditPassMqMsg.setUcDoctorId(draft.getSourceUcId());
                mqMessageHandler.sendMsg(prescriptionAuditPassEventTopic, prescriptionAuditPassEventTag, prescriptionAuditPassMqMsg);
                PrescriptionAuditRecordEntity recordEntity = PrescriptionAuditRecordEntity.builder()
                        .bussinessSn(draft.getBussinessSn())
                        .auditStatus(PrescriptionAuditStatusEnum.WAIT_AUDIT.getValue())
                        .createdAt(now)
                        .createdBy(draft.getCreatedBy())
                        .changedAt(now)
                        .changedBy(draft.getChangedBy())
                        .build();
                prescriptionAuditRecordService.save(recordEntity);
                draft.setAuditStatus(PrescriptionAuditStatusEnum.WAIT_AUDIT.getValue());
                this.baseMapper.updateById(draft);
            }
        } catch (Exception e) {
            log.error("医生绑定BD生成协定方审核工单/待办失败,doctorId:{},erpId:{}", doctorId, erpId);
        }
    }

    @Override
    public void synOldPolicy(String synOldPolicyPrescription) {
        // 查询政策信息 并同步到新政策
        try {
            log.info("审核通过，开始同步到新政策, synOldPolicyPrescription:{}", synOldPolicyPrescription);
            if (StrUtil.isEmpty(synOldPolicyPrescription)) {
                log.info("无政策，不需要同步, synOldPolicyPrescription:{}", synOldPolicyPrescription);
                return;
            }
            SkuIncentivePolicyEntity skuIncentivePolicyEntity = productFeignPlus.queryPolicyBaseBySkuCode(synOldPolicyPrescription);
            if (skuIncentivePolicyEntity != null) {
                synOldPolicyToNewPolicy(skuIncentivePolicyEntity);
            }
        } catch (Exception e) {
            log.error("审核通过, 同步到新政策失败, prescriptionSn:{}", synOldPolicyPrescription, e);
        }
    }

    /**
     * 获取BD的上级领导信息
     *
     * @param erpId
     * @return
     */
    @Override
    public List<StaffVo> getBdLeaderInfoList(String erpId) {
        return iStaffFeignClient.getAllLeaderByStaffNew(erpId).getData();
    }

    /**
     * 审核完成后向线上协定方方库进入数据同步
     *
     * @param bussinessCode
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String syncProtocolDraft(String bussinessCode) {
        log.info("invoke PrescriptionDraftServiceImpl.syncProtocolDraft bussinessCode:{}", bussinessCode);
        PrescriptionDraftEntity prescriptionDraft = getByBussinessCode(bussinessCode);
        prescriptionDraft.setId(null);
        LambdaUpdateWrapper<PrescriptionDraftEntity> lambdaUpdateWrapper = new LambdaUpdateWrapper<PrescriptionDraftEntity>()
                .eq(PrescriptionDraftEntity::getBussinessSn, bussinessCode)
                .set(PrescriptionDraftEntity::getAuditStatus, PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue());
        this.update(lambdaUpdateWrapper);
        ChinesePrescriptionInfoEntity chinesePrescriptionInfoEntity = chinesePrescriptionInfoService.queryByPrescriptionSn(bussinessCode);
        PrescriptionEntity prescriptionEntity = prescriptionService.queryByPrescriptionSn(prescriptionDraft.getPrescriptionSn());
        ChinesePrescriptionInfoEntity chinesePrescriptionInfo = null;
        Boolean pushPrescriptionPriceChangeLogFlag = Boolean.FALSE;
        if (Objects.nonNull(prescriptionEntity)) {
            prescriptionDraft.setUseState(prescriptionEntity.getUseState());
            prescriptionDraft.setFirstUse(prescriptionEntity.getFirstUse());
            prescriptionDraft.setFirstUseTime(prescriptionEntity.getFirstUseTime());
            prescriptionDraft.setLastUseTime(prescriptionEntity.getLastUseTime());
            prescriptionDraft.setId(prescriptionEntity.getId());
            chinesePrescriptionInfo = chinesePrescriptionInfoService.queryByPrescriptionSn(prescriptionEntity.getPrescriptionSn());
            //编辑需要同步修改未购买且未过有效期的处方实例
            prescriptionInstanceRelationService.updatePrescriptionInstanceByPrescriptionSn(prescriptionEntity.getPrescriptionSn());
            pushPrescriptionPriceChangeLogFlag = Objects.nonNull(chinesePrescriptionInfo) && ObjectUtil.notEqual(chinesePrescriptionInfo.getPrice(), chinesePrescriptionInfoEntity.getPrice());
            chinesePrescriptionInfoService.delByPrescriptionSn(prescriptionEntity.getPrescriptionSn());
            diagnosisService.delPrescriptionDiagnosisBySn(prescriptionEntity.getPrescriptionSn());
            medicineDetailService.delPrescriptionMedicineBySn(prescriptionEntity.getPrescriptionSn());
        } else {
            pushPrescriptionPriceChangeLogFlag = Boolean.TRUE;
        }
        //协定方信息
        prescriptionService.saveOrUpdate(BeanUtil.copyProperties(prescriptionDraft, PrescriptionEntity.class));
        //扩展信息
        chinesePrescriptionInfoEntity.setPrescriptionSn(prescriptionDraft.getPrescriptionSn());
        chinesePrescriptionInfoService.saveOrUpdate(chinesePrescriptionInfoEntity);
        //处方诊断
        List<PrescriptionDiagnosisEntity> diagnosisEntityList = diagnosisService.queryByPrescriptionSn(bussinessCode);
        diagnosisEntityList.forEach(s -> s.setPrescriptionSn(prescriptionDraft.getPrescriptionSn()));
        diagnosisService.saveOrUpdateBatch(diagnosisEntityList);
        //处方明细
        List<PrescriptionSkuDetailEntity> skuDetailEntityList = medicineDetailService.queryByPrescriptionSn(bussinessCode);
        skuDetailEntityList.forEach(s -> s.setPrescriptionSn(prescriptionDraft.getPrescriptionSn()));
        medicineDetailService.saveOrUpdateBatch(skuDetailEntityList);
        //更新协定方有效率
        cmsFeignClient.updateEffectiveRate(prescriptionDraft.getPrescriptionSn(), Objects.isNull(chinesePrescriptionInfo));
        //协定方价格变更日志
        if (pushPrescriptionPriceChangeLogFlag) {
            pushPrescriptionPriceChangeLog(prescriptionDraft, prescriptionEntity, chinesePrescriptionInfoEntity, chinesePrescriptionInfo);
        }
        return prescriptionDraft.getPrescriptionSn();
    }
    /**
     * 协定方价格变更日志
     */
    private void pushPrescriptionPriceChangeLog(PrescriptionDraftEntity prescriptionDraft, PrescriptionEntity prescriptionEntity, ChinesePrescriptionInfoEntity chinesePrescriptionInfoEntity, ChinesePrescriptionInfoEntity chinesePrescriptionInfo) {
        ProtocolPrescriptionDTO protocolPrescriptionDTO = BeanUtil.copyProperties(prescriptionDraft, ProtocolPrescriptionDTO.class);
        protocolPrescriptionDTO.setIsFirstUse(Objects.nonNull(prescriptionEntity) && ObjectUtil.equals(prescriptionEntity.getFirstUse(), 1) ? Boolean.TRUE : Boolean.FALSE);
        protocolPrescriptionDTO.setPriceChangeUpdate(Boolean.TRUE);
        protocolPrescriptionDTO.setOperatorUcId(prescriptionDraft.getCreatedBy());
        protocolPrescriptionDTO.setBeforePrice(Objects.isNull(chinesePrescriptionInfo) ? BigDecimal.ZERO : BigDecimalUtil.F2Y(chinesePrescriptionInfo.getPrice()));
        protocolPrescriptionDTO.setPrice(BigDecimalUtil.F2Y(chinesePrescriptionInfoEntity.getPrice()));
        logService.pushPrescriptionPriceChangeLog(protocolPrescriptionDTO);
    }

    @Override
    public PrescriptionDraftEntity getByBussinessCode(String bussinessCode) {
        return this.getOne(new LambdaQueryWrapper<PrescriptionDraftEntity>().eq(PrescriptionDraftEntity::getBussinessSn, bussinessCode)
                .eq(PrescriptionDraftEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode()));
    }

    @Override
    public PrescriptionDraftEntity getLastByprescriptionSn(String prescriptionSn) {
        return this.getOne(new LambdaQueryWrapper<PrescriptionDraftEntity>().eq(PrescriptionDraftEntity::getPrescriptionSn, prescriptionSn)
                .eq(PrescriptionDraftEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .orderByDesc(PrescriptionDraftEntity::getId)
                .last("limit 1"));
    }

    /**
     * 根据审核状态获取协定方快照信息
     *
     * @return
     */
    @Override
    public List<PrescriptionVO> queryList(QueryPrescriptionRequest request) {
        return this.baseMapper.queryList(request);
    }

    /**
     * 协定方关联兼容
     *
     * @param prescriptionId
     * @param associationId
     */
    @Override
    public void associationById(Long prescriptionId, String associationId) {
        this.baseMapper.associationById(prescriptionId, associationId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delByPrescriptionSn(ProtocolPrescriptionDTO dto) {
        String prescriptionSn = dto.getPrescriptionSn();
        log.info("处方快照删除prescriptionSn:{}", prescriptionSn);
        List<PrescriptionDraftEntity> prescriptionDraftEntityList = this.baseMapper.selectList(new LambdaUpdateWrapper<PrescriptionDraftEntity>()
                .eq(PrescriptionDraftEntity::getPrescriptionSn, prescriptionSn).eq(PrescriptionDraftEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode()));
        if (CollectionUtils.isEmpty(prescriptionDraftEntityList)) {
            return;
        }
        LambdaUpdateWrapper<PrescriptionDraftEntity> updateWrapper = Wrappers.<PrescriptionDraftEntity>lambdaUpdate()
                .eq(PrescriptionDraftEntity::getPrescriptionSn, prescriptionSn)
                .eq(PrescriptionDraftEntity::getDelFlag, com.drstrong.health.common.enums.DelFlagEnum.NO.getValue())
                .set(PrescriptionDraftEntity::getChangedAt, LocalDateTimeUtil.now())
                .set(PrescriptionDraftEntity::getDelFlag, com.drstrong.health.common.enums.DelFlagEnum.YES.getValue())
                .set(ObjectUtil.isNotNull(dto.getOperatorUcId()), PrescriptionDraftEntity::getChangedBy, dto.getOperatorUcId());
        //删除处方主体
        this.update(updateWrapper);
        List<String> bussinessSnList = prescriptionDraftEntityList.stream().map(PrescriptionDraftEntity::getBussinessSn).collect(Collectors.toList());
        //删除处方扩展信息
        chinesePrescriptionInfoService.batchDelByPrescriptionSn(bussinessSnList);
        //删除处方诊断
        diagnosisService.batchDelPrescriptionBySn(bussinessSnList);
        //删除处方药品
        medicineDetailService.batchDelPrescriptionMedicineBySn(bussinessSnList);
    }

    @Override
    public PrescriptionDraftVO prescriptionDraftDatail(String prescriptionSn, Long recordId) {
        if (StrUtil.isBlank(prescriptionSn) && Objects.isNull(recordId)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "参数不能为空");
        }
        PrescriptionDraftEntity prescriptionDraftEntity = null;
        if (StrUtil.isNotBlank(prescriptionSn)) {
            prescriptionDraftEntity = getLastByprescriptionSn(prescriptionSn);
        }
        if (Objects.nonNull(recordId)) {
            PrescriptionAuditRecordEntity auditRecord = prescriptionAuditRecordService.getById(recordId);
            prescriptionDraftEntity = getByBussinessCode(auditRecord.getBussinessSn());
        }
        if (Objects.isNull(prescriptionDraftEntity)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "协定方不存在");
        }
        List<PrescriptionAuditRecordEntity> auditRecordEntities = prescriptionAuditRecordService.getByBussinessSnList(Lists.newArrayList(prescriptionDraftEntity.getBussinessSn())).stream().sorted(Comparator.comparing(PrescriptionAuditRecordEntity::getId).reversed()).collect(Collectors.toList());
        PrescriptionDraftVO prescriptionDraftVO = PrescriptionDraftVO.builder()
                .bussinessSn(prescriptionDraftEntity.getBussinessSn())
                .prescriptionSn(prescriptionDraftEntity.getPrescriptionSn())
                .prescriptionName(prescriptionDraftEntity.getPrescriptionName())
                .sourceUcId(prescriptionDraftEntity.getSourceUcId())
                .auditRemark(auditRecordEntities.iterator().next().getRemark())
                .build();
        PrescriptionDraftEntity.UsageDosage usageDosage = prescriptionDraftEntity.getUsageDosage();
        StringBuilder usageDosageInfo = new StringBuilder();
        if (Objects.nonNull(usageDosage)) {
            usageDosageInfo.append(usageDosage.getUsageMethod()).append("，")
                    .append(usageDosage.getCycle().intValue()).append(usageDosage.getCycleUnit()).append("，")
                    .append(usageDosage.getMedicationFrequency()).append("，")
                    .append(usageDosage.getUseQuantityStr()).append(usageDosage.getUseQuantityUnit()).append("，")
                    .append(usageDosage.getUsageTime());
        }
        prescriptionDraftVO.setUsageDosageInfo(usageDosageInfo.toString());
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(prescriptionDraftEntity.getSourceUcId());
        if (Objects.nonNull(doctorVO)) {
            prescriptionDraftVO.setDoctorId(doctorVO.getId());
            prescriptionDraftVO.setDoctorName(doctorVO.getName());
            prescriptionDraftVO.setHospitalName(doctorVO.getHospitalName());
            prescriptionDraftVO.setHeadUrl(prefixUrl + doctorVO.getHeadUrl());
        }
        List<PrescriptionDiagnosisEntity> prescriptionDiagnosisEntities = diagnosisService.queryByPrescriptionSn(prescriptionDraftEntity.getBussinessSn());
        if (CollectionUtils.isEmpty(prescriptionDiagnosisEntities)) {
            prescriptionDiagnosisEntities = diagnosisService.queryByPrescriptionSn(prescriptionDraftEntity.getPrescriptionSn());
        }
        prescriptionDraftVO.setChineseDiagnosisList(Optional.ofNullable(prescriptionDiagnosisEntities).orElse(Lists.newArrayList()).stream().filter(s -> DiagnosisConstant.CHINESE_DIAGNOSIS == s.getDiagnosisType()).map(s -> {
            PrescriptionDiagnosisVO vo = new PrescriptionDiagnosisVO();
            vo.setDiagnosisName(s.getDiagnosisName());
            vo.setDiagnosisType(s.getDiagnosisType());
            vo.setDiagnosisCode(s.getDiagnosisCode());
            return vo;
        }).collect(Collectors.toList()));
        ChinesePrescriptionInfoEntity chinesePrescriptionInfoEntity = chinesePrescriptionInfoService.queryByPrescriptionSn(prescriptionDraftEntity.getBussinessSn());
        if (Objects.isNull(chinesePrescriptionInfoEntity)) {
            chinesePrescriptionInfoEntity = chinesePrescriptionInfoService.queryByPrescriptionSn(prescriptionDraftEntity.getPrescriptionSn());
        }
        if (Objects.nonNull(chinesePrescriptionInfoEntity)) {
            prescriptionDraftVO.setPrice(BigDecimalUtil.F2Y(chinesePrescriptionInfoEntity.getPrice()));
            prescriptionDraftVO.setEfficacy(chinesePrescriptionInfoEntity.getEfficacy());
            prescriptionDraftVO.setIndications(chinesePrescriptionInfoEntity.getIndications());
            prescriptionDraftVO.setDosageType(chinesePrescriptionInfoEntity.getDosageType());
            List<String> dictValueList = iProductDictFeignClinet.getDictByType("XDF_USE_TABOO_DICT").stream().map(DictDTO::getDictValue).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(chinesePrescriptionInfoEntity.getPrescriptionTabooInfo())) {
                prescriptionDraftVO.setTaboo(chinesePrescriptionInfoEntity.getPrescriptionTabooInfo().stream().filter(s -> dictValueList.contains(s) || ObjectUtil.equals(s, "无")).collect(Collectors.toList()));
                prescriptionDraftVO.setMedicationDescription(String.join(",", chinesePrescriptionInfoEntity.getPrescriptionTabooInfo().stream().filter(s -> !dictValueList.contains(s) && ObjectUtil.notEqual(s, "无")).collect(Collectors.toList())));
            }
        }
        List<PrescriptionSkuDetailEntity> skuDetailEntityList = medicineDetailService.queryByPrescriptionSn(prescriptionDraftEntity.getBussinessSn());
        if (CollectionUtils.isEmpty(skuDetailEntityList)) {
            skuDetailEntityList = medicineDetailService.queryByPrescriptionSn(prescriptionDraftEntity.getPrescriptionSn());
        }
        List<PrescriptionSkuVO> prescriptionSkuList = skuDetailEntityList.stream().map(s -> {
            PrescriptionSkuVO prescriptionSkuVO = new PrescriptionSkuVO();
            prescriptionSkuVO.setSkuNum(s.getSkuNum());
            prescriptionSkuVO.setSkuName(s.getSkuName());
            prescriptionSkuVO.setSkuCode(s.getSkuCode());
            return prescriptionSkuVO;
        }).collect(Collectors.toList());
        prescriptionDraftVO.setPrescriptionSkuList(prescriptionSkuList);
        prescriptionDraftVO.setTotalWeight(prescriptionSkuList.stream().map(PrescriptionSkuVO::getSkuNum).reduce(BigDecimal::add).get());
        prescriptionDraftVO.setTotalKind(prescriptionSkuList.size());
        return prescriptionDraftVO;
    }

    /**
     * 失效BD工单/待办/医生待办
     *
     * @param prescriptionSn
     */
    @Override
    public void invalidWorkOrderAndBackLog(String prescriptionSn) {
        if (StrUtil.isBlank(prescriptionSn)) {
            return;
        }
        PrescriptionDraftEntity prescriptionDraftEntity = getLastByprescriptionSn(prescriptionSn);
        if (Objects.isNull(prescriptionDraftEntity)) {
            return;
        }
        //失效BD工单/待办MQ
        InvalidPrescriptionAuditMqMsg invalidPrescriptionAuditMqMsg = InvalidPrescriptionAuditMqMsg.builder()
                .invalidLog(InvalidPrescriptionAuditMqMsg.PRESCRIPTION_DELETE_INVALID_LOG)
                .prescriptionSnList(Lists.newArrayList(prescriptionSn))
                .build();
        invalidPrescriptionAuditMqMsg.setUcDoctorId(prescriptionDraftEntity.getSourceUcId());
        mqMessageHandler.sendMsg(prescriptionAuditInvalidEventTopic, prescriptionAuditInvalidEventTag, invalidPrescriptionAuditMqMsg);
        //失效医生待办MQ
        PrescriptionAuditRecordEntity auditRecord = prescriptionAuditRecordService.getByBussinessSnList(Lists.newArrayList(prescriptionDraftEntity.getBussinessSn())).stream()
                .sorted(Comparator.comparing(PrescriptionAuditRecordEntity::getId).reversed()).filter(s -> PrescriptionAuditStatusEnum.PROVINCIAL_AUDIT_PASS.getValue().equals(s.getAuditStatus())).findFirst().orElse(null);
        if (Objects.nonNull(auditRecord)) {
            BacklogMqMsg backlogMqMsg = new BacklogMqMsg()
                    .setBacklogType(BacklogTypeEnum.PRESCRIPTION_AUDIT.getValue())
                    .setBusinessType(BacklogBusinessTypeEnum.PRESCRIPTION_AUDIT.getValue())
                    .setBusinessId(auditRecord.getId())
                    .setBacklogOperation(BacklogOperationEnum.PRESCRIPTION_AUDIT_INVALID.getValue());
            mqMessageHandler.sendMsg(prescriptionAuditBDPassEventTopic, prescriptionAuditBDPassEventTag, backlogMqMsg);
        }
    }

    private void synOldPolicyToNewPolicy(SkuIncentivePolicyEntity skuIncentivePolicyEntity) {
        log.info("开始同步到新政策表中 skuIncentivePolicyEntity={}", skuIncentivePolicyEntity);
        OldPolicySynRequest oldPolicySynRequest = new OldPolicySynRequest();
        oldPolicySynRequest.setSaveOrUpdateOldPolicyInfos(Collections.singletonList(skuIncentivePolicyEntity));
        financeFeignPlus.synOldPolicy(oldPolicySynRequest);
        log.info("同步到新政策表中成功 skuIncentivePolicyEntity={}", skuIncentivePolicyEntity);
    }

}
