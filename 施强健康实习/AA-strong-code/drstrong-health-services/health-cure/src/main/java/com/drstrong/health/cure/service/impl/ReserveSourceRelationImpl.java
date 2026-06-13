package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.response.cure.ReserveSourceRelationResponse;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.cure.entity.ReserveSourceRelation;
import com.drstrong.health.cure.mapper.ReserveSourceRelationMapper;
import com.drstrong.health.cure.service.IReserveSourceRelationService;
import com.drstrong.health.cure.vo.reserve.ReserveSourceRelationVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReserveSourceRelationImpl extends ServiceImpl<ReserveSourceRelationMapper, ReserveSourceRelation> implements IReserveSourceRelationService {


    @Override
    public List<ReserveSourceRelation> getByBusinessSource(List<String> businessSourceIds, Integer businessSourceType) {
        if (CollectionUtil.isNotEmpty(businessSourceIds)) {
            // 移除 0
            businessSourceIds.remove("0");
        }
        if (CollectionUtil.isEmpty(businessSourceIds)) {
            log.error("businessId不能为空或0");
            return new ArrayList<>();
        }

        return this.list(Wrappers.<ReserveSourceRelation>lambdaQuery()
                .in(ReserveSourceRelation::getBusinessId, businessSourceIds)
                .eq(businessSourceType != null, ReserveSourceRelation::getBusinessType, businessSourceType)
                .orderByDesc(ReserveSourceRelation::getId));

    }

    @Override
    public ReserveSourceRelation getByBusinessSourceId(String businessSourceId, Integer businessSourceType) {
        return this.getOne(Wrappers.<ReserveSourceRelation>lambdaQuery()
                .eq(ReserveSourceRelation::getBusinessId, businessSourceId)
                .eq(ReserveSourceRelation::getBusinessType, businessSourceType)
                .eq(ReserveSourceRelation::getDeleteFlag, YesNoEnum.NO.getValue()));
    }

    @Override
    public List<ReserveSourceRelation> getByReserveId(Long reserveId) {
        if (reserveId == null) {
            return new ArrayList<>();
        }
        return this.list(Wrappers.<ReserveSourceRelation>lambdaQuery()
                .eq(ReserveSourceRelation::getReserveId, reserveId)
                .orderByDesc(ReserveSourceRelation::getId));
    }

    @Override
    public List<ReserveSourceRelationVO> getVOByReserveId(Long reserveId) {
        List<ReserveSourceRelation> reserveSourceRelations = getByReserveId(reserveId);
        return transReserveRelationsToVos(reserveSourceRelations);
    }

    private List<ReserveSourceRelationVO> transReserveRelationsToVos(List<ReserveSourceRelation> reserveSourceRelations) {
        if (CollectionUtil.isEmpty(reserveSourceRelations)) {
            return new ArrayList<>();
        }
        return BeanMapper.mapList(reserveSourceRelations, ReserveSourceRelation.class, ReserveSourceRelationVO.class);
    }

    @Override
    public List<ReserveSourceRelationVO> getVOByReserveIds(List<Long> reserveIds) {
        if (CollectionUtil.isEmpty(reserveIds)) {
            return new ArrayList<>();
        }
        List<ReserveSourceRelation> reserveSourceRelations = this.list(Wrappers.<ReserveSourceRelation>lambdaQuery()
                .in(ReserveSourceRelation::getReserveId, reserveIds)
                .orderByDesc(ReserveSourceRelation::getId));
        return transReserveRelationsToVos(reserveSourceRelations);
    }

    @Override
    public ReserveSourceRelation getByReserveIdAndSourceId(Long reserveId, String businessSourceId, Integer businessSourceType) {
        return this.getOne(Wrappers.<ReserveSourceRelation>lambdaQuery()
                .eq(ReserveSourceRelation::getReserveId, reserveId)
                .eq(StrUtil.isNotEmpty(businessSourceId), ReserveSourceRelation::getBusinessId, businessSourceId)
                .eq(businessSourceType != null, ReserveSourceRelation::getBusinessType, businessSourceType)
                .orderByDesc(ReserveSourceRelation::getId)
                .last("limit 1"));
    }

    @Override
    public void logicRemove(List<ReserveSourceRelation> reserveSourceRelations) {
        reserveSourceRelations.forEach(i -> i.setDeleteFlag(YesNoEnum.YES.getValue()));
        this.updateBatchById(reserveSourceRelations);
    }

    @Override
    public List<ReserveSourceRelationResponse> listReserveSourceRelation(List<String> businessIds) {
        log.info("批量查询预约单来源绑定表的入参为:{}", JSONUtil.toJsonStr(businessIds));
        if (CollectionUtil.isEmpty(businessIds)) {
            return Lists.newArrayList();
        }
        return getByBusinessSource(businessIds, null).stream().map(reserveSourceRelation ->
                        ReserveSourceRelationResponse.builder()
                                .reserveId(reserveSourceRelation.getReserveId())
                                .reserveSn(reserveSourceRelation.getReserveSn())
                                .businessType(reserveSourceRelation.getBusinessType())
                                .businessId(reserveSourceRelation.getBusinessId())
                                .build())
                .collect(Collectors.toList());
    }
}
