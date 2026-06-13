package com.naiterui.ehp.bs.doctor.service.cooperation.hospital.impl;

import cn.strong.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.naiterui.ehp.bs.doctor.dao.cooperation.hospital.CooperationHospitalCockpitsShowConfigDao;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalCockpitsShowConfigDO;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalCockpitsShowConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/28
 * Time: 16:39
 * @author Administrator
 */
@Slf4j
@Service
public class CooperationHospitalCockpitsShowConfigServiceImpl extends ServiceImpl<CooperationHospitalCockpitsShowConfigDao, CooperationHospitalCockpitsShowConfigDO> implements CooperationHospitalCockpitsShowConfigService {

    /**
     * 根据配置id集合查询对应的配置列表
     * @param configIdList
     * @return List<CooperationHospitalCockpitsShowConfigDO>
     */
    @Override
    public List<CooperationHospitalCockpitsShowConfigDO> getCooperationHospitalCockpitsShowConfigList(List<Long> configIdList, List<Long> departmentIdList, Integer hasCooperation){
        LambdaQueryWrapper<CooperationHospitalCockpitsShowConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(CooperationHospitalCockpitsShowConfigDO::getConfigId,configIdList);
        if(CollectionUtils.isNotEmpty(departmentIdList)){
            queryWrapper.in(CooperationHospitalCockpitsShowConfigDO::getDepartmentId,departmentIdList);
        }

        if(Objects.nonNull(hasCooperation)) {
            //特殊条件判断，只查询数据库中未合作的数据(数据库中同一个configId可能存在多条记录)
            queryWrapper.eq(CooperationHospitalCockpitsShowConfigDO::getHasCooperation, hasCooperation);
        }
        queryWrapper.eq(CooperationHospitalCockpitsShowConfigDO::getDelFlag, DelFlagEnum.NO.getValue());
        return this.baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<CooperationHospitalCockpitsShowConfigDO> getCooperationHospitalCockpitsShowConfigList(List<Long> configIdList) {
        LambdaQueryWrapper<CooperationHospitalCockpitsShowConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(CooperationHospitalCockpitsShowConfigDO::getConfigId,configIdList);
        queryWrapper.eq(CooperationHospitalCockpitsShowConfigDO::getDelFlag, DelFlagEnum.NO.getValue());
        return this.baseMapper.selectList(queryWrapper);
    }

    @Override
    public void deleteCooperationHospitalCockpits(List<Long> idList) {
        LambdaUpdateWrapper<CooperationHospitalCockpitsShowConfigDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(CooperationHospitalCockpitsShowConfigDO::getId,idList);
        updateWrapper.set(CooperationHospitalCockpitsShowConfigDO::getDelFlag, DelFlagEnum.YES.getValue());
        this.baseMapper.update(null, updateWrapper);
    }

    @Override
    public void deleteCooperationHospitalCockpits(List<Long> configIdList, List<Long> departmentIdList, Integer configType) {
        LambdaUpdateWrapper<CooperationHospitalCockpitsShowConfigDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(CooperationHospitalCockpitsShowConfigDO::getConfigId,configIdList);
        if(CollectionUtils.isNotEmpty(departmentIdList)){
            updateWrapper.in(CooperationHospitalCockpitsShowConfigDO::getDepartmentId,departmentIdList);
        }
        updateWrapper.eq(CooperationHospitalCockpitsShowConfigDO::getConfigType, configType);
        updateWrapper.set(CooperationHospitalCockpitsShowConfigDO::getDelFlag, 1);
        baseMapper.update(null, updateWrapper);
    }
}
