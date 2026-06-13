package com.drstrong.health.uaa.service.impl;

import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.uaa.domain.ChCooperativeHospital;
import com.drstrong.health.uaa.mapper.ChCooperativeHospitalMapper;
import com.drstrong.health.uaa.service.IChCooperativeHospitalService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 合作医院账户信息表 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-04-09
 */
@Service
@Slf4j
public class ChCooperativeHospitalServiceImpl extends ServiceImpl<ChCooperativeHospitalMapper, ChCooperativeHospital> implements IChCooperativeHospitalService {

    @Override
    public ChCooperativeHospital selectByUserName(String userName) {
        Ensure.that(userName).isNotNullOrEmpty().orThrowBusinessException("用户名不能为空");
        return getBaseMapper().selectByUserName(userName);
    }
}
