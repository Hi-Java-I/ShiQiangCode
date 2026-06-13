package com.naiterui.ehp.bs.recommend.service.prescription.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.vo.prescription.ChinesePrescriptionInfoVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.recommend.bean.prescription.ChinesePrescriptionInfoEntity;
import com.naiterui.ehp.bs.recommend.mapper.prescription.ChinesePrescriptionInfoMapper;
import com.naiterui.ehp.bs.recommend.service.prescription.IChinesePrescriptionInfoService;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 中药处方扩展信息表 服务实现类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-12
 */
@Service
@Slf4j
public class IChinesePrescriptionInfoServiceImpl extends ServiceImpl<ChinesePrescriptionInfoMapper, ChinesePrescriptionInfoEntity> implements IChinesePrescriptionInfoService {

    @Override
    public void batchSaveChineseProtocolPrescriptionInfo(String bussinessSn, ProtocolPrescriptionDTO dto) {
        delByPrescriptionSn(bussinessSn);
        ChinesePrescriptionInfoEntity prescriptionInfoEntity = BeanUtil.copyProperties(dto, ChinesePrescriptionInfoEntity.class);
        prescriptionInfoEntity.setPrescriptionSn(bussinessSn);
        prescriptionInfoEntity.setPrice(BigDecimalUtil.Y2F(dto.getPrice()));
        this.save(prescriptionInfoEntity);
    }

    @Override
    public void saveOrUpdateChineseProtocolPrescriptionInfo(ProtocolPrescriptionDTO dto) {
        String prescriptionSn = dto.getPrescriptionSn();
        AssertUtils.notTrue(StrUtil.isEmpty(prescriptionSn), "处方编号不能为空");
        ChinesePrescriptionInfoEntity chinesePrescriptionInfoEntity = queryByPrescriptionSn(dto.getPrescriptionSn());
        try {
            if (ObjectUtil.isNotNull(chinesePrescriptionInfoEntity)) {
                BigDecimal price = Optional.ofNullable(dto.getPrice()).orElse(BigDecimal.ZERO);
                Long updateFen = price.multiply(NumberUtil.toBigDecimal("100")).longValue();
                Long sourcePrice = chinesePrescriptionInfoEntity.getPrice();
                if (ObjectUtil.notEqual(updateFen, sourcePrice)) {
                    dto.setPriceChangeUpdate(Boolean.TRUE);
                    dto.setBeforePrice(BigDecimalUtil.F2Y(sourcePrice));
                }
            }
        } catch (Exception e) {
            log.error("协定方价格更新异常", e);
        }
        ChinesePrescriptionInfoEntity prescriptionInfoEntity = BeanUtil.copyProperties(dto, ChinesePrescriptionInfoEntity.class);
        prescriptionInfoEntity.setPrice(BigDecimalUtil.Y2F(dto.getPrice()));
        LambdaUpdateWrapper<ChinesePrescriptionInfoEntity> updateWrapper = Wrappers.<ChinesePrescriptionInfoEntity>lambdaUpdate()
                .eq(ChinesePrescriptionInfoEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(ChinesePrescriptionInfoEntity::getPrescriptionSn, prescriptionSn);
        //更新保存协定方扩展信息(中药处方信息)
        saveOrUpdate(prescriptionInfoEntity, updateWrapper);
    }

    @Override
    public void delByPrescriptionSn(String prescriptionSn) {
        LambdaUpdateWrapper<ChinesePrescriptionInfoEntity> updateWrapper = buildUpdateWrapper(prescriptionSn);
        updateWrapper.set(ChinesePrescriptionInfoEntity::getDelFlag, DelFlagEnum.YES.getValue());
        this.update(updateWrapper);
    }

    @Override
    public void batchDelByPrescriptionSn(List<String> prescriptionSnList) {
        LambdaUpdateWrapper<ChinesePrescriptionInfoEntity> updateWrapper = Wrappers.<ChinesePrescriptionInfoEntity>lambdaUpdate()
                .in(ChinesePrescriptionInfoEntity::getPrescriptionSn, prescriptionSnList)
                .eq(ChinesePrescriptionInfoEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .set(ChinesePrescriptionInfoEntity::getChangedAt, LocalDateTimeUtil.now())
                .set(ChinesePrescriptionInfoEntity::getDelFlag, DelFlagEnum.YES.getValue());
        this.update(updateWrapper);
    }

    @Override
    public ChinesePrescriptionInfoEntity queryByPrescriptionSn(String prescriptionSn) {
        LambdaQueryWrapper<ChinesePrescriptionInfoEntity> queryWrapper = Wrappers.<ChinesePrescriptionInfoEntity>lambdaQuery()
                .eq(ChinesePrescriptionInfoEntity::getPrescriptionSn, prescriptionSn)
                .eq(ChinesePrescriptionInfoEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.getOne(queryWrapper);
    }

    @Override
    public List<ChinesePrescriptionInfoEntity> queryByPrescriptionSnList(List<String> prescriptionSnList) {
        if (CollUtil.isEmpty(prescriptionSnList)) {
            return Lists.newArrayList();
        }

        LambdaQueryWrapper<ChinesePrescriptionInfoEntity> queryWrapper = Wrappers.<ChinesePrescriptionInfoEntity>lambdaQuery()
                .in(ChinesePrescriptionInfoEntity::getPrescriptionSn, prescriptionSnList)
                .eq(ChinesePrescriptionInfoEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(queryWrapper);
    }

    private LambdaUpdateWrapper<ChinesePrescriptionInfoEntity> buildUpdateWrapper(String prescriptionSn) {
        LambdaUpdateWrapper<ChinesePrescriptionInfoEntity> updateWrapper = Wrappers.<ChinesePrescriptionInfoEntity>lambdaUpdate()
                .eq(ChinesePrescriptionInfoEntity::getPrescriptionSn, prescriptionSn)
                .eq(ChinesePrescriptionInfoEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .set(ChinesePrescriptionInfoEntity::getChangedAt, LocalDateTimeUtil.now());
        return updateWrapper;
    }

    @Override
    public Map<String, ChinesePrescriptionInfoEntity> queryMapByPrescriptionSnList(List<String> prescriptionSnList) {
        if (CollUtil.isEmpty(prescriptionSnList)) {
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<ChinesePrescriptionInfoEntity> queryWrapper = Wrappers.<ChinesePrescriptionInfoEntity>lambdaQuery()
                .in(ChinesePrescriptionInfoEntity::getPrescriptionSn, prescriptionSnList)
                .eq(ChinesePrescriptionInfoEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(queryWrapper).stream().collect(Collectors.toMap(ChinesePrescriptionInfoEntity::getPrescriptionSn, p -> p, (v1, v2) -> v1));
    }

    @Override
    public Map<String, ChinesePrescriptionInfoVO> queryChinesePrescriptionVOMapByPrescriptionSnList(List<String> prescriptionSnList) {
        if (CollectionUtil.isEmpty(prescriptionSnList)) {
            return Maps.newHashMap();
        }
        List<ChinesePrescriptionInfoEntity> chinesePrescriptionInfoList = this.queryByPrescriptionSnList(prescriptionSnList);
        List<ChinesePrescriptionInfoVO> chinesePrescriptionInfoVOList = new ArrayList<>();
        chinesePrescriptionInfoList.forEach(c -> {
            ChinesePrescriptionInfoVO chinesePrescriptionInfoVO = BeanUtil.copyProperties(c, ChinesePrescriptionInfoVO.class);
            chinesePrescriptionInfoVO.setPrice(BigDecimalUtil.F2Y(c.getPrice()));
            chinesePrescriptionInfoVOList.add(chinesePrescriptionInfoVO);
        });
        return chinesePrescriptionInfoVOList.stream().collect(Collectors.toMap(ChinesePrescriptionInfoVO::getPrescriptionSn, v -> v, (v1, v2) -> v1));
    }
}
