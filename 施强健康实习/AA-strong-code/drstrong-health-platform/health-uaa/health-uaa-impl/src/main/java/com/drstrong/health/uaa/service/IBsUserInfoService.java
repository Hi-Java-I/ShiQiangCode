package com.drstrong.health.uaa.service;

import com.drstrong.health.uaa.domain.BsUserInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 医药代表-基础信息 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-02
 */
public interface IBsUserInfoService extends IService<BsUserInfo> {
    /**
     * 根据ERP_ID判断是否离职
     * @param erpId
     * @return
     */
    Boolean isResignedByErpId(String erpId);

    BsUserInfo selectUcUserByErpId(String erpId);

    Integer updateCompanyIdById(Long id, Long companyId);
}
