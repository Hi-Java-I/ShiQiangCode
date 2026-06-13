package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.entity.DaWorkOrderRelationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 医生助手工单关联乐桃工单系统
 * 
 * @author qiaojie
 * @email qiaojie@cnstrong.cn
 * @date 2022-07-25 10:38:44
 */
//@Mapper
public interface DaWorkOrderRelationDao extends BaseMapper<DaWorkOrderRelationEntity> {

    Long findHealthWorkOrderId(@Param("letaoWorkOrderId") Long letaoWorkOrderId);

    Long findLetaoWorkOrderId(@Param("healthWorkOrderId") Long healthWorkOrderId);


}
