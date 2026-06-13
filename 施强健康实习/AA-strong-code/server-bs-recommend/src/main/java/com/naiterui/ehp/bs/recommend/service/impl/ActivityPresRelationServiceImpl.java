package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.vo.prescription.PresActivityRelationInfoBO;
import com.naiterui.ehp.bs.recommend.bean.ActivityPresRelation;
import com.naiterui.ehp.bs.recommend.mapper.ActivityPresRelationMapper;
import com.naiterui.ehp.bs.recommend.service.IActivityPresRelationService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 活动处方关联表 服务实现类
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-22
 */
@Service
public class ActivityPresRelationServiceImpl extends ServiceImpl<ActivityPresRelationMapper
        , ActivityPresRelation> implements IActivityPresRelationService {

    @Override
    public Map<Long, Integer> getPresIfExistActivity(List<Long> prescriptionIds, Integer prescriptionType) {
        List<ActivityPresRelation> activityPresRelations = this.baseMapper.selectList(
                Wrappers.<ActivityPresRelation>lambdaQuery()
                        .in(ActivityPresRelation::getPrescriptionId, prescriptionIds)
                        .eq(ActivityPresRelation::getPrescriptionType, prescriptionType)
                        .eq(ActivityPresRelation::getActivityFlag, 1)
        );
        List<Long> activityPresIds = activityPresRelations.stream().map(ActivityPresRelation::getPrescriptionId).collect(Collectors.toList());
        Map<Long, Integer> result = new HashMap<>();
        prescriptionIds.forEach(id -> {
            if (activityPresIds.contains(id)) {
                result.put(id, PrescriptionConstant.PRES_ACTIVITY_EXIST);
            } else {
                result.put(id, PrescriptionConstant.PRES_ACTIVITY_NOT_EXIST);
            }
        });
        return result;
    }

    @Override
    public List<PresActivityRelationInfoBO> getActivityRelationBySerialNumbers(List<String> serialNumbers) {
        List<PresActivityRelationInfoBO> list = new ArrayList<>();
        if (CollectionUtils.isEmpty(serialNumbers)) {
            log.error("getActivityRelationBySerialNumbers: 处方笺编号列表为空");
            return list;
        }
        List<ActivityPresRelation> relations = this.list(Wrappers.<ActivityPresRelation>lambdaQuery()
                .in(ActivityPresRelation::getSerialNumber, serialNumbers));
        for (ActivityPresRelation relation : relations) {
            PresActivityRelationInfoBO infoBO = BeanMapper.map(relation, PresActivityRelationInfoBO.class);
            list.add(infoBO);
        }
        return list;
    }

    @Override
    public Map<String, Integer> getPresNoteIfExistActivity(List<String> serials) {
        List<ActivityPresRelation> activityPresRelations = this.baseMapper.selectList(
                Wrappers.<ActivityPresRelation>lambdaQuery()
                        .in(ActivityPresRelation::getSerialNumber, serials)
                        .eq(ActivityPresRelation::getActivityFlag, 1)
        );
        List<String> activityPresIds = activityPresRelations.stream().map(ActivityPresRelation::getSerialNumber).collect(Collectors.toList());
        Map<String, Integer> result = new HashMap<>();
        serials.forEach(id -> {
            if (activityPresIds.contains(id)) {
                result.put(id, PrescriptionConstant.PRES_ACTIVITY_EXIST);
            } else {
                result.put(id, PrescriptionConstant.PRES_ACTIVITY_NOT_EXIST);
            }
        });
        return result;
    }

    @Override
    public Boolean checkPreIsActivity(Long presId, int presType) {
        List<ActivityPresRelation> list = this.baseMapper.selectList(
                Wrappers.<ActivityPresRelation>lambdaQuery()
                        .in(ActivityPresRelation::getPrescriptionId, presId)
                        .eq(ActivityPresRelation::getPrescriptionType, presType)
                        .eq(ActivityPresRelation::getActivityFlag, 1)
        );
        return CollUtil.isNotEmpty(list);
    }

    @Override
    public ActivityPresRelation getRelationByPresIdAndType(Long presId, int presType) {
        return this.getOne(Wrappers.<ActivityPresRelation>lambdaQuery()
                .eq(ActivityPresRelation::getPrescriptionId, presId)
                .eq(ActivityPresRelation::getPrescriptionType, presType));
    }
}
