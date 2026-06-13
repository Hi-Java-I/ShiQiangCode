package com.drstrong.health.cure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.cure.entity.BsUserInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 医药代表-基础信息
 */
@Mapper
public interface BsUserInfoMapper extends BaseMapper<BsUserInfoEntity > {


    BsUserInfoEntity findBdByDoctor(@Param("doctorId") Long doctorId);
}
