package com.drstrong.health.assistant.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.BusinessCalculateResultMapper;
import com.drstrong.health.assistant.entity.BusinessCalculateResultEntity;
import com.drstrong.health.assistant.model.request.dataStatistics.CalculateResultQuery;
import com.drstrong.health.assistant.model.response.BusinessCalculateResultVo;
import com.drstrong.health.assistant.service.BusinessCalculateResultService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/9/3 9:36
 */
@Service
public class BusinessCalculateResultServiceImpl extends ServiceImpl<BusinessCalculateResultMapper, BusinessCalculateResultEntity> implements BusinessCalculateResultService {

    @Value("${bigData.ck.performance.management.database:performance_management}")
    private String performanceManagementDatabase;
    @Value("${bigData.ck.work.order.database:letao_work_order_20_82}")
    private String bigDataWorkOrderDatabase;
    @Value("${bigData.ck.ehp}")
    private String bigDataEhpDatabase;
    @Value("${bigData.ck.mall.postsale.database:mall_postsale_0_84}")
    private String bigDataMallPostsaleDatabase;
    @Value("${bigData.ck.mall.order.database:mall_order_0_84}")
    private String bigDataMallOrderDatabase;

    @Override
    @DS("clickhouse")
    public List<BusinessCalculateResultVo> pageServiceList(Page page, CalculateResultQuery query) {
        setDatabase(query);
        IPage iPage = baseMapper.pageServiceList(page, query);
        return iPage.getRecords();
    }

    @Override
    @DS("clickhouse")
    public List<BusinessCalculateResultVo> pageBenefitAmount(Page page, CalculateResultQuery query) {
        setDatabase(query);
        IPage<BusinessCalculateResultVo> businessCalculateResultVoPage = baseMapper.pageBenefitAmount(page, query);
        return businessCalculateResultVoPage.getRecords();
    }


    private void setDatabase(CalculateResultQuery query) {
        query.setDigDataCalculateResultDatabase(performanceManagementDatabase);
        query.setDigDataWorkOrderDatabase(bigDataWorkOrderDatabase);
        query.setDigDataEhpDatabase(bigDataEhpDatabase);
        query.setBigDataMallOrderDatabase(bigDataMallOrderDatabase);
        query.setBigDataMallPostsaleDatabase(bigDataMallPostsaleDatabase);
    }
}
