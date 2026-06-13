package com.naiterui.ehp.bs.patient.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.request.SavePatientHealthColumnReq;
import com.drstrong.health.common.vo.PatientHealthColumnVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.patient.domain.HealthColumnEntity;
import com.naiterui.ehp.bs.patient.mapper.HealthColumnEntityMapper;
import com.naiterui.ehp.bs.patient.service.HealthColumnService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description HealthColumnServiceImpl
 * @since 2025/8/6
 */
@Slf4j
@Service
public class HealthColumnServiceImpl extends ServiceImpl<HealthColumnEntityMapper, HealthColumnEntity> implements HealthColumnService {

    /**
     * 批量保存
     *
     * @param savePatientHealthColumnReqList
     */
    @Override
    @Transactional
    public void batchSave(List<SavePatientHealthColumnReq> savePatientHealthColumnReqList) {
        log.info("start invoke batchSave savePatientHealthColumnReqList:{}", JSON.toJSONString(savePatientHealthColumnReqList));
        if (CollectionUtil.isEmpty(savePatientHealthColumnReqList)) {
            return;
        }
        List<HealthColumnEntity> healthColumnEntities = BeanUtil.copyToList(savePatientHealthColumnReqList, HealthColumnEntity.class);
        this.saveOrUpdateBatch(healthColumnEntities);
    }

    /**
     * 健康专栏轮播图
     *
     * @param ucUserId 医生ucid
     * @return
     */
    @Override
    public List<PatientHealthColumnVO> carouselList(Long ucUserId) {
        log.info("start invoke carouselList ucUserId:{}", ucUserId);
        List<PatientHealthColumnVO> healthColumnList = Lists.newArrayList();
        if (Objects.nonNull(ucUserId)) {
            healthColumnList.addAll(this.baseMapper.getHealthColumnList(ucUserId));
        }
        if (CollectionUtil.isEmpty(healthColumnList)) {
            List<HealthColumnEntity> healthColumnEntities = this.baseMapper.selectList(new LambdaQueryWrapper<HealthColumnEntity>()
                    .eq(HealthColumnEntity::getType, HealthColumnEntity.TYPE_NORMAL)
                    .eq(HealthColumnEntity::getDelFlag, DelFlagEnum.NO.getValue())
                    .orderByDesc(HealthColumnEntity::getSort)
                    .last("limit 3"));
            healthColumnList = BeanUtil.copyToList(healthColumnEntities, PatientHealthColumnVO.class);
        }
        return healthColumnList;
    }
}
