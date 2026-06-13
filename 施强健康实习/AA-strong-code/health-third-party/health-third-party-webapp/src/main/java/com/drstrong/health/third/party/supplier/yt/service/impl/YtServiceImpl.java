package com.drstrong.health.third.party.supplier.yt.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.third.party.model.deposit.*;
import com.drstrong.health.third.party.model.supplier.yt.dto.YtGoodsResultDTO;
import com.drstrong.health.third.party.model.supplier.yt.dto.YtOrderInfoDTO;
import com.drstrong.health.third.party.model.supplier.zb.enums.AgencyEnum;
import com.drstrong.health.third.party.supplier.yt.constants.YtConstant;
import com.drstrong.health.third.party.supplier.yt.dto.request.YtRequest;
import com.drstrong.health.third.party.supplier.yt.properties.YtProperties;
import com.drstrong.health.third.party.supplier.yt.service.IYtService;
import com.drstrong.health.third.party.supplier.yt.util.YtRequestUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * @author liuqiuyi
 * @date 2023/7/13 11:17
 */
@Slf4j
@Service
public class YtServiceImpl implements IYtService {

    private static final int YT_LOGISTICS_PAGE_SIZE = 50;

    @Resource
    YtProperties ytProperties;

    @Resource
    YtRequestUtils ytRequestUtils;

    /**
     * 获取英特的库存和价格
     *
     * @param codeList
     */
    @Override
    public List<YtGoodsResultDTO.YtGoodsDetailDTO> getStockAndPriceList(Set<String> codeList) {
        log.info("invoke getStockAndPriceList() param:{}", JSONUtil.toJsonStr(codeList));
        if (CollectionUtil.isEmpty(codeList)) {
            return Lists.newArrayList();
        }
        List<YtGoodsResultDTO.YtGoodsDetailDTO> allResultList = Lists.newArrayListWithCapacity(codeList.size());
        // 分批调用
        List<List<String>> split = CollectionUtil.split(codeList, YT_LOGISTICS_PAGE_SIZE);
        split.forEach(onceCodeList -> {
            // 组装请求参数
            String businessSn = StringUtils.join(onceCodeList, ",");
            Map<String, Object> params = Maps.newHashMapWithExpectedSize(2);
            params.put("codeList", onceCodeList);
            YtRequest ytRequest = YtRequest.builder()
                    .agencyEnum(AgencyEnum.HAI_NAN)
                    .url(ytProperties.getGetStockAndPriceList())
                    .businessSn(businessSn)
                    .businessType(YtConstant.YT_INVENTORY_QUERY)
                    .params(params)
                    .build();
            YtGoodsResultDTO ytGoodsResultDTO = ytRequestUtils.execute(ytRequest, YtGoodsResultDTO.class);
            List<YtGoodsResultDTO.YtGoodsDetailDTO> ytGoodsDetailList = Optional.ofNullable(ytGoodsResultDTO).map(YtGoodsResultDTO::getDataList).orElse(Lists.newArrayList());
            allResultList.addAll(ytGoodsDetailList);
        });
        return allResultList;
    }

    /**
     * 推送订单
     *
     * @param pharmacyOrderInfo
     * @return
     */
    @Override
    public Boolean sendOrderRequest(PharmacyOrderInfo pharmacyOrderInfo) {
        log.info("invoke sendOrderRequest,param:{}", JSONUtil.toJsonStr(pharmacyOrderInfo));
        if (Objects.isNull(pharmacyOrderInfo)) {
            return Boolean.FALSE;
        }
        //组装请求参数
        Integer agencyId = pharmacyOrderInfo.getAgencyId();
        Map<String, Object> params = Maps.newHashMap();
        params.put("orgCode", "6");
        params.put("sourceSerialNumber", pharmacyOrderInfo.getOrderId());
        /**
         * 3.优达康
         * 4.纳里平台
         * 5.阿里健康
         * 6.特杨
         * 15.企鹅杏仁
         * 16.施强
         */
        params.put("source", "shiqiang");
        params.put("hospitalCode", getOrganization(agencyId));
        params.put("hospitalName", getHospitalName(agencyId));
        params.put("source", "shiqiang");
        params.put("hospitalCode", getOrganization(agencyId));
        params.put("hospitalName", getHospitalName(agencyId));
        /** 1是 2否 */
        params.put("ifpay", 1);
        /** 1线上支付 2货到付款 */
        params.put("payMode", 1);
        params.put("recipientName", pharmacyOrderInfo.getDeliveryer());
        params.put("recipientAdd", pharmacyOrderInfo.getProvince() + pharmacyOrderInfo.getCity() + pharmacyOrderInfo.getCountry() + pharmacyOrderInfo.getAddress());
        params.put("recipientTel", pharmacyOrderInfo.getPhone());
        params.put("province", pharmacyOrderInfo.getProvince());
        params.put("city", pharmacyOrderInfo.getCity());
        params.put("district", pharmacyOrderInfo.getCountry());
        List<YtMedicineItem> itemList = Lists.newArrayList();
        List<GoodsInfo> goodsList = pharmacyOrderInfo.getGoodsList();
        for (GoodsInfo goodsInfo : goodsList) {
            YtMedicineItem item = new YtMedicineItem();
            item.setSourceSerialNumber(pharmacyOrderInfo.getOrderId());
            item.setHospitalCode(getOrganization(agencyId));
            item.setPrice(Double.valueOf(goodsInfo.getGoodsPrice()));
            BigDecimal amount = new BigDecimal(goodsInfo.getGoodsPrice()).multiply(new BigDecimal(goodsInfo.getGoodsNum())).setScale(2, BigDecimal.ROUND_HALF_UP);
            item.setAmount(amount.doubleValue());
            item.setItemNo(goodsInfo.getOrderItemId());
            item.setCode(goodsInfo.getGoodsId());
            item.setQuantity(Double.valueOf(goodsInfo.getGoodsNum()));
            itemList.add(item);
        }
        params.put("itemList", itemList);
        String businessSn = pharmacyOrderInfo.getOrderId();
        YtRequest ytRequest = YtRequest.builder()
                .agencyEnum(AgencyEnum.getEnumByCode(agencyId))
                .url(ytProperties.getSendOrderRequest())
                .businessSn(businessSn)
                .businessType(YtConstant.YT_SEND_ORDER)
                .params(params)
                .build();
        String result = ytRequestUtils.execute(ytRequest, String.class);
        return StringUtils.isNotBlank(result);
    }

    /**
     * 订单同步
     */
    @Override
    public List<YtOrderInfoDTO> getOrderList(Integer agencyId, List<String> orderList) {
        if (CollectionUtil.isEmpty(orderList)) {
            return Lists.newArrayList();
        }
        log.info("invoke getOrderList,param:{}", JSONUtil.toJsonStr(orderList));
        Map<String, Object> params = Maps.newHashMap();
        List<YtSourceSerialNumber> dataList = Lists.newArrayList();
        for (String id : orderList) {
            YtSourceSerialNumber ytSourceSerialNumber = new YtSourceSerialNumber(id);
            dataList.add(ytSourceSerialNumber);
        }
        params.put("dataList", dataList);
        String businessSn = StringUtils.join(",", orderList);
        YtRequest ytRequest = YtRequest.builder()
                .agencyEnum(AgencyEnum.getEnumByCode(agencyId))
                .url(ytProperties.getOrderList())
                .businessSn(businessSn)
                .businessType(YtConstant.YT_SYNC_ORDER)
                .params(params)
                .build();
        YtOrderResult result = ytRequestUtils.execute(ytRequest, YtOrderResult.class);
        log.info("英特获取订单信息result:{}", JSONUtil.toJsonStr(result));
        return Optional.ofNullable(result).map(YtOrderResult::getDataList).orElse(Lists.newArrayList());
    }

    private String getOrganization(Integer agencyId) {
        if (AgencyEnum.TONG_LU.getAgencyId().equals(agencyId)) {
            return ytProperties.getOrganizationTl();
        } else {
            return ytProperties.getOrganizationHn();
        }
    }

    private String getHospitalName(Integer agencyId) {
        if (AgencyEnum.TONG_LU.getAgencyId().equals(agencyId)) {
            return "桐庐施强医院有限公司";
        } else {
            return "海南施强互联网医院有限公司";
        }
    }
}
