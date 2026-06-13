package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.cure.entity.ServicePayInfo;

import java.util.List;

/**
 * <p>
 * 支付信息表 服务类
 * </p>
 *
 * @author xushaohua
 * @since 2021-10-12
 */
public interface IServicePayInfoService extends IService<ServicePayInfo> {

    List<ServicePayInfo> queryByOrderSn(List<String> orderSns);

}
