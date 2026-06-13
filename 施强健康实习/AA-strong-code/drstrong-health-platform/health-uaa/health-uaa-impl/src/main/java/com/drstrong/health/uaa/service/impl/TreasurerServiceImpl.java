package com.drstrong.health.uaa.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.uaa.domain.Treasurer;
import com.drstrong.health.uaa.mapper.TreasurerMapper;
import com.drstrong.health.uaa.service.ITreasurerService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 财务人员信息表 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-24
 */
@Service
public class TreasurerServiceImpl extends ServiceImpl<TreasurerMapper, Treasurer> implements ITreasurerService {

    @Override
    public Treasurer selectByErpId(String erpId) {
        Ensure.that(erpId).isNotNullOrEmpty().orThrowBusinessException("erpId不能为空！");
        return getBaseMapper().selectByErpId(erpId);
    }
}
