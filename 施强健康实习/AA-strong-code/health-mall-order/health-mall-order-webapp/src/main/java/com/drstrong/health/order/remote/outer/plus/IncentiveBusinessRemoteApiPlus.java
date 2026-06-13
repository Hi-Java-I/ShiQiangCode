package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.product.model.request.sku.QueryRecommendPolicyResponse;
import com.drstrong.health.product.model.response.incentive.SkuPolicyDetailVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.incentive.IncentiveBusinessRemoteApi;
import com.drstrong.health.product.remote.api.incentive.IncentiveManageRemoteApi;
import com.drstrong.health.product.remote.model.request.incentive.QueryAgreementSkuPolicyRequest;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/1/6 14:23
 */
@Slf4j
@Component
public class IncentiveBusinessRemoteApiPlus {
    @Resource
    private IncentiveBusinessRemoteApi incentiveBusinessRemoteApi;

    @Resource
    private IncentiveManageRemoteApi incentiveManageRemoteApi;

    @Value("${order.income.salesOfPropertyOwners:产权人销售收益}")
    public String incomeFromSalesOfPropertyOwners;

    @Value("${order.income.salesOfNonPropertyOwners:非产权人销售收益}")
    public String incomeFromSalesOfNonPropertyOwners;

    @Value("${order.income.rightIncomeOfPropertyOwner:产权人产权收益}")
    public String propertyRightIncomeOfPropertyOwner;


    public List<SkuPolicyDetailVO> listAgreementSkuPolicy(QueryAgreementSkuPolicyRequest agreementSkuPolicyRequestList) {
        if (null == agreementSkuPolicyRequestList) {
            return Lists.newArrayList();
        }
        return listAgreementSkuPolicy(Collections.singletonList(agreementSkuPolicyRequestList));
    }


    public List<SkuPolicyDetailVO> listAgreementSkuPolicy(List<QueryAgreementSkuPolicyRequest> agreementSkuPolicyRequestList) {
        if (CollUtil.isEmpty(agreementSkuPolicyRequestList)) {
            return Lists.newArrayList();
        }

        try {
            ResultVO<List<SkuPolicyDetailVO>> result = incentiveBusinessRemoteApi.listAgreementSkuPolicy(agreementSkuPolicyRequestList);
            if (null != result && result.isSuccess()) {
                log.info("获取政策成功 param:{}, result:{}", agreementSkuPolicyRequestList, result);
                return result.getData();
            } else {
                log.error("获取政策失败 param:{}, result:{}", agreementSkuPolicyRequestList, result);
            }
        } catch (Exception e) {
            log.error("获取政策失败 param:{}", agreementSkuPolicyRequestList, e);
        }
        return Lists.newArrayList();
    }

    public SkuPolicyDetailVO queryAgreementSkuPolicy(String skuCode, Long agencyId, Long storeId) {
        if (StrUtil.isEmpty(skuCode) || ObjectUtil.isNull(agencyId)) {
            return null;
        }
        try {
            ResultVO<SkuPolicyDetailVO> result = incentiveManageRemoteApi.queryAgreementSkuPolicy(skuCode, agencyId, storeId);
            if (null != result && result.isSuccess()) {
                log.info("获取政策成功 skuCode:{},agencyId:{},storeId:{},result:{}", skuCode, agencyId, storeId, result);
                return result.getData();
            } else {
                log.error("获取政策失败 skuCode:{},agencyId:{},storeId:{},result:{}", skuCode, agencyId, storeId, result);
            }
        } catch (Exception e) {
            log.error("获取政策失败 skuCode:{},agencyId:{},storeId:{},e:{}", skuCode, agencyId, storeId, e);
        }
        return null;
    }

    public List<QueryRecommendPolicyResponse> queryRecommendPolicy(Set<Long> policyIds){
        if (CollUtil.isEmpty(policyIds)) {
            log.info("批量查询处方的政策信息 policyIds为空");
            return Lists.newArrayList();
        }
        try {
            ResultVO<List<QueryRecommendPolicyResponse>> result = incentiveManageRemoteApi.queryRecommendPolicy(policyIds);
            if (null != result && result.isSuccess()) {
                log.info("批量查询处方的政策信息 param:{}, result:{}", policyIds, result);
                return result.getData();
            } else {
                log.error("批量查询处方的政策信息 param:{}, result:{}", policyIds, result);
            }
        } catch (Exception e) {
            log.error("批量查询处方的政策信息 param:{}", policyIds, e);
        }
        return Lists.newArrayList();
    }
}
