package com.drstrong.health.uaa.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.uaa.domain.Treasurer;

/**
 * <p>
 * 财务人员信息表 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-24
 */
public interface ITreasurerService extends IService<Treasurer> {
    Treasurer selectByErpId(String erpId);
}
