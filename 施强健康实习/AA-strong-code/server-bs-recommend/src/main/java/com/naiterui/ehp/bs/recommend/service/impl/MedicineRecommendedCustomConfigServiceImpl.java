package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.RecommendPrescriptionBussinessTypeEnum;
import com.drstrong.health.common.enums.RecommendPrescriptionCustomConfigTypeEnum;
import com.drstrong.health.common.enums.RecommendPrescriptionSortTypeEnum;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.bean.MedicineRecommendedCustomConfigEntity;
import com.naiterui.ehp.bs.recommend.bean.MedicineRecommendedSortConfig;
import com.naiterui.ehp.bs.recommend.mapper.MedicineRecommendedCustomConfigMapper;
import com.naiterui.ehp.bs.recommend.service.MedicineRecommendedCustomConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description 药品推荐排序配置服务类
 * @since 2024/8/13
 */
@Slf4j
@Service
public class MedicineRecommendedCustomConfigServiceImpl implements MedicineRecommendedCustomConfigService {

    @Value("${recommended.list.sort.config}")
    private String recommendedListSortConfg;

    @Value("${import.prescription.sort.config}")
    private String importPrescriptionSortConfg;

    @Resource
    private MedicineRecommendedCustomConfigMapper medicineRecommendedCustomConfigMapper;

    /**
     * 获取推荐药品配置
     *
     * @param ucDoctorId 医生UCID
     * @param configType RecommendPrescriptionCustomConfigTypeEnum
     * @return 需要展示的推荐类型(RecommendPrescriptionBussinessTypeEnum) 和展示的个数
     */
    @Override
    public Pair<List<Integer>, MedicineRecommendedSortConfig> getSortConfig(Long ucDoctorId, Integer configType) {
        //获取医生私有排序配置
        LambdaQueryWrapper<MedicineRecommendedCustomConfigEntity> queryWrapper = new LambdaQueryWrapper<MedicineRecommendedCustomConfigEntity>()
                .eq(MedicineRecommendedCustomConfigEntity::getConfigType, configType)
                .eq(MedicineRecommendedCustomConfigEntity::getUcUserId, ucDoctorId)
                .eq(MedicineRecommendedCustomConfigEntity::getDelFlag, DelFlagEnum.NO.getValue());
        MedicineRecommendedCustomConfigEntity medicineRecommendedSortConfigEntity = medicineRecommendedCustomConfigMapper.selectOne(queryWrapper);
        MedicineRecommendedSortConfig sortConfig = null;
        if (Objects.isNull(medicineRecommendedSortConfigEntity)) {
            //获取公共排序配置
            if (RecommendPrescriptionCustomConfigTypeEnum.RECOMMENDED_PRESCRIPTION_TYPE.getType().equals(configType)) {
                sortConfig = JSON.parseObject(recommendedListSortConfg, MedicineRecommendedSortConfig.class);
            } else if (RecommendPrescriptionCustomConfigTypeEnum.IMPORT_PRESCRIPTION_TYPE.getType().equals(configType)) {
                sortConfig = JSON.parseObject(importPrescriptionSortConfg, MedicineRecommendedSortConfig.class);
            }
        } else {
            sortConfig = BeanUtil.copyProperties(medicineRecommendedSortConfigEntity.getConfigInfo(), MedicineRecommendedSortConfig.class);
        }
        if (Objects.isNull(sortConfig)) {
            return null;
        }
        Map<Integer, List<MedicineRecommendedSortConfig.RecommendedSortInfo.SortInfo>> sortInfoMap = sortConfig.getRecommendedSortInfoList().stream().flatMap(s -> s.getSortInfoList().stream()).collect(Collectors.toList()).stream()
                .collect(Collectors.groupingBy(MedicineRecommendedSortConfig.RecommendedSortInfo.SortInfo::getRecommendedType));
        if (Objects.nonNull(sortInfoMap.get(RecommendPrescriptionSortTypeEnum.OTHERS.getType()))) {
            return Pair.of(Lists.newArrayList(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION.getType(),
                    RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION.getType(),
                    RecommendPrescriptionBussinessTypeEnum.RECOMMEND_PACKAGE.getType()), sortConfig);
        }
        return Pair.of(sortInfoMap.keySet().stream().map(s -> RecommendPrescriptionBussinessTypeEnum.getByType(RecommendPrescriptionSortTypeEnum.getByType(s).getBussinessType()).getType()).collect(Collectors.toList()), sortConfig);
    }

}
