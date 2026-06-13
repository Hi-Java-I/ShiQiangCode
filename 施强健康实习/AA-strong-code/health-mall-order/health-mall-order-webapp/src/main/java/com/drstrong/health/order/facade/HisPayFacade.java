package com.drstrong.health.order.facade;

import com.drstrong.health.order.model.response.order.RecommDetailResponse;

import java.util.List;
import java.util.Set;

/**
 * 移动医保支付需要
 *
 * @author liuqiuyi
 * @date 2023/9/26 11:05
 */
public interface HisPayFacade {

    /**
     * 查询西药的处方详情
     * <p/>移动医保支付需要
     *
     * @author liuqiuyi
     * @date 2023/9/26 11:08
     */
    List<RecommDetailResponse> queryWesternRecommDetail(Set<String> westernOrderParentSnList);
}
