package com.naiterui.ehp.bs.recommend.service.prescription.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.erp.query.model.StaffVo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.common.mq.CompletePrescriptionAuditMqMsg;
import com.drstrong.health.common.mq.PrescriptionAuditNotPassMqMsg;
import com.drstrong.health.common.request.prescription.AuditPrescriptionReq;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionAuditRecordEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionDraftEntity;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionAuditRecordMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.UcUserFacadePlus;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionAuditRecordService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionDraftService;
import com.naiterui.ehp.bs.recommend.service.prescription.PrescriptionOperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author huangpeng
 * @description PrescriptionAuditRecordServiceImpl
 * @since 2024/10/9
 */
@Service
@Slf4j
public class PrescriptionAuditRecordServiceImpl extends ServiceImpl<PrescriptionAuditRecordMapper, PrescriptionAuditRecordEntity> implements IPrescriptionAuditRecordService {

    @Resource
    private IPrescriptionDraftService prescriptionDraftService;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private PrescriptionOperationLogService prescriptionOperationLogService;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Value("${recommend.prescription.audit.not.pass.event.topic}")
    private String prescriptionAuditNotPassEventTopic;

    @Value("${recommend.prescription.audit.not.pass.event.tag}")
    private String prescriptionAuditNotPassEventTag;

    @Value("${recommend.prescription.audit.bd.pass.event.topic}")
    private String prescriptionAuditBDPassEventTopic;

    @Value("${recommend.prescription.audit.bd.pass.event.tag}")
    private String prescriptionAuditBDPassEventTag;

    @Value("${recommend.prescription.audit.complete.event.topic}")
    private String prescriptionAudiCompleteEventTopic;

    @Value("${recommend.prescription.audit.complete.event.tag}")
    private String prescriptionAuditCompleteEventTag;

    @Value("${prescription.audit.bd.ucUserId:-1}")
    public Integer prescriptionAuditBdUcUserId;

    private static final String AUDIT_PRESCRIPTION_LOCK_KEY = "AUDIT_PRESCRIPTION:";

    /**
     * 协定方审核
     *
     * @param auditPrescriptionReq
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String auditPrescription(AuditPrescriptionReq auditPrescriptionReq) {
        String synOldPolicy = null;
        log.info("invoke PrescriptionAuditRecordServiceImpl.auditPrescription auditPrescriptionReq:{}", JSONObject.toJSON(auditPrescriptionReq));
        if (StrUtil.isBlank(auditPrescriptionReq.getPrescriptionSn()) && Objects.isNull(auditPrescriptionReq.getRecordId())) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "参数不能为空");
        }
        if ((StrUtil.isBlank(auditPrescriptionReq.getPrescriptionSn()) && UserUtil.getRole().equals(AccountTypeEnum.DOCTOR_ASSISTANT.getValue())) || (Objects.isNull(auditPrescriptionReq.getRecordId()) && UserUtil.getRole().equals(AccountTypeEnum.DOCTOR.getValue()))) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "参数异常");
        }
        PrescriptionAuditRecordEntity prescriptionAuditRecordEntity = null;
        PrescriptionDraftEntity draftEntity = null;
        if (StrUtil.isNotBlank(auditPrescriptionReq.getPrescriptionSn())) {
            draftEntity = prescriptionDraftService.getLastByprescriptionSn(auditPrescriptionReq.getPrescriptionSn());
            if (Objects.isNull(draftEntity)) {
                log.warn("协定方审核记录为空");
                throw new BusinessException(BaseExceptionCodes.FAILED, "协定方审核记录为空");
            }
            prescriptionAuditRecordEntity = getOne(new LambdaQueryWrapper<PrescriptionAuditRecordEntity>()
                    .eq(PrescriptionAuditRecordEntity::getBussinessSn, draftEntity.getBussinessSn())
                    .orderByDesc(PrescriptionAuditRecordEntity::getId)
                    .last("limit 1"));
        }
        if (Objects.nonNull(auditPrescriptionReq.getRecordId())) {
            prescriptionAuditRecordEntity = this.getById(auditPrescriptionReq.getRecordId());
            draftEntity = prescriptionDraftService.getByBussinessCode(prescriptionAuditRecordEntity.getBussinessSn());
        }
        if (Objects.isNull(prescriptionAuditRecordEntity) || (Objects.nonNull(auditPrescriptionReq.getRecordId()) && ObjectUtil.notEqual(PrescriptionAuditStatusEnum.PROVINCIAL_AUDIT_PASS.getValue(), prescriptionAuditRecordEntity.getAuditStatus()))
                || (StrUtil.isNotEmpty(auditPrescriptionReq.getPrescriptionSn()) && (!Lists.newArrayList(PrescriptionAuditStatusEnum.WAIT_AUDIT.getValue(), PrescriptionAuditStatusEnum.DOCTOR_AUDIT_NOT_PASS.getValue()).contains(prescriptionAuditRecordEntity.getAuditStatus())))) {
            log.warn("协定方审核记录为空或状态不符");
            throw new BusinessException(BaseExceptionCodes.FAILED, "协定方审核记录为空或状态不符");
        }
        if (ObjectUtil.equals(PrescriptionAuditStatusEnum.WAIT_AUDIT.getValue(), prescriptionAuditRecordEntity.getAuditStatus()) && !auditPrescriptionReq.getAuditPassFlag() && StrUtil.isBlank(auditPrescriptionReq.getAuditRemark())) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "不通过理由不能为空");
        }
        String lockKey = AUDIT_PRESCRIPTION_LOCK_KEY + prescriptionAuditRecordEntity.getBussinessSn();
        try {
            Boolean lockSuccess = redisTemplate.opsForValue().setIfAbsent(lockKey, prescriptionAuditRecordEntity.getBussinessSn());
            if (Objects.nonNull(lockSuccess) && !lockSuccess) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "审核中,请稍后再试");
            }
            redisTemplate.expire(lockKey, 10, TimeUnit.SECONDS);
            Integer status = PrescriptionAuditStatusEnum.WAIT_AUDIT.getValue();
            if (ObjectUtil.equals(PrescriptionAuditStatusEnum.WAIT_AUDIT.getValue(), prescriptionAuditRecordEntity.getAuditStatus()) || ObjectUtil.equals(PrescriptionAuditStatusEnum.DOCTOR_AUDIT_NOT_PASS.getValue(), prescriptionAuditRecordEntity.getAuditStatus())) {
                status = auditPrescriptionReq.getAuditPassFlag() ? PrescriptionAuditStatusEnum.PROVINCIAL_AUDIT_PASS.getValue() : PrescriptionAuditStatusEnum.PROVINCIAL_AUDIT_NOT_PASS.getValue();
            } else if (ObjectUtil.equals(PrescriptionAuditStatusEnum.PROVINCIAL_AUDIT_PASS.getValue(), prescriptionAuditRecordEntity.getAuditStatus())) {
                status = auditPrescriptionReq.getAuditPassFlag() ? PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue() : PrescriptionAuditStatusEnum.DOCTOR_AUDIT_NOT_PASS.getValue();
            }
            LocalDateTime now = LocalDateTime.now();
            Long userId = UserUtil.getUserId();
            PrescriptionAuditRecordEntity recordEntity = PrescriptionAuditRecordEntity.builder()
                    .bussinessSn(prescriptionAuditRecordEntity.getBussinessSn())
                    .auditStatus(status)
                    .remark(auditPrescriptionReq.getAuditRemark())
                    .createdAt(now)
                    .createdBy(userId)
                    .changedAt(now)
                    .changedBy(userId)
                    .build();
            this.baseMapper.insert(recordEntity);
            LambdaUpdateWrapper<PrescriptionDraftEntity> updateWrapper = new LambdaUpdateWrapper<PrescriptionDraftEntity>()
                    .eq(PrescriptionDraftEntity::getBussinessSn, prescriptionAuditRecordEntity.getBussinessSn())
                    .eq(PrescriptionDraftEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode()).set(PrescriptionDraftEntity::getAuditStatus, status);
            prescriptionDraftService.update(updateWrapper);
            if (ObjectUtil.equals(PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue(), status)) {
                //协定方审核通过 - 同步协定方数据
                String prescriptionSn = prescriptionDraftService.syncProtocolDraft(prescriptionAuditRecordEntity.getBussinessSn());
                synOldPolicy = prescriptionSn;
            } else if (ObjectUtil.equals(PrescriptionAuditStatusEnum.PROVINCIAL_AUDIT_PASS.getValue(), status)) {
                //省总审核协定方通过 - 发送生成医生待办MQ
                createPrescriptionDoctorAudit(draftEntity, recordEntity.getId(), userId);
            } else if (ObjectUtil.equals(PrescriptionAuditStatusEnum.DOCTOR_AUDIT_NOT_PASS.getValue(), status)) {
                //医生审核协定方未通过 - 发送生成BD待办MQ
                sendPrescriptionAuditNotPassMQ(recordEntity.getBussinessSn());
            }
            if (ObjectUtil.equals(PrescriptionAuditStatusEnum.PROVINCIAL_AUDIT_PASS.getValue(), status) || ObjectUtil.equals(PrescriptionAuditStatusEnum.PROVINCIAL_AUDIT_NOT_PASS.getValue(), status)) {
                //完成BD工单/待办
                completePrescriptionBDAudit(draftEntity, auditPrescriptionReq.getAuditPassFlag());
            } else if (ObjectUtil.equals(PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue(), status) || ObjectUtil.equals(PrescriptionAuditStatusEnum.DOCTOR_AUDIT_NOT_PASS.getValue(), status)) {
                //完成医生待办
                completePrescriptionDoctorAudit(prescriptionAuditRecordEntity.getBussinessSn(), draftEntity);
            }
            redisTemplate.delete(lockKey);
        } catch (BusinessException e) {
            throw new BusinessException(BaseExceptionCodes.FAILED, e.getMessage());
        } catch (Exception e) {
            log.error("协定方审核异常,auditPrescriptionReq:{}", JSON.toJSONString(auditPrescriptionReq), e);
            throw new BusinessException(BaseExceptionCodes.FAILED, "审核异常,请稍后再试");
        } finally {
            redisTemplate.delete(lockKey);
        }
        return synOldPolicy;
    }

    /**
     * 完成BD工单
     */
    private void completePrescriptionBDAudit(PrescriptionDraftEntity draftEntity, Boolean auditPassFlag) {
        CompletePrescriptionAuditMqMsg completePrescriptionAuditMqMsg = CompletePrescriptionAuditMqMsg.builder()
                .prescriptionSn(draftEntity.getPrescriptionSn())
                .completeLog(auditPassFlag ? CompletePrescriptionAuditMqMsg.AUDIT_BD_PASS_COMPLETE_LOG : CompletePrescriptionAuditMqMsg.AUDIT_NOT_PASS_COMPLETE_LOG)
                .build();
        completePrescriptionAuditMqMsg.setUcDoctorId(draftEntity.getSourceUcId());
        mqMessageHandler.sendMsg(prescriptionAudiCompleteEventTopic, prescriptionAuditCompleteEventTag, completePrescriptionAuditMqMsg);
        //操作日志
        BsUserInfoVO bsUserInfoVO = ucUserFacadePlus.selectBdByUcUserId(UserUtil.getUserId());
        prescriptionOperationLogService.asyncAddOperationLog(draftEntity.getPrescriptionSn(), Objects.nonNull(bsUserInfoVO) ? bsUserInfoVO.getUserName() : StrUtil.EMPTY, OperateLogTypeEnum.AUDIT.getCode(), JSON.toJSONString(getLastByBussinessSn(draftEntity.getBussinessSn())));
        log.info("完成BD待办成功,completePrescriptionAuditMqMsg:{}", JSONObject.toJSONString(completePrescriptionAuditMqMsg));
    }

    /**
     * 完成医生待办
     */
    private void completePrescriptionDoctorAudit(String bussinessSn, PrescriptionDraftEntity draft) {
        PrescriptionAuditRecordEntity auditRecord = this.baseMapper.selectList(new LambdaQueryWrapper<PrescriptionAuditRecordEntity>().eq(PrescriptionAuditRecordEntity::getBussinessSn, bussinessSn).eq(PrescriptionAuditRecordEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode()))
                .stream().sorted(Comparator.comparing(PrescriptionAuditRecordEntity::getId).reversed()).filter(s -> PrescriptionAuditStatusEnum.PROVINCIAL_AUDIT_PASS.getValue().equals(s.getAuditStatus())).findFirst().orElse(null);
        if (Objects.nonNull(auditRecord)) {
            BacklogMqMsg backlogMqMsg = new BacklogMqMsg()
                    .setBacklogType(BacklogTypeEnum.PRESCRIPTION_AUDIT.getValue())
                    .setBusinessType(BacklogBusinessTypeEnum.PRESCRIPTION_AUDIT.getValue())
                    .setBusinessId(auditRecord.getId())
                    .setBacklogOperation(BacklogOperationEnum.PRESCRIPTION_AUDIT_CLOSE.getValue());
            mqMessageHandler.sendMsg(prescriptionAuditBDPassEventTopic, prescriptionAuditBDPassEventTag, backlogMqMsg);
            //操作日志
            DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(draft.getSourceUcId());
            prescriptionOperationLogService.asyncAddOperationLog(draft.getPrescriptionSn(), Objects.nonNull(doctorVO) ? doctorVO.getName() : StrUtil.EMPTY, OperateLogTypeEnum.AUDIT.getCode(), JSON.toJSONString(getLastByBussinessSn(bussinessSn)));
            log.info("完成医生待办成功,backlogMqMsg:{}", JSONObject.toJSONString(backlogMqMsg));
        }
    }

    /**
     * 省总审核协定方通过 - 发送生成医生待办MQ
     *
     * @param draftEntity
     * @param recordId
     * @param userId
     */
    private void createPrescriptionDoctorAudit(PrescriptionDraftEntity draftEntity, Long recordId, Long userId) {
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(draftEntity.getSourceUcId());
        if (Objects.nonNull(doctorVO)) {
            BacklogMqMsg backlogMqMsg = new BacklogMqMsg()
                    .setOwnerId(doctorVO.getId())
                    .setUcOwnerId(draftEntity.getSourceUcId())
                    .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                    .setBacklogType(BacklogTypeEnum.PRESCRIPTION_AUDIT.getValue())
                    .setBusinessType(BacklogBusinessTypeEnum.PRESCRIPTION_AUDIT.getValue())
                    .setBacklogOperation(BacklogOperationEnum.PRESCRIPTION_AUDIT_GENERATE.getValue())
                    .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                    .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                    .setBacklogTitle(String.format(BacklogConstant.BACKLOG_TITLE_PRESCRIPTION_AUDIT, draftEntity.getPrescriptionName()))
                    .setBacklogContent(StrUtil.EMPTY)
                    .setBusinessId(recordId)
                    .setBacklogToIdentity(UserTypeEnum.DOCTOR.getValue())
                    .setBacklogToUserId(draftEntity.getSourceUcId())
                    .setRemark(StrUtil.EMPTY)
                    .setExpiredTime(DateUtils.addYears(new Date(), 1))
                    .setRemindTime(DateUtils.addDays(new Date(), 1))
                    .setCreatedByIdentity(UserTypeEnum.DOCTOR_ASSISTANT.getValue())
                    .setCreatedBy(userId)
                    .setChangedBy(userId);
            mqMessageHandler.sendMsg(prescriptionAuditBDPassEventTopic, prescriptionAuditBDPassEventTag, backlogMqMsg);
            log.info("生成医生待办成功,backlogMqMsg:{}", JSONObject.toJSONString(backlogMqMsg));
        }
    }

    /**
     * 医生审核协定方未通过 - 发送生成BD待办MQ
     *
     * @param bussinessSn
     */
    private void sendPrescriptionAuditNotPassMQ(String bussinessSn) {
        PrescriptionDraftEntity prescriptionDraftEntity = prescriptionDraftService.getByBussinessCode(bussinessSn);
        if (Objects.isNull(prescriptionDraftEntity)) {
            return;
        }
        StaffVo staffVo = prescriptionDraftService.checkSystemAlarm(prescriptionDraftEntity);
        if (Objects.nonNull(staffVo)) {
            SimpleUcUserVO simpleUcUserVO = ucUserFacadePlus.getSimpleUcUserInfoByEprId(staffVo.getStaffSn());
            if (Objects.nonNull(simpleUcUserVO)) {
                PrescriptionAuditNotPassMqMsg prescriptionAuditNotPassMqMsg = PrescriptionAuditNotPassMqMsg.builder()
                        .bussinessSn(prescriptionDraftEntity.getBussinessSn())
                        .prescriptionSn(prescriptionDraftEntity.getPrescriptionSn())
                        .prescriptionName(prescriptionDraftEntity.getPrescriptionName())
                        .bdUcUserId(simpleUcUserVO.getId())
                        .build();
                prescriptionAuditNotPassMqMsg.setUcDoctorId(prescriptionDraftEntity.getSourceUcId());
                mqMessageHandler.sendMsg(prescriptionAuditNotPassEventTopic, prescriptionAuditNotPassEventTag, prescriptionAuditNotPassMqMsg);
                log.info("生成协定方医生审核不通过工单成功,prescriptionAuditNotPassMqMsg:{}", JSONObject.toJSONString(prescriptionAuditNotPassMqMsg));
            }
        } else if (prescriptionAuditBdUcUserId != -1) {
            PrescriptionAuditNotPassMqMsg prescriptionAuditNotPassMqMsg = PrescriptionAuditNotPassMqMsg.builder()
                    .bussinessSn(prescriptionDraftEntity.getBussinessSn())
                    .prescriptionSn(prescriptionDraftEntity.getPrescriptionSn())
                    .prescriptionName(prescriptionDraftEntity.getPrescriptionName())
                    .bdUcUserId(Long.valueOf(prescriptionAuditBdUcUserId))
                    .build();
            prescriptionAuditNotPassMqMsg.setUcDoctorId(prescriptionDraftEntity.getSourceUcId());
            mqMessageHandler.sendMsg(prescriptionAuditNotPassEventTopic, prescriptionAuditNotPassEventTag, prescriptionAuditNotPassMqMsg);
        }
    }

    @Override
    public List<PrescriptionAuditRecordEntity> getByBussinessSnList(List<String> bussinessSnList) {
        if (CollectionUtil.isEmpty(bussinessSnList)) {
            return Lists.newArrayList();
        }
        return this.baseMapper.selectList(new LambdaQueryWrapper<PrescriptionAuditRecordEntity>()
                .in(PrescriptionAuditRecordEntity::getBussinessSn, bussinessSnList)
                .eq(PrescriptionAuditRecordEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode()));
    }

    @Override
    public PrescriptionAuditRecordEntity getLastByBussinessSn(String bussinessSn) {
        if (StrUtil.isBlank(bussinessSn)) {
            return null;
        }
        return this.baseMapper.selectOne(new LambdaQueryWrapper<PrescriptionAuditRecordEntity>()
                .eq(PrescriptionAuditRecordEntity::getBussinessSn, bussinessSn)
                .eq(PrescriptionAuditRecordEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .orderByDesc(PrescriptionAuditRecordEntity::getId)
                .last("limit 1"));
    }

}
