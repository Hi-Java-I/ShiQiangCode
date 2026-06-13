package com.naiterui.ehp.bs.recommend.service.prescription.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.prescription.PrescriptionSkuDTO;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionSkuDetailEntity;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionSkuDetailMapper;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionSkuDetailService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 处方主体关联药品表 服务实现类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-12
 */
@Service
public class IPrescriptionSkuDetailServiceImpl extends ServiceImpl<PrescriptionSkuDetailMapper, PrescriptionSkuDetailEntity> implements IPrescriptionSkuDetailService {


    @Override
    public void batchSavePrescriptionMedicine(String prescriptionSn, List<PrescriptionSkuDTO> dtos) {
        //保存参数校验
        checkPrescriptionMedicineParam(prescriptionSn, dtos);
        //先删除药品，再批量保存
        delPrescriptionMedicineBySn(prescriptionSn);
        List<PrescriptionSkuDetailEntity> diagnosisEntities = BeanUtil.copyToList(dtos, PrescriptionSkuDetailEntity.class);
        diagnosisEntities.forEach(d -> d.setPrescriptionSn(prescriptionSn));
        this.saveBatch(diagnosisEntities);
    }

    @Override
    public void delPrescriptionMedicineBySn(String prescriptionSn) {
        LambdaUpdateWrapper<PrescriptionSkuDetailEntity> updateWrapper = Wrappers.<PrescriptionSkuDetailEntity>lambdaUpdate()
                .eq(PrescriptionSkuDetailEntity::getPrescriptionSn, prescriptionSn)
                .set(PrescriptionSkuDetailEntity::getDelFlag, DelFlagEnum.YES.getValue())
                .set(PrescriptionSkuDetailEntity::getChangedAt, LocalDateTime.now());
        this.update(updateWrapper);
    }

    @Override
    public void batchDelPrescriptionMedicineBySn(List<String> prescriptionSnList) {
        LambdaUpdateWrapper<PrescriptionSkuDetailEntity> updateWrapper = Wrappers.<PrescriptionSkuDetailEntity>lambdaUpdate()
                .in(PrescriptionSkuDetailEntity::getPrescriptionSn, prescriptionSnList)
                .set(PrescriptionSkuDetailEntity::getDelFlag, DelFlagEnum.YES.getValue())
                .set(PrescriptionSkuDetailEntity::getChangedAt, LocalDateTime.now());
        this.update(updateWrapper);
    }

    @Override
    public List<PrescriptionSkuDetailEntity> queryByPrescriptionSn(String prescriptionSn) {
        LambdaQueryWrapper<PrescriptionSkuDetailEntity> queryWrapper = Wrappers.<PrescriptionSkuDetailEntity>lambdaQuery()
                .eq(PrescriptionSkuDetailEntity::getPrescriptionSn, prescriptionSn)
                .eq(PrescriptionSkuDetailEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return list(queryWrapper);
    }

    @Override
    public Map<String, List<PrescriptionSkuDetailEntity>> queryByPrescriptionSnByMap(List<String> prescriptionSnList) {
        LambdaQueryWrapper<PrescriptionSkuDetailEntity> queryWrapper = Wrappers.<PrescriptionSkuDetailEntity>lambdaQuery()
                .in(PrescriptionSkuDetailEntity::getPrescriptionSn, prescriptionSnList)
                .eq(PrescriptionSkuDetailEntity::getDelFlag, DelFlagEnum.NO.getValue());
        List<PrescriptionSkuDetailEntity> list = list(queryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            return Maps.newHashMap();
        }
        return list.stream().collect(Collectors.groupingBy(PrescriptionSkuDetailEntity::getPrescriptionSn));
    }

    @Override
    public List<PrescriptionSkuDetailEntity> queryByPrescriptionSnList(List<String> prescriptionSnList) {
        if (CollectionUtils.isEmpty(prescriptionSnList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PrescriptionSkuDetailEntity> queryWrapper = Wrappers.<PrescriptionSkuDetailEntity>lambdaQuery()
                .in(PrescriptionSkuDetailEntity::getPrescriptionSn, prescriptionSnList)
                .eq(PrescriptionSkuDetailEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return list(queryWrapper);
    }

    private void checkPrescriptionMedicineParam(String prescriptionSn, List<PrescriptionSkuDTO> dtos) {
        AssertUtils.notTrue(StrUtil.isEmpty(prescriptionSn), "处方编号不能为空");
        AssertUtils.notTrue(ArrayUtil.isEmpty(dtos), "药材不能为空");
    }

}
