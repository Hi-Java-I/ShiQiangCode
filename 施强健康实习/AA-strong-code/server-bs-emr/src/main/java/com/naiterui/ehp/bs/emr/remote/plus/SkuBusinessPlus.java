package com.naiterui.ehp.bs.emr.remote.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.SkuBusinessRemoteApi;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2024/4/3 14:52
 */
@Service
@Slf4j
public class SkuBusinessPlus {
    @Resource
    SkuBusinessRemoteApi skuBusinessRemoteApi;

    /**
     * 根据处方类型，agencyId等信息，查询sku详细信息
     *
     * @author liuqiuyi
     * @date 2024/4/3 15:01
     */
    public List<ProductDetailInfoDTO> queryProductDetailsByAgencySku(List<QueryAgencySkuRequest> queryAgencySkuRequestList) {
        if (CollectionUtil.isEmpty(queryAgencySkuRequestList)) {
            return Lists.newArrayList();
        }
        try {
            ResultVO<List<ProductDetailInfoDTO>> listResultVO = skuBusinessRemoteApi.queryProductDetailsByAgencySku(queryAgencySkuRequestList);
            if (ObjectUtil.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("调用product服务获取商品数据返回失败，请求参数为：{}，返回值为：{}", JSONUtil.toJsonStr(queryAgencySkuRequestList), JSONUtil.toJsonStr(listResultVO));
            } else {
                return listResultVO.getData();
            }
        } catch (Exception e) {
            log.error("调用product服务获取商品数据异常，请求参数为：{}", JSONUtil.toJsonStr(queryAgencySkuRequestList), e);
        }
        return Lists.newArrayList();
    }
}
