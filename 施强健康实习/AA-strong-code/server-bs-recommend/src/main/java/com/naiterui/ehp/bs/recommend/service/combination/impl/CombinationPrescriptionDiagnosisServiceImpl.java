package com.naiterui.ehp.bs.recommend.service.combination.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionDiagnosisEntity;
import com.naiterui.ehp.bs.recommend.mapper.combination.CombinationPrescriptionDiagnosisMapper;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionDiagnosisService;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2024/12/31 11:09
 * @ClassName: CombinationPrescriptionDiagnosisServiceImpl
 * @Description : 组合方关联诊断表ServiceImpl
 */
@Service
@Slf4j
public class CombinationPrescriptionDiagnosisServiceImpl extends ServiceImpl<CombinationPrescriptionDiagnosisMapper, CombinationPrescriptionDiagnosisEntity> implements ICombinationPrescriptionDiagnosisService {

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    @Resource
    private CombinationPrescriptionDiagnosisMapper combinationPrescriptionDiagnosisMapper;

    @Override
    public Map<Long, List<CombinationPrescriptionDiagnosisEntity>> selectDetailToMapByCombinationIds(List<Long> combinationIds) {
        if (CollectionUtil.isEmpty(combinationIds)) {
            return Maps.newHashMap();
        }
        List<CombinationPrescriptionDiagnosisEntity> list = this.list(Wrappers.<CombinationPrescriptionDiagnosisEntity>lambdaQuery()
                .in(CombinationPrescriptionDiagnosisEntity::getCombinationId, combinationIds)
                .eq(CombinationPrescriptionDiagnosisEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        if (CollectionUtil.isEmpty(list)) {
            return Maps.newHashMap();
        }
        return list.stream().collect(Collectors.groupingBy(CombinationPrescriptionDiagnosisEntity::getCombinationId));
    }

    @Override
    public Map<Long, List<CombinationPrescriptionDiagnosisEntity>> selectDiagnosisToMapByCombinationIdsV2(List<Long> combinationIds) {
        if (CollectionUtil.isEmpty(combinationIds)) {
            return Maps.newHashMap();
        }
        // 分批处理参数（每批1000个ID）
        int batchSize = 1000;
        List<List<Long>> batches = Lists.partition(combinationIds, batchSize);
        // 并行流处理
        return batches.parallelStream()
                .map(batch -> this.list(Wrappers.<CombinationPrescriptionDiagnosisEntity>lambdaQuery()
                        .select(CombinationPrescriptionDiagnosisEntity::getCombinationId,
                                CombinationPrescriptionDiagnosisEntity::getDiagnosisId,
                                CombinationPrescriptionDiagnosisEntity::getDiagnosisName,
                                CombinationPrescriptionDiagnosisEntity::getDiagnosisType)
                        .in(CombinationPrescriptionDiagnosisEntity::getCombinationId, batch)
                        .eq(CombinationPrescriptionDiagnosisEntity::getDelFlag, DelFlagEnum.NO.getValue())
                ))
                .flatMap(List::stream)
                .collect(Collectors.groupingBy(CombinationPrescriptionDiagnosisEntity::getCombinationId));
    }

    @Override
    public Map<Long, List<CombinationPrescriptionDiagnosisEntity>> selectDetailToMap() {
        List<CombinationPrescriptionDiagnosisEntity> list = this.list();
        if (CollectionUtil.isEmpty(list)) {
            return Maps.newHashMap();
        }
        return list.stream().collect(Collectors.groupingBy(CombinationPrescriptionDiagnosisEntity::getCombinationId));
    }

    @Override
    public Map<Long, List<CombinationPrescriptionDiagnosisEntity>> selectDetailToMapByCombinationSnList(List<String> combinationSnList) {
        if (CollectionUtil.isEmpty(combinationSnList)) {
            return Maps.newHashMap();
        }
        // 查询ID
        List<Long> combinationIds = combinationPrescriptionService.selectIdsByCombinationSnList(combinationSnList);
        return selectDetailToMapByCombinationIds(combinationIds);
    }

    @Override
    public List<Long> selectCombinationIdByDiagnosisVO(List<DiagnosisVO> diagnosisVOList) {
        if (CollectionUtil.isEmpty(diagnosisVOList)) {
            return Lists.newArrayList();
        }

        // 提取(id, type)对
        List<Tuple2<Long, Integer>> idTypePairs = diagnosisVOList.stream()
                .map(vo -> Tuples.of(vo.getId(), vo.getDiagnosisType()))
                .collect(Collectors.toList());

        LambdaQueryWrapper<CombinationPrescriptionDiagnosisEntity> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.select(CombinationPrescriptionDiagnosisEntity::getCombinationId)
                .eq(CombinationPrescriptionDiagnosisEntity::getDelFlag, DelFlagEnum.NO.getValue());

        // 使用元组IN条件（示例使用MyBatis-Plus的apply方法）
        String inClause = idTypePairs.stream()
                .map(pair -> "(" + pair.getT1() + "," + pair.getT2() + ")")
                .collect(Collectors.joining(",", "(", ")"));
        queryWrapper.apply("(diagnosis_id, diagnosis_type) IN " + inClause);

        // 直接获取distinct combinationId
        return this.list(queryWrapper).stream()
                .map(CombinationPrescriptionDiagnosisEntity::getCombinationId)
                .distinct() // 若SQL已DISTINCT，可省略
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> selectNewCombinationIdByDiagnosisVOAndAgencyId(Integer agencyId, List<DiagnosisVO> diagnosisVOList) {
        if (CollectionUtil.isEmpty(diagnosisVOList)) {
            return Lists.newArrayList();
        }

        return combinationPrescriptionDiagnosisMapper.selectNewCombinationIdByDiagnosisVOAndAgencyId(
                agencyId,
                diagnosisVOList
        );
    }
}
