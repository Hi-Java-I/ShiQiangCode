package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.entity.BusinessCalculateResultEntity;
import com.drstrong.health.assistant.model.request.dataStatistics.CalculateResultQuery;
import com.drstrong.health.assistant.model.response.BusinessCalculateResultVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Author: zsy
 * @Date: 2024/9/3 9:19
 */
@Mapper
public interface BusinessCalculateResultMapper extends BaseMapper<BusinessCalculateResultEntity> {

    IPage<BusinessCalculateResultVo> pageServiceList(Page<BusinessCalculateResultVo> page, @Param("query") CalculateResultQuery query);

    IPage<BusinessCalculateResultVo> pageBenefitAmount(Page<BusinessCalculateResultVo> page, @Param("query") CalculateResultQuery query);

}
