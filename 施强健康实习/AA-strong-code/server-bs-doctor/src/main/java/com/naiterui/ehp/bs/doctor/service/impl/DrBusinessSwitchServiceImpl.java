package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.vo.doctor.DoctorSwitchVO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.DrBusinessSwitch;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.constants.DoctorConstants;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.mapper.DrBusinessSwitchMapper;
import com.naiterui.ehp.bs.doctor.service.DrBusinessSwitchService;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
* 医生业务开关表
*
* @author zzw
* @date 2022-06-10 11:57:21
*/
@Slf4j
@Service
public class DrBusinessSwitchServiceImpl extends ServiceImpl<DrBusinessSwitchMapper, DrBusinessSwitch> implements DrBusinessSwitchService {

    @Autowired
    private IDoctorService doctorService;

    @Override
    public boolean pharmacyRemarkSwitchOperat(Long ucDoctorId, Integer switchStatus) throws BusinessException {
        Assert.notNull(ucDoctorId, "医生用户中心ID不能为null");
        Assert.notNull(switchStatus, "开关状态不能为null");
        Doctor doctor = doctorService.getDoctorByUcId(ucDoctorId);
        DrBusinessSwitch drBusinessSwitch = this.baseMapper.selectOne(Wrappers.<DrBusinessSwitch>lambdaQuery()
                .eq(DrBusinessSwitch::getUcDoctorId, ucDoctorId)
                .eq(DrBusinessSwitch::getBusniessType, DoctorConstants.DR_BUSINESS_PHARMACY_REMARK));
        if(DoctorConstants.DR_BUSINESS_SWITCH_OPEN.equals(switchStatus) && DoctorConstants.DR_BUSINESS_SWITCH_CLOSE.equals(switchStatus)){
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "开关状态错误");
        }
        boolean result = false;
        if(null == drBusinessSwitch){
            drBusinessSwitch = new DrBusinessSwitch();
            drBusinessSwitch.setBusniessType(DoctorConstants.DR_BUSINESS_PHARMACY_REMARK);
            drBusinessSwitch.setDoctorId(doctor.getId());
            drBusinessSwitch.setUcDoctorId(ucDoctorId);
            drBusinessSwitch.setSwitchStatus(switchStatus);
            drBusinessSwitch.setChangedAt(DateUtil.getCurrentDate());
            drBusinessSwitch.setChangedBy(ucDoctorId);
            drBusinessSwitch.setCreatedAt(DateUtil.getCurrentDate());
            drBusinessSwitch.setCreatedBy(ucDoctorId);
            result = this.save(drBusinessSwitch);
        } else {
            drBusinessSwitch.setSwitchStatus(switchStatus);
            drBusinessSwitch.setChangedBy(ucDoctorId);
            drBusinessSwitch.setChangedAt(DateUtil.getCurrentDate());
            result = this.updateById(drBusinessSwitch);
        }
        return result;
    }

    @Override
    public Integer getPharmacyRemarkSwitchStatus(Long ucDoctorId) throws BusinessException {
        Assert.notNull(ucDoctorId, "医生用户中心ID不能为null");
        DrBusinessSwitch drBusinessSwitch = this.baseMapper.selectOne(Wrappers.<DrBusinessSwitch>lambdaQuery()
                .eq(DrBusinessSwitch::getUcDoctorId, ucDoctorId)
                .eq(DrBusinessSwitch::getBusniessType, DoctorConstants.DR_BUSINESS_PHARMACY_REMARK));
        if(drBusinessSwitch == null){
            return DoctorConstants.DR_BUSINESS_SWITCH_CLOSE;
        } else {
            return drBusinessSwitch.getSwitchStatus();
        }
    }

    @Override
    public Integer getDoctorSwitchStatus(Long ucDoctorId, Integer switchType) {
        Assert.notNull(ucDoctorId, "医生用户中心ID不能为空");
        Assert.notNull(switchType, "开关业务不能为空");
        DrBusinessSwitch drBusinessSwitch = this.baseMapper.selectOne(Wrappers.<DrBusinessSwitch>lambdaQuery()
                .eq(DrBusinessSwitch::getUcDoctorId, ucDoctorId)
                .eq(DrBusinessSwitch::getBusniessType, switchType));
        if (drBusinessSwitch == null) {
            return ObjectUtil.equal(switchType, DoctorConstants.DR_BUSINESS_INCOME_REMIND) ? DoctorConstants.DR_BUSINESS_SWITCH_OPEN : DoctorConstants.DR_BUSINESS_SWITCH_CLOSE;
        } else {
            return drBusinessSwitch.getSwitchStatus();
        }
    }

    @Override
    public Map<String, Integer> getEvaluationAndPennantSwitchStatus(Long ucDoctorId) {
        Assert.notNull(ucDoctorId, "医生用户中心ID不能为null");
        // 查询满意度评价和锦旗 开关
        List<Integer> businessTypes = Arrays.asList(DoctorConstants.DR_BUSINESS_PENNANT, DoctorConstants.DR_BUSINESS_EVALUATE);
        List<DrBusinessSwitch> drBusinessSwitches = this.list(Wrappers.<DrBusinessSwitch>lambdaQuery()
                .eq(DrBusinessSwitch::getUcDoctorId, ucDoctorId)
                .in(DrBusinessSwitch::getBusniessType, businessTypes));

        // 数据处理
        List<DrBusinessSwitch> pennantSwitches = drBusinessSwitches.stream()
                .filter(i -> i.getBusniessType() == DoctorConstants.DR_BUSINESS_PENNANT).collect(Collectors.toList());
        List<DrBusinessSwitch> evaluateSwitches = drBusinessSwitches.stream()
                .filter(i -> i.getBusniessType() == DoctorConstants.DR_BUSINESS_EVALUATE).collect(Collectors.toList());
        // 先设置默认值
        Map<String, Integer> map = new HashMap<>();
        map.put("pennant", DoctorConstants.DR_BUSINESS_PENNANT_DEFAULT);
        map.put("evaluation", DoctorConstants.DR_BUSINESS_EVALUATE_DEFAULT);
        // 有值则覆盖值
        if (!CollectionUtils.isEmpty(pennantSwitches)) {
            map.put("pennant", pennantSwitches.get(0).getSwitchStatus());
        }
        if (!CollectionUtils.isEmpty(evaluateSwitches)) {
            map.put("evaluation", evaluateSwitches.get(0).getSwitchStatus());
        }
        return map;
    }

    @Override
    public Boolean updateDoctorBusinessSwitchStatus(Long ucDoctorId, Integer switchType, Integer switchStatus) {
        log.info("updateDoctorBusinessSwitchStatus params.ucDoctorId={},switchType={},switchStatus={}",
                ucDoctorId, switchType, switchStatus);

        if (ObjectUtil.hasNull(switchType, switchStatus)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        AssertUtils.notTrue(!DoctorConstants.DR_BUSINESS_SWITCH_OPEN.equals(switchStatus)
                && !DoctorConstants.DR_BUSINESS_SWITCH_CLOSE.equals(switchStatus), "类型不匹配：switchStatus=" + switchStatus);

        // 查询医生信息
        Doctor doctor = doctorService.getDoctorByUcId(ucDoctorId);
        Assert.notNull(doctor, "未查到到该医生，ucDoctorId=" + ucDoctorId);
        List<DrBusinessSwitch> drBusinessSwitches = this.list(Wrappers.<DrBusinessSwitch>lambdaQuery()
                .eq(DrBusinessSwitch::getUcDoctorId, ucDoctorId)
                .eq(DrBusinessSwitch::getBusniessType, switchType));
        // 为空时新增记录  否则更新
        if (CollectionUtils.isEmpty(drBusinessSwitches)) {
            DrBusinessSwitch drBusinessSwitch = new DrBusinessSwitch();
            drBusinessSwitch.setBusniessType(switchType);
            drBusinessSwitch.setDoctorId(doctor.getId());
            drBusinessSwitch.setUcDoctorId(ucDoctorId);
            drBusinessSwitch.setSwitchStatus(switchStatus);
            drBusinessSwitch.setChangedAt(DateUtil.getCurrentDate());
            drBusinessSwitch.setChangedBy(ucDoctorId);
            drBusinessSwitch.setCreatedAt(DateUtil.getCurrentDate());
            drBusinessSwitch.setCreatedBy(ucDoctorId);
            return this.save(drBusinessSwitch);

        } else {
            DrBusinessSwitch drBusinessSwitch = drBusinessSwitches.get(0);
            drBusinessSwitch.setSwitchStatus(switchStatus);
            drBusinessSwitch.setChangedBy(ucDoctorId);
            drBusinessSwitch.setChangedAt(DateUtil.getCurrentDate());
            return this.updateById(drBusinessSwitch);
        }
    }

    @Override
    public DoctorSwitchVO getDoctorBusinessSwitch(Long ucDoctorId) {
        DoctorSwitchVO switchVO = new DoctorSwitchVO();
        DrBusinessSwitch businessSwitch = this.getOne(Wrappers.<DrBusinessSwitch>lambdaQuery()
                .eq(DrBusinessSwitch::getUcDoctorId, ucDoctorId)
                .in(DrBusinessSwitch::getBusniessType, DoctorConstants.DR_BUSINESS_INCOME_REMIND));
        switchVO.setIncomeReminderSwitch(Optional.ofNullable(businessSwitch).map(DrBusinessSwitch::getSwitchStatus).orElse(DoctorConstants.DR_BUSINESS_SWITCH_OPEN));
        return switchVO;
    }
}