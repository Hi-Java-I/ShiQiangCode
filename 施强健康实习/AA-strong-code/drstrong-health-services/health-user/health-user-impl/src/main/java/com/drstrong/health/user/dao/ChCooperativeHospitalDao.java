package com.drstrong.health.user.dao;

import com.drstrong.health.user.entity.ChCooperativeHospitalEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 合作医院账户信息表 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-04-11
 */
public interface ChCooperativeHospitalDao extends BaseMapper<ChCooperativeHospitalEntity> {
    ChCooperativeHospitalEntity selectByUcUserId(Long ucUserId);

    ChCooperativeHospitalEntity selectByUserName(String username);
}
