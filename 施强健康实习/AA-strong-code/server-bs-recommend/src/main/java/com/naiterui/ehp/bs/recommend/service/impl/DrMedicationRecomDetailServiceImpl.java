package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import com.naiterui.ehp.bs.recommend.dto.MedicationRecomDetailDTO;
import com.naiterui.ehp.bs.recommend.mapper.DrMedicationRecomDetailMapper;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Service
public class DrMedicationRecomDetailServiceImpl extends ServiceImpl<DrMedicationRecomDetailMapper, MedicationRecomDetail> implements IDrMedicationRecomDetailService {

    @Override
    public List<String> getSpuNamesByPresIdAndType(Long presOfflineId, int presType) {
        AssertUtils.notNull(presOfflineId, "处方id不能为空");
        List<MedicationRecomDetail> details = this.list(Wrappers.<MedicationRecomDetail>lambdaQuery()
                .eq(MedicationRecomDetail::getPrescriptionType, presType)
                .eq(MedicationRecomDetail::getRecommendId, presOfflineId));
        return details.stream().map(MedicationRecomDetail::getName).collect(Collectors.toList());
    }

    @Override
    public List<MedicationRecomDetail> getSpuNamesByPresIdAndType(List<Long> recommendIds, int presType) {
        if(CollectionUtils.isEmpty(recommendIds)){
            return new ArrayList<>();
        }
        List<MedicationRecomDetail> details = this.list(Wrappers.<MedicationRecomDetail>lambdaQuery()
                .eq(MedicationRecomDetail::getPrescriptionType, presType)
                .in(MedicationRecomDetail::getRecommendId, recommendIds));
        return details;
    }

    @Override
    public List<MedicationRecomDetail> getMedicationDetailByPresIdAndType(Collection<Long> recommendIds, int presType) {
        if(CollectionUtils.isEmpty(recommendIds)){
            return new ArrayList<>();
        }
        return this.list(Wrappers.<MedicationRecomDetail>lambdaQuery()
                .eq(MedicationRecomDetail::getPrescriptionType, presType)
                .in(MedicationRecomDetail::getRecommendId, recommendIds));
    }

    @Override
    public void removeByPresIdAndType(Long recommendId, int presType) {
        log.info("removeByPresIdAndType recommendId:{},presType:{}", recommendId, presType);
        LambdaUpdateWrapper<MedicationRecomDetail> updateWrapper = Wrappers.<MedicationRecomDetail>lambdaUpdate()
                .eq(MedicationRecomDetail::getRecommendId, recommendId)
                .set(MedicationRecomDetail::getPrescriptionType, presType);
        this.remove(updateWrapper);
    }

    @Override
    public List<MedicationRecomDetailDTO> listBySerialNumberAndType(String serialNumber) {
        return this.baseMapper.listBySerialNumberAndType(serialNumber);
    }

    @Override
    public List<MedicationRecomDetailDTO> listBySerialNumberAndTypes(List<String> serialNumbers) {
        return this.baseMapper.listBySerialNumberAndTypes(serialNumbers);
    }

    @Override
    public List<MedicationRecomDetail> batchQueryByInstanceIds(Set<Long> recommendIdList) {
        if (CollectionUtil.isEmpty(recommendIdList)) {
            return Lists.newArrayList();
        }
        return this.list(Wrappers.<MedicationRecomDetail>lambdaQuery().in(MedicationRecomDetail::getRecommendId, recommendIdList));
    }
}