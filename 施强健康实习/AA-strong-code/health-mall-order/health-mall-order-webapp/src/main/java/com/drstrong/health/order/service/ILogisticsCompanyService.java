package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.order.dao.mysql.LogisticsCompanyDO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 物流公司 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
public interface ILogisticsCompanyService extends IService<LogisticsCompanyDO> {

    LogisticsCompanyDO getLogisticsCompanyById(Long id);

    List<LogisticsCompanyDO> getLogisticsCompanyByIds(Set<Long> ids);

    Map<Long, String> getAllIdAndCodeMap();

}
