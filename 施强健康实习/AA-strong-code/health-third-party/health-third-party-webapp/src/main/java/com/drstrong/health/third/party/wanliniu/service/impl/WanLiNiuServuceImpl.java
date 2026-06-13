package com.drstrong.health.third.party.wanliniu.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.third.party.model.deposit.OrderFeedbackSingleResult;
import com.drstrong.health.third.party.model.deposit.ZbClosePostSaleOrderReq;
import com.drstrong.health.third.party.model.wanliniu.reponse.WanLiNiuPostSaleInfoVO;
import com.drstrong.health.third.party.model.wanliniu.reponse.WanLiNiuTradeInfoVO;
import com.drstrong.health.third.party.wanliniu.entity.ThirdOmsOrderDetailEntity;
import com.drstrong.health.third.party.wanliniu.mapper.ThirdOmsOrderDetailMapper;
import com.drstrong.health.third.party.wanliniu.properties.WanLiNiuProperties;
import com.drstrong.health.third.party.wanliniu.response.WanLiNiuResult;
import com.drstrong.health.third.party.wanliniu.service.WanLiNiuService;
import com.drstrong.health.third.party.wanliniu.util.WanLiNiuRequestUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * @author huangpeng
 * @description WanLiNiuServuceImpl
 * @since 2025/7/7
 */
@Service
@Slf4j
public class WanLiNiuServuceImpl implements WanLiNiuService {

    @Resource
    private WanLiNiuRequestUtils wanLiNiuRequestUtils;

    @Resource
    private WanLiNiuProperties wanLiNiuProperties;

    @Resource
    private ThirdOmsOrderDetailMapper thirdOmsOrderDetailMapper;

    @Value("${wanLiNiu.query.interval.hours:1}")
    private Integer queryIntervalHours;

    @Override
    public OrderFeedbackSingleResult closeThirdPostSale(ZbClosePostSaleOrderReq closePostSaleOrderReq) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("bill", JSON.toJSONString(closePostSaleOrderReq));
        WanLiNiuResult<Void> wanLiNiuResult = wanLiNiuRequestUtils.execute(params, Void.class, wanLiNiuProperties.getAddErpSaleStock());
        OrderFeedbackSingleResult result = new OrderFeedbackSingleResult();
        result.setResult(wanLiNiuResult.getCode().equals("0") ? "true" : "false");
        result.setErrorCode(wanLiNiuResult.getMessage());
        return result;
    }

    @Override
    public List<WanLiNiuTradeInfoVO> batchQueryOrder() {
        Map<String, Object> params = Maps.newHashMap();
        params.put("page", 1);
        params.put("limit", 200);
        params.put("is_split", true);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        params.put("end_time", LocalDateTime.now().format(formatter));
        params.put("modify_time", LocalDateTime.now().minusHours(queryIntervalHours).format(formatter));
        List<WanLiNiuTradeInfoVO> wanLiNiuTradeInfoVOList = Lists.newArrayList();
        loopQueryTradeInfoVOList(params, wanLiNiuTradeInfoVOList);
        for (WanLiNiuTradeInfoVO wanLiNiuTradeInfoVO : wanLiNiuTradeInfoVOList) {
            ThirdOmsOrderDetailEntity thirdOmsOrderDetailEntity = ThirdOmsOrderDetailEntity.builder()
                    .orderSn(wanLiNiuTradeInfoVO.getTrade_no())
                    .businessType(1)
                    .orderDetailJson(JSON.toJSONString(wanLiNiuTradeInfoVO))
                    .createdAt(LocalDateTime.now())
                    .changedAt(LocalDateTime.now())
                    .build();
            thirdOmsOrderDetailMapper.insert(thirdOmsOrderDetailEntity);
        }
        return wanLiNiuTradeInfoVOList;
    }

    @Override
    public List<WanLiNiuPostSaleInfoVO> batchQueryPostSale() {
        Map<String, Object> params = Maps.newHashMap();
        params.put("page", 1);
        params.put("limit", 200);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        params.put("end_time", LocalDateTime.now().format(formatter));
        params.put("start_time", LocalDateTime.now().minusHours(queryIntervalHours).format(formatter));
        List<WanLiNiuPostSaleInfoVO> wanLiNiuPostSaleInfoVOList = Lists.newArrayList();
        loopQueryPostSaleInfoVOList(params, wanLiNiuPostSaleInfoVOList);
        for (WanLiNiuPostSaleInfoVO wanLiNiuPostSaleInfoVO : wanLiNiuPostSaleInfoVOList) {
            ThirdOmsOrderDetailEntity thirdOmsOrderDetailEntity = ThirdOmsOrderDetailEntity.builder()
                    .orderSn(wanLiNiuPostSaleInfoVO.getTrade_code())
                    .businessType(2)
                    .orderDetailJson(JSON.toJSONString(wanLiNiuPostSaleInfoVO))
                    .createdAt(LocalDateTime.now())
                    .changedAt(LocalDateTime.now())
                    .build();
            thirdOmsOrderDetailMapper.insert(thirdOmsOrderDetailEntity);
        }
        return wanLiNiuPostSaleInfoVOList;
    }

    private void loopQueryTradeInfoVOList(Map<String, Object> params, List<WanLiNiuTradeInfoVO> wanLiNiuTradeInfoVOList) {
        WanLiNiuResult<WanLiNiuTradeInfoVO> result = wanLiNiuRequestUtils.execute(params, WanLiNiuTradeInfoVO.class, wanLiNiuProperties.getQueryOrderUrl());
        if (CollUtil.isNotEmpty(result.getData())) {
            wanLiNiuTradeInfoVOList.addAll(BeanUtil.copyToList(result.getData(), WanLiNiuTradeInfoVO.class));
            if (wanLiNiuTradeInfoVOList.size() == 200) {
                Integer pageNo = (Integer) params.get("page");
                params.put("page", pageNo + 1);
                this.loopQueryTradeInfoVOList(params, wanLiNiuTradeInfoVOList);
            }
        }
    }

    private void loopQueryPostSaleInfoVOList(Map<String, Object> params, List<WanLiNiuPostSaleInfoVO> wanLiNiuPostSaleInfoVOList) {
        WanLiNiuResult<WanLiNiuPostSaleInfoVO> result = wanLiNiuRequestUtils.execute(params, WanLiNiuPostSaleInfoVO.class, wanLiNiuProperties.getQueryPostSaleUrl());
        if (CollUtil.isNotEmpty(result.getData())) {
            wanLiNiuPostSaleInfoVOList.addAll(BeanUtil.copyToList(result.getData(), WanLiNiuPostSaleInfoVO.class));
            if (wanLiNiuPostSaleInfoVOList.size() == 200) {
                Integer pageNo = (Integer) params.get("page");
                params.put("page", pageNo + 1);
                this.loopQueryPostSaleInfoVOList(params, wanLiNiuPostSaleInfoVOList);
            }
        }
    }
}
