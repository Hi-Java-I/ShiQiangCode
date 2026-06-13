package com.naiterui.ehp.bs.cms.modules.user.service;

import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;

/**
 * <p>
 * 财务人员信息表 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-28
 */
public interface ITreasurerService {
    ResponseEntity<Void> add(String erpId, Integer accountStatus);
}
