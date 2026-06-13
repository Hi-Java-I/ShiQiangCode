package com.drstrong.health.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.order.dao.mybatis.OmsOrderIncomeSnapshotMapper;
import com.drstrong.health.order.model.entity.OmsOrderIncomeSnapshotDO;
import com.drstrong.health.order.service.IOmsOrderIncomeSnapshotService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 订单收入快照 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2024-01-06
 */
@Service
@Slf4j
public class OmsOrderIncomeSnapshotServiceImpl extends ServiceImpl<OmsOrderIncomeSnapshotMapper, OmsOrderIncomeSnapshotDO> implements IOmsOrderIncomeSnapshotService {

    @Override
    public boolean save(OmsOrderIncomeSnapshotDO entity) {
        if (null == entity) {
            return false;
        }
        return super.save(entity);
    }

    @Override
    public List<OmsOrderIncomeSnapshotDO> getOmsOrderIncomeByOrderSns(List<String> orderSns) {
        if (CollectionUtils.isEmpty(orderSns)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OmsOrderIncomeSnapshotDO> queryWrapper = new LambdaQueryWrapper<OmsOrderIncomeSnapshotDO>()
                .in(OmsOrderIncomeSnapshotDO::getOrderSn, orderSns)
                .ne(OmsOrderIncomeSnapshotDO::getProprietor, 0)
                .eq(OmsOrderIncomeSnapshotDO::getDelFlag, DelFlagEnum.NO.getValue());
        return baseMapper.selectList(queryWrapper);
    }
}
