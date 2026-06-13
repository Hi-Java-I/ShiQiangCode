package com.naiterui.ehp.bs.cms.modules.active.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.active.entity.UserActive;
import com.naiterui.ehp.bs.cms.modules.active.mapper.ActiveMapper;
import com.naiterui.ehp.bs.cms.modules.active.service.UserActiveService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zws
 */
@Service
@DS(DsName.EHP)
public class UserActiveServiceImpl extends ServiceImpl<ActiveMapper, UserActive> implements UserActiveService {
    @Override
    public void getUserActiveByActive(UserActive userActive) {
        LambdaQueryWrapper<UserActive> userActiveLambdaQueryWrapper = Wrappers.<UserActive>lambdaQuery()
                .eq(userActive.getStatDate() != null, UserActive::getStatDate, userActive.getStatDate())
                .eq(userActive.getActiveType() != null, UserActive::getActiveType, userActive.getActiveType())
                .eq(userActive.getPlatformType() != null, UserActive::getPlatformType, userActive.getPlatformType());
        List<UserActive> userActiveList = this.baseMapper.selectList(userActiveLambdaQueryWrapper);
        if (!userActiveList.isEmpty()) {
            BeanUtils.copyProperties(userActiveList.get(0), userActive);
        }
    }
}
