package com.naiterui.ehp.bs.recommend.service.prescription.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.OperateLogTypeEnum;
import com.drstrong.health.common.enums.PrescriptionAuditStatusEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.prescription.PrescriptionOperationLogRequest;
import com.drstrong.health.common.vo.prescription.PrescriptionOperationLogVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionAuditRecordEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionOperationLogEntity;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionOperationLogMapper;
import com.naiterui.ehp.bs.recommend.service.prescription.PrescriptionOperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description PrescriptionOperationLogServiceImpl
 * @since 2024/10/12
 */
@Slf4j
@Service
public class PrescriptionOperationLogServiceImpl extends ServiceImpl<PrescriptionOperationLogMapper, PrescriptionOperationLogEntity> implements PrescriptionOperationLogService {

    /**
     * 操作日志入库
     *
     * @param businessId
     * @param username
     * @param operateType
     * @param operateAction
     */
    @Override
    public void asyncAddOperationLog(String businessId, String username, Integer operateType, String operateAction) {
        log.info("开始存储协定方操作日志, businessId:{}", businessId);
        PrescriptionOperationLogEntity prescriptionOperationLog = PrescriptionOperationLogEntity.builder()
                .businessId(businessId)
                .businessType(2)
                .operateType(operateType)
                .operateContent(OperateLogTypeEnum.DELETE.getCode() == operateType ? StrUtil.EMPTY : operateAction)
                .createdAt(new Date())
                .createdBy(username)
                .build();
        this.baseMapper.insert(prescriptionOperationLog);
    }

    /**
     * 协定方操作日志列表
     *
     * @param prescriptionOperationLogRequest
     * @return
     */
    @Override
    public PageResult<PrescriptionOperationLogVO> operationLogList(PrescriptionOperationLogRequest prescriptionOperationLogRequest) {
        Page<PrescriptionOperationLogEntity> page = baseMapper.selectPage(new Page<>(prescriptionOperationLogRequest.getCurrent(), prescriptionOperationLogRequest.getPages()),
                Wrappers.<PrescriptionOperationLogEntity>lambdaQuery()
                        .eq(PrescriptionOperationLogEntity::getBusinessId, prescriptionOperationLogRequest.getBusinessId())
                        .eq(ObjectUtil.isNotEmpty(prescriptionOperationLogRequest.getBusinessType()), PrescriptionOperationLogEntity::getBusinessType, prescriptionOperationLogRequest.getBusinessType())
                        .orderByDesc(PrescriptionOperationLogEntity::getCreatedAt));
        List<PrescriptionOperationLogEntity> auditLogInfoList = page.getRecords().stream().filter(s -> OperateLogTypeEnum.AUDIT.getCode() == s.getOperateType()).collect(Collectors.toList());
        Map<Long, String> operateTypeStrMap = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(auditLogInfoList)) {
            for (PrescriptionOperationLogEntity prescriptionOperationLogEntity : auditLogInfoList) {
                PrescriptionAuditRecordEntity prescriptionAuditRecordEntity = JSON.parseObject(prescriptionOperationLogEntity.getOperateContent(), PrescriptionAuditRecordEntity.class);
                Integer auditStatus = prescriptionAuditRecordEntity.getAuditStatus();
                if (ObjectUtil.equals(auditStatus, PrescriptionAuditStatusEnum.PROVINCIAL_AUDIT_PASS.getValue())) {
                    operateTypeStrMap.put(prescriptionOperationLogEntity.getId(), "省总审核");
                    prescriptionOperationLogEntity.setOperateAction("审核通过");
                } else if (ObjectUtil.equals(auditStatus, PrescriptionAuditStatusEnum.PROVINCIAL_AUDIT_NOT_PASS.getValue())) {
                    operateTypeStrMap.put(prescriptionOperationLogEntity.getId(), "审核不通过");
                    prescriptionOperationLogEntity.setOperateAction("省总审核不通过:" + prescriptionAuditRecordEntity.getRemark());
                } else if (ObjectUtil.equals(auditStatus, PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue())) {
                    operateTypeStrMap.put(prescriptionOperationLogEntity.getId(), "医生审核");
                    prescriptionOperationLogEntity.setOperateAction("审核通过");
                } else if (ObjectUtil.equals(auditStatus, PrescriptionAuditStatusEnum.DOCTOR_AUDIT_NOT_PASS.getValue())) {
                    operateTypeStrMap.put(prescriptionOperationLogEntity.getId(), "审核不通过");
                    prescriptionOperationLogEntity.setOperateAction("医生审核不通过:" + prescriptionAuditRecordEntity.getRemark());
                }
            }
        }
        List<PrescriptionOperationLogVO> operationLogListVOS = page.getRecords().stream().map(o -> BeanUtil.toBean(o, PrescriptionOperationLogVO.class)).collect(Collectors.toList());
        for (PrescriptionOperationLogVO operationLogListVO : operationLogListVOS) {
            operationLogListVO.setOperateTypeStr(operateTypeStrMap.getOrDefault(operationLogListVO.getId(), OperateLogTypeEnum.getMsgByCode(operationLogListVO.getOperateType())));
        }
        return new PageResult<>(operationLogListVOS, (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
    }

    /**
     * 协定方操作日志详情
     *
     * @param operationId
     * @return
     */
    @Override
    public PrescriptionVO operationLog(Long operationId) {
        PrescriptionOperationLogEntity prescriptionOperationLogEntity = this.baseMapper.selectById(operationId);
        if (Objects.isNull(prescriptionOperationLogEntity)) {
            return null;
        }
        if (prescriptionOperationLogEntity.getOperateType() == OperateLogTypeEnum.INSERT.getCode() || prescriptionOperationLogEntity.getOperateType() == OperateLogTypeEnum.UPDATE.getCode()) {
            return JSON.parseObject(prescriptionOperationLogEntity.getOperateContent(), PrescriptionVO.class);
        }
        return null;
    }

}
