package com.naiterui.ehp.bs.doctor.service.cooperation.hospital.impl;

import cn.strong.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.naiterui.ehp.bs.doctor.dao.cooperation.hospital.CooperationHospitalUserAuthDataConfigDao;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalUserAuthDataConfigDO;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalUserAuthDataConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/28
 * Time: 14:32
 *
 * @author Administrator
 */
@Slf4j
@Service
public class CooperationHospitalUserAuthDataConfigServiceImpl extends ServiceImpl<CooperationHospitalUserAuthDataConfigDao, CooperationHospitalUserAuthDataConfigDO> implements CooperationHospitalUserAuthDataConfigService {

    @Override
    public List<CooperationHospitalUserAuthDataConfigDO> getUserAuthDataConfigList(Long ucUserId) {
        LambdaQueryWrapper<CooperationHospitalUserAuthDataConfigDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalUserAuthDataConfigDO>()
                .eq(CooperationHospitalUserAuthDataConfigDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CooperationHospitalUserAuthDataConfigDO::getUcUserId, ucUserId);
        return this.baseMapper.selectList(queryWrapper);
    }

    @Override
    public void deleteUserAuthDataConfig(Long loginUserId, List<Long> ucUserIdList) {
        LambdaUpdateWrapper<CooperationHospitalUserAuthDataConfigDO> updateWrapper = new LambdaUpdateWrapper<CooperationHospitalUserAuthDataConfigDO>()
                .set(CooperationHospitalUserAuthDataConfigDO::getDelFlag, DelFlagEnum.YES.getValue())
                .set(CooperationHospitalUserAuthDataConfigDO::getChangedBy, loginUserId)
                .in(CooperationHospitalUserAuthDataConfigDO::getUcUserId, ucUserIdList);
        this.baseMapper.update(null, updateWrapper);
    }

    @Override
    public List<CooperationHospitalUserAuthDataConfigDO> getUserAuthDataConfigList(List<Long> ucUserIdList) {
        LambdaQueryWrapper<CooperationHospitalUserAuthDataConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CooperationHospitalUserAuthDataConfigDO::getDelFlag, DelFlagEnum.NO.getValue());
        queryWrapper.in(CooperationHospitalUserAuthDataConfigDO::getUcUserId, ucUserIdList);
        return this.baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<CooperationHospitalUserAuthDataConfigDO> getUserAuthDataConfigList(List<Integer> configTypeList, List<Long> configIdList) {
        LambdaQueryWrapper<CooperationHospitalUserAuthDataConfigDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalUserAuthDataConfigDO>()
                .eq(CooperationHospitalUserAuthDataConfigDO::getDelFlag, DelFlagEnum.NO.getValue())
                .in(CooperationHospitalUserAuthDataConfigDO::getConfigType, configTypeList);
        if (CollectionUtils.isNotEmpty(configIdList)) {
            queryWrapper.in(CooperationHospitalUserAuthDataConfigDO::getConfigId, configIdList);
        }
        return this.baseMapper.selectList(queryWrapper);
    }
}
