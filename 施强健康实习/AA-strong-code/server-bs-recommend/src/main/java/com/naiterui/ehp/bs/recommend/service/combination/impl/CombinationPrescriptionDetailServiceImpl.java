package com.naiterui.ehp.bs.recommend.service.combination.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionDetailEntity;
import com.naiterui.ehp.bs.recommend.mapper.combination.CombinationPrescriptionDetailMapper;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionDetailService;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2024/12/31 11:08
 * @ClassName: CombinationPrescriptionDetailServiceImpl
 * @Description : 组合方明细表ServiceImpl
 */
@Service
@Slf4j
public class CombinationPrescriptionDetailServiceImpl extends ServiceImpl<CombinationPrescriptionDetailMapper, CombinationPrescriptionDetailEntity> implements ICombinationPrescriptionDetailService {

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    @Override
    public Map<Long, List<CombinationPrescriptionDetailEntity>> selectDetailToMapByCombinationIds(List<Long> combinationIds) {
        if (CollectionUtil.isEmpty(combinationIds)) {
            return Maps.newHashMap();
        }
        List<CombinationPrescriptionDetailEntity> list = this.list(Wrappers.<CombinationPrescriptionDetailEntity>lambdaQuery()
                .in(CombinationPrescriptionDetailEntity::getCombinationId, combinationIds)
                .eq(CombinationPrescriptionDetailEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        if (CollectionUtil.isEmpty(list)) {
            return Maps.newHashMap();
        }
        return list.stream().collect(Collectors.groupingBy(CombinationPrescriptionDetailEntity::getCombinationId));
    }

    @Override
    public Map<Long, List<CombinationPrescriptionDetailEntity>> selectDetailToMap() {
        List<CombinationPrescriptionDetailEntity> list = this.list();
        if (CollectionUtil.isEmpty(list)) {
            return Maps.newHashMap();
        }
        return list.stream().collect(Collectors.groupingBy(CombinationPrescriptionDetailEntity::getCombinationId));
    }

    @Override
    public Map<Long, List<CombinationPrescriptionDetailEntity>> selectDetailToMapByCombinationSnList(List<String> combinationSnList) {
        if (CollectionUtil.isEmpty(combinationSnList)) {
            return Maps.newHashMap();
        }
        // 查询ID
        List<Long> combinationIds = combinationPrescriptionService.selectIdsByCombinationSnList(combinationSnList);
        return selectDetailToMapByCombinationIds(combinationIds);
    }

    @Override
    public Map<Integer, List<CombinationPrescriptionDetailEntity>> selectDetailToMapByMedicationType(List<String> otherMedicationCodeList) {
        if (CollectionUtil.isEmpty(otherMedicationCodeList)) {
            return Maps.newHashMap();
        }
        List<CombinationPrescriptionDetailEntity> list = this.list(Wrappers.<CombinationPrescriptionDetailEntity>lambdaQuery()
                .in(CombinationPrescriptionDetailEntity::getMedicineCode, otherMedicationCodeList)
                .eq(CombinationPrescriptionDetailEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        return list.stream().collect(Collectors.groupingBy(CombinationPrescriptionDetailEntity::getMedicineType));
    }

    @Override
    public Map<Long, List<CombinationPrescriptionDetailEntity>> selectDetailToMapByCombinationIdsV2(List<Long> combinationIds) {
        if (CollectionUtil.isEmpty(combinationIds)) {
            return Maps.newHashMap();
        }
        List<CombinationPrescriptionDetailEntity> list = this.list(Wrappers.<CombinationPrescriptionDetailEntity>lambdaQuery()
                .select(CombinationPrescriptionDetailEntity::getCombinationId, CombinationPrescriptionDetailEntity::getMedicineType,
                        CombinationPrescriptionDetailEntity::getUsageDosage, CombinationPrescriptionDetailEntity::getUsageDosage,
                        CombinationPrescriptionDetailEntity::getMedicineCode, CombinationPrescriptionDetailEntity::getMedicineNum)
                .in(CombinationPrescriptionDetailEntity::getCombinationId, combinationIds)
                .eq(CombinationPrescriptionDetailEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        if (CollectionUtil.isEmpty(list)) {
            return Maps.newHashMap();
        }
        return list.stream().collect(Collectors.groupingBy(CombinationPrescriptionDetailEntity::getCombinationId));
    }
}
