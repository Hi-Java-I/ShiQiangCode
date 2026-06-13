package com.naiterui.ehp.bs.doctor.service.cooperation.hospital.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.naiterui.ehp.bs.doctor.dao.cooperation.hospital.CooperationHospitalDataConfigDao;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDataConfigDO;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalDataConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/28
 * Time: 15:51
 * @author Administrator
 */
@Slf4j
@Service
public class CooperationHospitalDataConfigServiceImpl extends ServiceImpl<CooperationHospitalDataConfigDao, CooperationHospitalDataConfigDO> implements CooperationHospitalDataConfigService {

    @Override
    public List<CooperationHospitalDataConfigDO> getCooperationHospitalDataConfigList(Integer useType, Integer configType) {
        LambdaQueryWrapper<CooperationHospitalDataConfigDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalDataConfigDO>()
                .eq(CooperationHospitalDataConfigDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CooperationHospitalDataConfigDO::getUseType, useType)
                .eq(CooperationHospitalDataConfigDO::getConfigType, configType);
        return this.baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<CooperationHospitalDataConfigDO> getCooperationHospitalDataConfigList(List<Long> configIdList, List<Long> departmentIdList, Integer configType) {

        LambdaQueryWrapper<CooperationHospitalDataConfigDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalDataConfigDO>()
                .eq(CooperationHospitalDataConfigDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CooperationHospitalDataConfigDO::getConfigType, configType)
                .in(CooperationHospitalDataConfigDO::getConfigId, configIdList);
        if(CollectionUtils.isNotEmpty(departmentIdList)){
            queryWrapper.in(CooperationHospitalDataConfigDO::getDepartmentId, departmentIdList);
        }
        return this.baseMapper.selectList(queryWrapper);
    }

    /**
     *
     * @param configIdList 配置id集合
     * @param departmentIdList 科室Id集合
     * @param useType 配置使用状态
     * @param configType 合作类型
     */
    @Override
    public void updateHospitalDataConfig(List<Long> configIdList, List<Long> departmentIdList, Long ucUserId, Integer useType, Integer configType){
        LambdaUpdateWrapper<CooperationHospitalDataConfigDO> updateWrapper = new LambdaUpdateWrapper<CooperationHospitalDataConfigDO>()
                .in(CooperationHospitalDataConfigDO::getConfigId, configIdList)
         .set(CooperationHospitalDataConfigDO::getUseType, useType)
         .set(CooperationHospitalDataConfigDO::getChangedBy, ucUserId)
         .eq(CooperationHospitalDataConfigDO::getConfigType, configType);
         if(CollectionUtils.isNotEmpty(departmentIdList)){
             updateWrapper.in(CooperationHospitalDataConfigDO::getDepartmentId, departmentIdList);
         }
         this.update(updateWrapper);
    }

}
