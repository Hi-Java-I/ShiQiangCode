package com.drstrong.health.order.service.impl;

import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.drstrong.health.order.dao.mybatis.OrderChinesePrescriptionMapper;
import com.drstrong.health.order.dao.mysql.OrderChinesePrescriptionDO;
import com.drstrong.health.order.service.IOrderChinesePrescriptionService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 订单扩展表：订单包含的西药/中药/健康辅助方信息主表扩展的中药类型订单明细表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Service
public class OrderChinesePrescriptionServiceImpl extends CustomServiceImpl<OrderChinesePrescriptionMapper, OrderChinesePrescriptionDO> implements IOrderChinesePrescriptionService {

}
