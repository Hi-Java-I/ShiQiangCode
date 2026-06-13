package com.drstrong.health.third.party.supplier.zk.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.third.party.model.deposit.PharmacyOrderInfo;
import com.drstrong.health.third.party.model.deposit.ZkOrderResult;
import com.drstrong.health.third.party.model.supplier.zb.enums.AgencyEnum;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkGoodsResultDTO;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkOrderInfoDTO;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkSendOrderResultDTO;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkStockResultDTO;
import com.drstrong.health.third.party.supplier.zk.constants.ZkConstant;
import com.drstrong.health.third.party.supplier.zk.dto.request.ZkRequest;
import com.drstrong.health.third.party.supplier.zk.properties.ZkProperties;
import com.drstrong.health.third.party.supplier.zk.service.IZkService;
import com.drstrong.health.third.party.supplier.zk.util.ZkRequestUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author liuqiuyi
 * @date 2023/7/12 17:14
 */
@Slf4j
@Service
public class ZkServiceImpl implements IZkService {

    /** 振康商品库存查询接口：传入商品id集合，上限100个 */
    private static final int ZK_STORE_PAGE_SIZE = 100;

    @Resource
    private ZkRequestUtils zkRequestUtils;

    @Resource
    private ZkProperties zkProperties;

    /**
     * 根据三方id，查询库存
     */
    @Override
    public List<ZkStockResultDTO.ZkStockDTO> queryStockByGoodIds(Set<String> goodsIds) {
        log.info("invoke queryStockByGoodIds() param:{}", JSONUtil.toJsonStr(goodsIds));
        if (CollectionUtil.isEmpty(goodsIds)) {
            return Lists.newArrayList();
        }
        List<ZkStockResultDTO.ZkStockDTO> allResultList = Lists.newArrayListWithCapacity(goodsIds.size());
        // 分批调用
        List<List<String>> split = CollectionUtil.split(goodsIds, ZK_STORE_PAGE_SIZE);
        split.forEach(onceGoodsIds -> {
            // 组装请求参数
            String businessSn = StringUtils.join(onceGoodsIds, ",");
            Map<String, Object> params = Maps.newHashMapWithExpectedSize(2);
            params.put("goodsIds", onceGoodsIds);
            ZkRequest zkRequest = ZkRequest.builder()
                    .agencyEnum(AgencyEnum.TONG_LU)
                    .url(zkProperties.getApiGetStore())
                    .businessSn(businessSn)
                    .businessType(ZkConstant.ZK_INVENTORY_QUERY)
                    .params(params)
                    .build();
            ZkStockResultDTO zkStockResultDTO = zkRequestUtils.execute(zkRequest, ZkStockResultDTO.class);
            List<ZkStockResultDTO.ZkStockDTO> zkStockDTOList = Optional.ofNullable(zkStockResultDTO).map(ZkStockResultDTO::getData).orElse(Lists.newArrayList());
            allResultList.addAll(zkStockDTOList);
        });
        return allResultList;
    }

    /**
     * 根据三方id，查询商品详情
     */
    @Override
    public List<ZkGoodsResultDTO.ZkGoodsDetailDTO> queryZkGoods(Set<String> goodsIds) {
        log.info("invoke queryZkGoods() param:{}", JSONUtil.toJsonStr(goodsIds));
        if (CollectionUtil.isEmpty(goodsIds)) {
            return Lists.newArrayList();
        }
        // 组装请求参数
        String businessSn = StringUtils.join(goodsIds, ",");
        Map<String, Object> params = Maps.newHashMapWithExpectedSize(2);
        params.put("goodsIds", goodsIds);
        ZkRequest zkRequest = ZkRequest.builder()
                .agencyEnum(AgencyEnum.TONG_LU)
                .url(zkProperties.getApiGetGoodsInfo())
                .businessSn(businessSn)
                .businessType(ZkConstant.ZK_GOODS_QUERY)
                .params(params)
                .build();
        ZkGoodsResultDTO zkGoodsResultDTO = zkRequestUtils.execute(zkRequest, ZkGoodsResultDTO.class);
        return Optional.ofNullable(zkGoodsResultDTO).map(ZkGoodsResultDTO::getData).orElse(Lists.newArrayList());
    }

    @Override
    public Boolean sendOrderRequest(PharmacyOrderInfo pharmacyOrderInfo) {
        Integer agencyId = pharmacyOrderInfo.getAgencyId();
        Map<String, Object> params = Maps.newHashMap();
        params.put("orderId", pharmacyOrderInfo.getOrderId());
        params.put("totalAmount", new Double(pharmacyOrderInfo.getTotalAmount().toString()));
        params.put("deliveryer", pharmacyOrderInfo.getDeliveryer());
        params.put("phone", pharmacyOrderInfo.getPhone());
        params.put("address", pharmacyOrderInfo.getAddress());
        params.put("province", pharmacyOrderInfo.getProvince());
        params.put("city", pharmacyOrderInfo.getCity());
        params.put("country", pharmacyOrderInfo.getCountry());
        /**
         * 支付方式:
         *  1货到付款
         *  4在线支付
         */
        params.put("payType", 4);
        //商家订单备注（最多200字）
        params.put("venderRemark", pharmacyOrderInfo.getVenderRemark());
        params.put("goodsList", pharmacyOrderInfo.getGoodsList());
        String businessSn = pharmacyOrderInfo.getOrderId();
        ZkRequest zkRequest = ZkRequest.builder()
                .agencyEnum(AgencyEnum.getEnumByCode(agencyId))
                .url(zkProperties.getSendOrderRequest())
                .businessSn(businessSn)
                .businessType(ZkConstant.ZK_SEND_ORDER)
                .params(params)
                .build();
        ZkSendOrderResultDTO zkSendOrderResultDTO = zkRequestUtils.execute(zkRequest, ZkSendOrderResultDTO.class);
        if (Objects.isNull(zkSendOrderResultDTO)) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    @Override
    public List<ZkOrderInfoDTO> getOrderList(Integer agencyId, List<String> orderList) {
        if (CollectionUtil.isEmpty(orderList)) {
            return Lists.newArrayList();
        }
        log.info("invoke getOrderList,param:{}", JSONUtil.toJsonStr(orderList));
        Map<String, Object> params = Maps.newHashMap();
        params.put("orderIds", orderList);
        String businessSn = StringUtils.join(",", orderList);
        ZkRequest zkRequest = ZkRequest.builder()
                .agencyEnum(AgencyEnum.getEnumByCode(agencyId))
                .url(zkProperties.getOrderList())
                .businessSn(businessSn)
                .businessType(ZkConstant.ZK_SYNC_ORDER)
                .params(params)
                .build();
        ZkOrderResult result = zkRequestUtils.execute(zkRequest, ZkOrderResult.class);
        return Optional.ofNullable(result).map(ZkOrderResult::getData).orElse(Lists.newArrayList());
    }

    /**
     * 订单取消
     *
     * @param agencyId
     * @param orderSn
     * @return
     */
    @Override
    public Boolean cancelOrder(Integer agencyId, String orderSn) {
        if (StringUtils.isEmpty(orderSn)) {
            return Boolean.FALSE;
        }
        log.info("invoke cancelOrder,orderSn:{}", orderSn);
        Map<String, Object> params = Maps.newHashMap();
        params.put("orderId", orderSn);
        ZkRequest zkRequest = ZkRequest.builder()
                .agencyEnum(AgencyEnum.getEnumByCode(agencyId))
                .url(zkProperties.getCancelOrder())
                .businessSn(orderSn)
                .businessType(ZkConstant.ZK_CANCEL_ORDER)
                .params(params)
                .build();
        ZkOrderResult result = zkRequestUtils.execute(zkRequest, ZkOrderResult.class);
        if ("1".equals(result.getCode()) && "取消失败，此订单已发货！".equals(result.getMsg())) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

}
