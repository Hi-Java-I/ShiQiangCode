package com.naiterui.ehp.bs.recommend.service.facade.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.request.prescription.PrescriptionInstanceRequest;
import com.drstrong.health.common.response.prescription.ParentPreInstanceRelationResponse;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.order.model.old.prescription.request.QueryRecommendDetailRequest;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.recommend.vo.RecommendIdAndSnVO;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.mq.service.RecommendMqService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomService;
import com.naiterui.ehp.bs.recommend.service.IHealthPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.facade.PrescriptionInstanceRelationFacade;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2024/9/3 11:25
 */
@Slf4j
@Service
public class PrescriptionInstanceRelationFacadeImpl implements PrescriptionInstanceRelationFacade {

    @Resource
    IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    IDrMedicationRecomService drMedicationRecomService;

    @Resource
    IHealthPrescriptionService healthPrescriptionService;

    @Resource
    PrescriptionInstanceRelationMapper instanceRelationMapper;

    @Resource
    private RecommendMqService recommendMqService;

    /**
     * 根据父处方编号，查询处方实例
     *
     * @param parentInstanceSnList
     * @author liuqiuyi
     * @date 2024/9/3 11:25
     */
    @Override
    public List<PrescriptionInstanceRelationResponse> listByParentSn(Set<String> parentInstanceSnList) {
        log.info("根据父处方编号查询处方实例关联表，参数为：{}", JSONUtil.toJsonStr(parentInstanceSnList));
        List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = prescriptionInstanceRelationService.listByParentSn(parentInstanceSnList);
        return BeanUtil.copyToList(prescriptionInstanceRelationList, PrescriptionInstanceRelationResponse.class);
    }

    /**
     * 根据处方编号，查询处方实例信息
     *
     * @param instanceSnList
     * @author liuqiuyi
     * @date 2024/9/19 15:27
     */
    @Override
    public List<PrescriptionInstanceRelationResponse> listByInstanceSnList(Set<String> instanceSnList) {
        log.info("根据处方编号查询处方实例关联表，参数为：{}", JSONUtil.toJsonStr(instanceSnList));
        List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = prescriptionInstanceRelationService.queryByInstanceSns(Lists.newArrayList(instanceSnList));
        return BeanUtil.copyToList(prescriptionInstanceRelationList, PrescriptionInstanceRelationResponse.class);
    }

    @Override
    public List<RecommendIdAndSnVO> queryRecommendIdAndSn(QueryRecommendDetailRequest queryRecommendDetailRequest) {
        log.info("查询处方id和编号的参数为：{}", JSONUtil.toJsonStr(queryRecommendDetailRequest));
        List<RecommendIdAndSnVO> recommendIdAndSnVOList = Lists.newArrayList();
        // 1.查询中西药处方
        List<MedicationRecom> medicationRecomInfos = drMedicationRecomService.getMedicationRecomInfos(Lists.newArrayList(queryRecommendDetailRequest.getPrescriptionIds()));
        List<MedicationRecom> onlinePresInfoBySerialNumberList = drMedicationRecomService.getOnlinePresInfoBySerialNumberList(queryRecommendDetailRequest.getSerialNumbers());
        medicationRecomInfos.addAll(onlinePresInfoBySerialNumberList);
        medicationRecomInfos.forEach(medicationRecom -> {
            RecommendIdAndSnVO recommendIdAndSnVO = RecommendIdAndSnVO.builder()
                    .recommendId(medicationRecom.getId())
                    .serialNumber(medicationRecom.getSerialNumber())
                    .recommendType(medicationRecom.getRecomType())
                    .build();
            recommendIdAndSnVOList.add(recommendIdAndSnVO);
        });
        // 2.查询健康辅助方
        List<DrHealthPrescription> healthPrescriptionList = healthPrescriptionService.queryBySnOrIds(queryRecommendDetailRequest.getHealthPrescriptionIds(), queryRecommendDetailRequest.getHealthSerialNumbers());
        healthPrescriptionList.forEach(healthPrescription -> {
            RecommendIdAndSnVO recommendIdAndSnVO = RecommendIdAndSnVO.builder()
                    .recommendId(healthPrescription.getId())
                    .serialNumber(healthPrescription.getSerialNumber())
                    .recommendType(MedicationRecom.RECOM_TYPE_HEALTH)
                    .build();
            recommendIdAndSnVOList.add(recommendIdAndSnVO);
        });
        return recommendIdAndSnVOList;
    }

    @Override
    public List<ParentPreInstanceRelationResponse> queryParentPrescriptionInstance(PrescriptionInstanceRequest request) {
        return instanceRelationMapper.queryParentPrescriptionInstance(request);
    }

    @Override
    public List<String> queryParentSnByinstanceIdList(List<Long> instanceIdList) {
        if (CollectionUtil.isEmpty(instanceIdList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .in(PrescriptionInstanceRelation::getInstanceId, instanceIdList)
                .eq(PrescriptionInstanceRelation::getInstanceType,MedicationRecom.RECOM_TYPE_HEALTH);
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = instanceRelationMapper.selectList(queryWrapper);
        if (CollectionUtil.isEmpty(prescriptionInstanceRelations)) {
            return Lists.newArrayList();
        }
        return prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getParentSn).collect(Collectors.toList());
    }

    @Override
    public void closeFollowupByInstanceSnList(Set<String> instanceSnList) {
        if (CollUtil.isEmpty(instanceSnList)) {
            return;
        }
        List<PrescriptionInstanceRelation> relationList = prescriptionInstanceRelationService.queryByInstanceSns(Lists.newArrayList(instanceSnList));
        recommendMqService.closeFollowup(relationList);
    }
}
