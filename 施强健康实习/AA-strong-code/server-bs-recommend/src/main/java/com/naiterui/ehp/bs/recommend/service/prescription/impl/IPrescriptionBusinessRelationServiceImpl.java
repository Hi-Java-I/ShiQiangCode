package com.naiterui.ehp.bs.recommend.service.prescription.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import com.drstrong.health.common.request.prescription.PrescriptionBusinessRelationRequest;
import com.drstrong.health.common.response.prescription.PrescriptionBusinessRelationResponse;
import com.drstrong.health.common.response.prescription.PrescriptionJumpDetailsResponse;
import com.drstrong.health.common.vo.prescription.PrescriptionSkuVO;
import com.drstrong.health.common.vo.prescription.UsageDosageVO;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionBusinessRelation;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bo.RelationPrescriptionBO;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionBusinessRelationMapper;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionBusinessRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 处方业务关联表 服务实现类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-12-15
 */
@Service
@Slf4j
public class IPrescriptionBusinessRelationServiceImpl extends ServiceImpl<PrescriptionBusinessRelationMapper, PrescriptionBusinessRelation> implements IPrescriptionBusinessRelationService {

    @Resource
    private IPrescriptionService prescriptionService;

    @Override
    public List<PrescriptionBusinessRelation> getPrescriptionBusinessRelationList(Integer businessType, Set<String> businessCodeList) {
        return baseMapper.getPrescriptionBusinessRelationList(businessType,businessCodeList);
    }
    @Override
    public List<PrescriptionJumpDetailsResponse> getPrescriptionJumpDetails(List<Long> instanceIds){
        return baseMapper.getPrescriptionJumpDetails(instanceIds);
    }


    @Override
    public void saveList(List<PrescriptionBusinessRelationRequest> relationRequests) {
        if (checkRequest(relationRequests)) return;
        if (CollectionUtils.isEmpty(relationRequests)) return;
        // 保存数据
        baseMapper.batchInsert(relationRequests);
        log.info("save PrescriptionBusinessRelationRequest success :{}", relationRequests);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateByBusinessCode(List<PrescriptionBusinessRelationRequest> relationRequests) {
        if (checkRequest(relationRequests)) return;
        // 通过关联ID删除原有数据
        LambdaUpdateWrapper<PrescriptionBusinessRelation> updateWrapper = new LambdaUpdateWrapper<PrescriptionBusinessRelation>();
        updateWrapper
                .set(PrescriptionBusinessRelation::getDelFlag, 1)
//                .eq(PrescriptionBusinessRelation::getBusinessType, relationRequests.get(0).getBusinessType())
//                .eq(PrescriptionBusinessRelation::getRelationBusinessType, relationRequests.get(0).getRelationBusinessType())
                .in(PrescriptionBusinessRelation::getBusinessCode, relationRequests.stream().map(PrescriptionBusinessRelationRequest::getBusinessCode).collect(Collectors.toList()));
        update(updateWrapper);
        // 保存数据
        baseMapper.batchInsert(relationRequests);
        log.info("save PrescriptionBusinessRelationRequest success :{}", relationRequests);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByBusinessCode(String businessCode) {
        Assert.isTrue(StringUtils.isNotBlank(businessCode));
        // 通过关联ID删除原有数据
        LambdaUpdateWrapper<PrescriptionBusinessRelation> updateWrapper = new LambdaUpdateWrapper<PrescriptionBusinessRelation>();
        updateWrapper
                .set(PrescriptionBusinessRelation::getDelFlag, 1)
                .in(PrescriptionBusinessRelation::getBusinessCode, businessCode);
        update(updateWrapper);
        log.info("deleteByBusinessCode success :{}", businessCode);
    }

    private static boolean checkRequest(List<PrescriptionBusinessRelationRequest> relationRequests) {
        if (Objects.isNull(relationRequests)) {
            return true;
        }
        // 参数校验
        for (PrescriptionBusinessRelationRequest relationRequest : relationRequests) {
            Assert.isTrue(Objects.nonNull(relationRequest.getBusinessCode()));
            Assert.isTrue(Objects.nonNull(relationRequest.getBusinessType()));
            Assert.isTrue(Objects.nonNull(relationRequest.getRelationBusinessType()));
            Assert.isTrue(Objects.nonNull(relationRequest.getRelationBusinessCode()));
            Assert.isTrue(Objects.nonNull(relationRequest.getRelationNum()));
        }
        return false;
    }

    /**
     * 获取处方关联推荐药品
     *
     * @param relationRequest 包含潜在查询条件的请求对象。字段为 null 的不会被包含在查询条件中。
     * @return
     */
    @Override
    public List<PrescriptionBusinessRelationResponse> selectByPrescriptionBusinessRelationRequest(PrescriptionBusinessRelationRequest relationRequest) {
        LambdaQueryWrapper<PrescriptionBusinessRelation> queryWrapper = new LambdaQueryWrapper<PrescriptionBusinessRelation>()
                .eq(Objects.nonNull(relationRequest.getBusinessType()), PrescriptionBusinessRelation::getBusinessType, relationRequest.getBusinessType())
                .eq(Objects.nonNull(relationRequest.getBusinessCode()), PrescriptionBusinessRelation::getBusinessCode, relationRequest.getBusinessCode())
                .eq(Objects.nonNull(relationRequest.getRelationBusinessType()), PrescriptionBusinessRelation::getRelationBusinessType, relationRequest.getRelationBusinessType())
                .eq(Objects.nonNull(relationRequest.getRelationBusinessCode()), PrescriptionBusinessRelation::getRelationBusinessCode, relationRequest.getRelationBusinessCode())
                .eq(Objects.nonNull(relationRequest.getRelationNum()), PrescriptionBusinessRelation::getRelationNum, relationRequest.getRelationNum())
                .in(Objects.nonNull(relationRequest.getRelationBusinessCodeSet()), PrescriptionBusinessRelation::getRelationBusinessCode, relationRequest.getRelationBusinessCodeSet())
                .in(Objects.nonNull(relationRequest.getBusinessCodeSet()), PrescriptionBusinessRelation::getBusinessCode, relationRequest.getBusinessCodeSet())
                .eq(PrescriptionBusinessRelation::getDelFlag, DelFlagEnum.NO.getValue());
        List<PrescriptionBusinessRelation> prescriptionBusinessRelationList = this.list(queryWrapper);
        List<PrescriptionBusinessRelationResponse> responseList = prescriptionBusinessRelationList.stream().map(this::toResponse).collect(Collectors.toList());
        setPrescriptionInfo(responseList);
        return responseList;
    }

    @Override
    public List<RelationPrescriptionBO> queryRecommendPrescriptionRelationPrescription(String prescriptionSn) {
        if (StrUtil.isEmpty(prescriptionSn)) {
            return Collections.emptyList();
        }
        List<RelationPrescriptionBO> prescriptionList = this.baseMapper.queryRelationPrescription(prescriptionSn);
        if (CollUtil.isEmpty(prescriptionList)) {
            return Collections.emptyList();
        }
        for (RelationPrescriptionBO prescriptionBO : prescriptionList) {
            List<PrescriptionSkuVO> prescriptionSkuVO = prescriptionService.getPrescriptionSkuVO(prescriptionBO.getPrescriptionSn());
            prescriptionBO.setPrescriptionSkuList(prescriptionSkuVO);
        }
        return prescriptionList;
    }

    @Override
    public Integer queryRecommendPrescriptionRelationCount(String prescriptionSn, Integer relationBusinessType) {
        LambdaQueryWrapper<PrescriptionBusinessRelation> queryWrapper = new LambdaQueryWrapper<PrescriptionBusinessRelation>();
        queryWrapper.eq(PrescriptionBusinessRelation::getBusinessType, PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())
                .eq(PrescriptionBusinessRelation::getBusinessCode, prescriptionSn)
                .eq(PrescriptionBusinessRelation::getRelationBusinessType, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())
                .eq(PrescriptionBusinessRelation::getDelFlag, DelFlagEnum.NO.getValue());
        return this.count(queryWrapper);
    }

    @Override
    public boolean removeByPrescriptionSn(String prescriptionSn) {
        return this.update(Wrappers.<PrescriptionBusinessRelation>lambdaUpdate()
                .set(PrescriptionBusinessRelation::getDelFlag, 1)
                .eq(PrescriptionBusinessRelation::getBusinessCode, prescriptionSn)
                .eq(PrescriptionBusinessRelation::getBusinessType, PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())
                .eq(PrescriptionBusinessRelation::getRelationBusinessType, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue()));
    }

    @Override
    public void logicRemoveByPrescriptionSn(String prescriptionSn, Date now, Long ucDoctorId) {
        this.update(Wrappers.<PrescriptionBusinessRelation>lambdaUpdate()
                .set(PrescriptionBusinessRelation::getDelFlag, 1)
                .set(PrescriptionBusinessRelation::getChangedAt, now)
                .set(PrescriptionBusinessRelation::getChangedBy, ucDoctorId)
                .eq(PrescriptionBusinessRelation::getBusinessCode, prescriptionSn)
                .eq(PrescriptionBusinessRelation::getBusinessType, PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())
                .eq(PrescriptionBusinessRelation::getRelationBusinessType, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue()));
    }

    @Override
    public List<PrescriptionBusinessRelation> getByPrescriptionSn(String prescriptionSn) {
        return this.list(Wrappers.<PrescriptionBusinessRelation>lambdaQuery()
                .eq(PrescriptionBusinessRelation::getDelFlag, 0)
                .eq(PrescriptionBusinessRelation::getBusinessType, PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())
                .eq(PrescriptionBusinessRelation::getRelationBusinessType, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())
                .eq(PrescriptionBusinessRelation::getBusinessCode, prescriptionSn));
    }

    @Override
    public List<PrescriptionBusinessRelation> getByPrescriptionSns(Collection<String> prescriptionSns) {
        return this.list(Wrappers.<PrescriptionBusinessRelation>lambdaQuery()
                .eq(PrescriptionBusinessRelation::getDelFlag, 0)
                .eq(PrescriptionBusinessRelation::getBusinessType, PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())
                .eq(PrescriptionBusinessRelation::getRelationBusinessType, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())
                .in(PrescriptionBusinessRelation::getBusinessCode, prescriptionSns));
    }

    @Override
    public List<PrescriptionBusinessRelation> listByPrescriptionSnList(List<String> prescriptionSnList) {
        return this.list(Wrappers.<PrescriptionBusinessRelation>lambdaQuery()
                .in(PrescriptionBusinessRelation::getBusinessCode, prescriptionSnList)
                .eq(PrescriptionBusinessRelation::getBusinessType, PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())
                .eq(PrescriptionBusinessRelation::getRelationBusinessType, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())
                .eq(PrescriptionBusinessRelation::getDelFlag, 0));
    }

    @Override
    public void delByBusinessCodesAndRelationBusinessTypes(List<String> businessCodes, List<Integer> relationBusinessTypes) {
        LambdaUpdateWrapper<PrescriptionBusinessRelation> updateWrapper = new LambdaUpdateWrapper<PrescriptionBusinessRelation>();
        updateWrapper.set(PrescriptionBusinessRelation::getDelFlag, 1)
                .eq(PrescriptionBusinessRelation::getBusinessType, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())
                .in(PrescriptionBusinessRelation::getBusinessCode, businessCodes)
                .in(PrescriptionBusinessRelation::getRelationBusinessType, relationBusinessTypes)
                .eq(PrescriptionBusinessRelation::getDelFlag, DelFlagEnum.NO.getValue());
        update(updateWrapper);
        log.info("delByBusinessCodeAndRelationBusinessTypes businessCodes:{}, relationBusinessTypes:{}", businessCodes, relationBusinessTypes);
    }

    private void setPrescriptionInfo(List<PrescriptionBusinessRelationResponse> responseList) {
        if (CollectionUtils.isEmpty(responseList)) return;
        List<PrescriptionEntity> prescriptionEntities = prescriptionService.selectBySnList(
                responseList.stream()
                        .map(PrescriptionBusinessRelationResponse::getRelationBusinessCode).collect(Collectors.toList())
        );
        Map<String, PrescriptionEntity> prescriptionEntityMap = prescriptionEntities.stream().collect(Collectors.toMap(PrescriptionEntity::getPrescriptionSn, i -> i, (k1, k2) -> k1));
        for (PrescriptionBusinessRelationResponse response : responseList) {
            PrescriptionEntity prescriptionEntity = prescriptionEntityMap.get(response.getRelationBusinessCode());
            if (Objects.isNull(prescriptionEntity)) continue;
            response.setPrescriptionName(prescriptionEntity.getPrescriptionName());
            UsageDosageVO usageDosageVO = BeanUtil.toBean(prescriptionEntity.getUsageDosage(), UsageDosageVO.class);
            response.setUsageDosage(usageDosageVO);
            response.setUsageDosageStr(formatUsageDosage(usageDosageVO, response));
        }
    }


    /**
     * 生成用法用量文案+用药周期文案
     *
     * @param dosageVO 用法用量详情
     * @return 用法用量文案+用药周期文案
     */
    public static String formatUsageDosage(UsageDosageVO dosageVO, PrescriptionBusinessRelationResponse response) {
        if (dosageVO == null) {
            return "";
        }

        String usageMethod = dosageVO.getUsageMethod() != null ? dosageVO.getUsageMethod() : "N/A";
        String medicationFrequency = dosageVO.getMedicationFrequency() != null ? dosageVO.getMedicationFrequency() : "N/A";
        String useQuantity = dosageVO.getUseQuantity() != null ? NumberUtil.toStr(dosageVO.getUseQuantity()) : "N/A";
        String useQuantityUnit = dosageVO.getUseQuantityUnit() != null ? dosageVO.getUseQuantityUnit() : "";
        String usageTime = dosageVO.getUsageTime() != null ? dosageVO.getUsageTime() : "N/A";
        String cycle = dosageVO.getCycle() != null ? NumberUtil.toStr(dosageVO.getCycle() * response.getRelationNum()) : "N/A";
        String cycleUnit = dosageVO.getCycleUnit() != null ? dosageVO.getCycleUnit() : "N/A";
        return String.format("%s；%s,每次%s%s；%s;疗程:%s%s", usageMethod, medicationFrequency, useQuantity, useQuantityUnit, usageTime, cycle, cycleUnit);
    }

    private PrescriptionBusinessRelationResponse toResponse(PrescriptionBusinessRelation relation) {
        PrescriptionBusinessRelationResponse response = new PrescriptionBusinessRelationResponse();
        response.setBusinessType(relation.getBusinessType());
        response.setBusinessCode(relation.getBusinessCode());
        response.setRelationBusinessType(relation.getRelationBusinessType());
        response.setRelationBusinessCode(relation.getRelationBusinessCode());
        response.setRelationNum(relation.getRelationNum());
        response.setPrescriptionSn(relation.getBusinessCode());
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delByIds(List<Long> prescriptionRelationIds) {
        LambdaUpdateWrapper<PrescriptionBusinessRelation> updateWrapper = new LambdaUpdateWrapper<PrescriptionBusinessRelation>();
        updateWrapper.set(PrescriptionBusinessRelation::getDelFlag, DelFlagEnum.YES.getValue())
                .in(PrescriptionBusinessRelation::getId, prescriptionRelationIds)
                .eq(PrescriptionBusinessRelation::getDelFlag, DelFlagEnum.NO.getValue());
        update(updateWrapper);
        log.info("delByBusinessCodeAndRelationBusinessTypes prescriptionRelationIds:{}", prescriptionRelationIds);
    }
}
