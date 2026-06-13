package com.drstrong.health.user.dao;

import com.drstrong.health.user.entity.UcLoginInfoEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author Mars
 * @description
 * @date 2021-08-31 21:12:32
 */
@Mapper
public interface UcLoginInfoDao extends BaseMapper<UcLoginInfoEntity> {

    void deleteUcLoginInfo();
	
}
