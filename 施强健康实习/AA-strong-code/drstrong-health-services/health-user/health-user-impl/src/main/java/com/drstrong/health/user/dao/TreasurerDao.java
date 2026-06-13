package com.drstrong.health.user.dao;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.TreasurerEntity;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 财务人员信息表 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-24
 */
public interface TreasurerDao extends BaseMapper<TreasurerEntity> {
    TreasurerEntity selectByErpId(@Param("erpId") String erpId);

    Integer updateAccountStatus(@Param("ucUserId") Long ucUserId, @Param("accountStatus") Integer accountStatus);

    TreasurerEntity selectByUcUserId(@Param("ucUserId") Long ucUserId);
}
