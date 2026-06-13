package com.drstrong.health.uaa.mapper;

import com.drstrong.health.uaa.domain.ChCooperativeHospital;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 合作医院账户信息表 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-04-09
 */
public interface ChCooperativeHospitalMapper extends BaseMapper<ChCooperativeHospital> {
    ChCooperativeHospital selectByUserName(String username);
}
