package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.BusinessCalculateResultEntity;
import com.drstrong.health.assistant.model.request.dataStatistics.CalculateResultQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.model.response.BusinessCalculateResultVo;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/9/3 9:35
 */
public interface BusinessCalculateResultService extends IService<BusinessCalculateResultEntity> {

    List<BusinessCalculateResultVo> pageServiceList(Page page, CalculateResultQuery query);

    List<BusinessCalculateResultVo> pageBenefitAmount(Page page, CalculateResultQuery query);
}
