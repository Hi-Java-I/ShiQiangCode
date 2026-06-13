package com.drstrong.health.uaa.mapper;

import com.drstrong.health.uaa.domain.BsUserInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.lettuce.core.dynamic.annotation.Param;

/**
 * <p>
 * 医药代表-基础信息 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-02
 */
public interface BsUserInfoMapper extends BaseMapper<BsUserInfo> {
    Integer selectAccountStatusByErpId(@Param("erpId") String erpId);

    BsUserInfo selectUcUserByErpId(@Param("erpId") String erpId);

    Integer updateCompanyIdById(@Param("id") Long id, @Param("companyId") Long companyId);

    String selectErpIdByUcUserId(@Param("ucUserId")Long ucUserId);

    BsUserInfo selectUcUserByUcUserId(@Param("ucUserId") Long ucUserId);
}
