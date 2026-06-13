package com.drstrong.health.assistant.dao;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.entity.AdSubTaskRecord;
import com.drstrong.health.assistant.entity.RequireFollowRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RequireFollowRecordDao extends BaseMapper<RequireFollowRecord>{
    int deleteByPrimaryKey(Long id);

    int insertSelective(RequireFollowRecord record);

    RequireFollowRecord selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(RequireFollowRecord record);

    int updateByPrimaryKey(RequireFollowRecord record);
}