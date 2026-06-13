package com.drstrong.health.order.dao.mybatis;

import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import com.drstrong.health.order.dao.mysql.DepositOrderInfoDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 进销存订单信息 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-25
 */
public interface DepositOrderInfoMapper extends CustomBaseMapper<DepositOrderInfoDO> {

    List<DepositOrderInfoDO> getConfirmDepositOrderInfo(@Param("storeId") Long storeId);

}
