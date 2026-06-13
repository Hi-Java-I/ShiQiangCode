package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.product.RecommendSkuRequest;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.b2c.SkuDetailBO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.domain.PrescriptionsStatistic;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.config.HealthMallConfig;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionsStatisticMapper;
import com.naiterui.ehp.bs.recommend.remote.IB2cFeignClient;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendService;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionsStatisticService;
import com.naiterui.ehp.bs.recommend.vo.recom.SkuAmountVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 处方药品统计排序表
 *
 * @author xushaohua
 * @date 2021-11-01 16:50:20
 */
@Service
@Slf4j
public class PrescriptionsStatisticServiceImpl extends ServiceImpl<PrescriptionsStatisticMapper, PrescriptionsStatistic>
        implements IPrescriptionsStatisticService {

    @Autowired
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Autowired
    private IB2cFeignClient b2cFeignClient;

    @Autowired
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Resource
    HealthMallConfig healthMallConfig;

    @Override
    @Transactional
    public void prescriptionsStatistic() throws BusinessException {
        log.info("开始定时任务处理sku statistic info");
        long begin = System.currentTimeMillis();

        // 查询桐庐所有sku以及海南所有sku
        List<Long> tlSkuIds = prescriptionRecommendService.getAllEffectiveSkuIdsByAgencyId(AgencyContant.TONGLU_AGENCY);
        List<Long> hnSkuIds = prescriptionRecommendService.getAllEffectiveSkuIdsByAgencyId(AgencyContant.HAINAN_AGENCY);
        log.info("从推荐处方模板详情查询到桐庐sku总数{}, 海南sku总数{}, 桐庐skuIds={}, 海南skuIds={}"
                , tlSkuIds.size(), hnSkuIds.size(), tlSkuIds, hnSkuIds);

        // 查询不同库房的库存分别统计  e_inventory  p_pharmacy_goods
/*        List<SkuDetailBO> skuDetails = new ArrayList<>();
        tlSkuIds.forEach(i -> skuDetails.add(new SkuDetailBO().setSkuId(i).setAgencyId(AgencyContant.TONGLU_AGENCY)));
        hnSkuIds.forEach(i -> skuDetails.add(new SkuDetailBO().setSkuId(i).setAgencyId(AgencyContant.HAINAN_AGENCY)));
        long b2cBegin = System.currentTimeMillis();
        log.info("b2c getSkuDetailsList param.size:{}", skuDetails.size());*/
        List<SkuDetailBO> skuDetailsList = Lists.newArrayList();
        if (healthMallConfig.getRecommendAddToMallCart()) {
            if (CollectionUtil.isNotEmpty(tlSkuIds)) {
                List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
                for (Long tlSkuId : tlSkuIds) {
                    recommendSkuInfoList.add(RecommendSkuInfo.builder().skuId(tlSkuId).build());
                }
                RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                        .agencyId(AgencyContant.TONGLU_AGENCY)
                        .recommendSkuInfoList(recommendSkuInfoList).build();
                skuDetailsList.addAll(productBussinessRemoteApi.getSkuDetailsList(recommendSkuRequest).getData());
            }
            if (CollectionUtil.isNotEmpty(hnSkuIds)) {
                List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
                for (Long hnSkuId : hnSkuIds) {
                    recommendSkuInfoList.add(RecommendSkuInfo.builder().skuId(hnSkuId).build());
                }
                RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                        .agencyId(AgencyContant.HAINAN_AGENCY)
                        .recommendSkuInfoList(recommendSkuInfoList).build();
                skuDetailsList.addAll(productBussinessRemoteApi.getSkuDetailsList(recommendSkuRequest).getData());
            }
        } else {
            List<SkuDetailBO> skuDetails = new ArrayList<>();
            tlSkuIds.forEach(i -> skuDetails.add(new SkuDetailBO().setSkuId(i).setAgencyId(AgencyContant.TONGLU_AGENCY)));
            hnSkuIds.forEach(i -> skuDetails.add(new SkuDetailBO().setSkuId(i).setAgencyId(AgencyContant.HAINAN_AGENCY)));
            skuDetailsList = b2cFeignClient.getSkuDetailsList(skuDetails);
        }
        //log.info("b2c getSkuDetailsList 耗时：{}ms, response:{}",(System.currentTimeMillis() - b2cBegin), skuDetailsList);
        if (CollectionUtils.isEmpty(skuDetailsList)) {
            log.error("获取商品数据异常");
            throw new BusinessException(ExceptionCodes.GET_SKU_DETAIL_ERROR);
        }

        // 查询全平台总开具次数  不区分海南桐庐
        Set<Long> allSkuIds = skuDetailsList.stream().map(SkuDetailBO::getSkuId).collect(Collectors.toSet());
        List<SkuAmountVO> skuAmount = prescriptionRecommendService.getAllSkuAmount(allSkuIds);
        Map<Long, Integer> skuIdToAmountMap = skuAmount.stream()
                .collect(Collectors.toMap(SkuAmountVO::getSkuId, SkuAmountVO::getAmount));

        List<PrescriptionsStatistic> statistics = new ArrayList<>();
        for (SkuDetailBO bo : skuDetailsList) {
            // 过滤已下架的部分  以及库存为0的部分
            if (bo.getStatus() == 0 || bo.getStock() == 0) {
                log.info("过滤已下架或者库存为0的sku={}", bo);
                continue;
            }
            PrescriptionsStatistic statistic = new PrescriptionsStatistic();
            statistic.setSkuId(bo.getSkuId()).setAgencyId(bo.getAgencyId())
                    .setAmount(skuIdToAmountMap.getOrDefault(bo.getSkuId(), 0))
                    .setPrice(bo.getPrice()).setSkuImage(bo.getSkuImage())
                    .setSkuName(bo.getSkuName()).setStock(bo.getStock())
                    .setSpecialMedication(bo.getSpecialMedication())
                    .setSpec(bo.getSpec()).setProductId(bo.getProductId())
                    .setCompany(bo.getCompany()).setRecommendFlag(bo.getRecommendFlag())
                    .setUsageDosage(bo.getUsageDosage()).setNmpaType(bo.getNmpaType());
            statistics.add(statistic);
        }

        // 排序规则  第一优先级 药品开具次数  第二优先级 价格
        statistics.sort((o1, o2)-> {
            if (o1.getAmount() > o2.getAmount()) {
                return -1;
            } else if (o1.getAmount() < o2.getAmount()) {
                return 1;
            } else {
                return o2.getPrice().compareTo(o1.getPrice());
            }
        });

        // 设置sort值
        int count = 1;
        for (PrescriptionsStatistic statistic : statistics) {
            statistic.setSort(count);
            count++;
        }

        // 删除所有记录  全部重新插入数据
        this.remove(Wrappers.<PrescriptionsStatistic>lambdaQuery());
        this.saveBatch(statistics);
        log.info("结束定时任务处理sku statistic info, 耗时：{}ms", (System.currentTimeMillis() - begin));
    }
}