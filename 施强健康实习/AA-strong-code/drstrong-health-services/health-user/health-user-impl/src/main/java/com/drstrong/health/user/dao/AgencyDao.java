package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.AgencyEntity;

import java.util.List;

/**
 * @ClassName: I
 * @Author:fant
 * @Description: 机构的dao
 * @Date:Create in 15:25 2022/9/20
 * @version: v1.0临税
 */
public interface AgencyDao extends BaseMapper<AgencyEntity> {

    List<AgencyEntity> selectAllAgency();
}
