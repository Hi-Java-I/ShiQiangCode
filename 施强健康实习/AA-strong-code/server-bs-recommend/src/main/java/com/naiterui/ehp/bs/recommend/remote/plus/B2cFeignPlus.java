package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.drstrong.health.common.dto.postsale.PrescriptionPostsaleInfoDTO;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bs.recommend.remote.IB2cFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/11/15
 */
@Component
@Slf4j
public class B2cFeignPlus {

    @Resource
    private IB2cFeignClient ib2cFeignClient;

    public Set<Long> querySkuIsAgreementBySkuIds(Set<Long> skuIds) {
        log.info("查询skuIds中协定方skuId, param:{}", skuIds);
        if (CollectionUtil.isEmpty(skuIds)) {
            return Sets.newHashSet();
        }
        Set<Long> agreementIds = Sets.newHashSet();
        try {
            agreementIds = ib2cFeignClient.querySkuIsAgreementBySkuIds(skuIds);
            log.info("查询skuIds中协定方skuId结果, response:{}", agreementIds);
        } catch (Exception e) {
            log.info("查询协定方skuId失败", e);
        }
        return agreementIds;
    }

    public List<PrescriptionPostsaleInfoDTO> querySkuIsAgreementBySkuIds(Long recomId) {
        log.info("查询处方售后信息, recomId:{}", recomId);
        if (ObjectUtil.isNull(recomId)) {
            return Collections.emptyList();
        }
        List<PrescriptionPostsaleInfoDTO> postsaleInfoList = new ArrayList<>();
        try {
            postsaleInfoList = ib2cFeignClient.getPrescriptionPostsaleInfo(recomId);
            log.info("查询处方售后信息结果, response:{}", JSONArray.toJSON(postsaleInfoList));
        } catch (Exception e) {
            log.info("查询处方售后信息结果", e);
        }
        return postsaleInfoList;
    }
}
