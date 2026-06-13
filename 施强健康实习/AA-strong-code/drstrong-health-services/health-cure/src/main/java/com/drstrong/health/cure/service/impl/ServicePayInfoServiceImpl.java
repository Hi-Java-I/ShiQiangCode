package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.CureConsultOrder;
import com.drstrong.health.cure.entity.ServicePayInfo;
import com.drstrong.health.cure.mapper.ServicePayInfoMapper;
import com.drstrong.health.cure.service.IServicePayInfoService;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 支付信息表 服务实现类
 * </p>
 *
 * @author xushaohua
 * @since 2021-10-12
 */
@Service
public class ServicePayInfoServiceImpl extends ServiceImpl<ServicePayInfoMapper, ServicePayInfo> implements IServicePayInfoService {

    @Override
    public List<ServicePayInfo> queryByOrderSn(List<String> orderSns) {
        if (CollUtil.isEmpty(orderSns)) {
            return Lists.newArrayList();
        }

        LambdaQueryWrapper<ServicePayInfo> queryWrapper = Wrappers.<ServicePayInfo>lambdaQuery()
                .in(ServicePayInfo::getOrderSn, orderSns);
        return list(queryWrapper);
    }
}
