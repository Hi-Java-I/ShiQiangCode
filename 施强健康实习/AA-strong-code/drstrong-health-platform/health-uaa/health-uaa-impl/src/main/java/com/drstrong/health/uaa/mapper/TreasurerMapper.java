package com.drstrong.health.uaa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.uaa.domain.Treasurer;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 财务人员信息表 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-24
 */
public interface TreasurerMapper extends BaseMapper<Treasurer> {
    Treasurer selectByErpId(@Param("erpId") String erpId);
}
