package com.drstrong.health.order.facade.price.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import com.drstrong.health.order.constants.enums.CartProductTypeEnum;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.dao.mysql.OrderShopCartDO;
import com.drstrong.health.order.facade.price.PriceCenterFacade;
import com.drstrong.health.order.model.old.prescription.RecommendDetailVO;
import com.drstrong.health.order.remote.outer.plus.SkuPlusService;
import com.drstrong.health.order.utils.BigDecimalUtil;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.model.entity.activty.ActivityPackageSkuInfoEntity;
import com.drstrong.health.product.model.enums.UpOffEnum;
import com.naiterui.ehp.bp.bo.b2c.mall.HealthPrescriptionVO;
import com.naiterui.ehp.bp.bo.b2c.mall.MallPrescriptionCartVO;
import com.naiterui.ehp.bp.bo.b2c.mall.MallPrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2023/8/28 17:06
 */
@Slf4j
@Service
public class PriceCenterFacadeImpl implements PriceCenterFacade {
    @Resource
    SkuPlusService skuPlusService;

    /**
     * 根据传入的处方信息，对价格进行统一的计算
     * <p/> 遵循以下原则：1、中药、西药和健康用品取最新价格  2、如果处方中药品有套餐，取开方时的套餐价格
     *
     * @param recommendDetailVO
     * @author liuqiuyi
     * @date 2023/8/28 17:07
     */
    @Override
    public void setRecommendLastPriceAndCartId(RecommendDetailVO recommendDetailVO, List<OrderShopCartDO> orderShopCartDOList) {
        if (Objects.isNull(recommendDetailVO)) {
            log.error("价格中心计算处方价格，入参为空，不处理");
            return;
        }
        // 1.调用商品服务，获取最新的商品信息
        List<ProductDetailInfoDTO> productDetailInfoDTOList = skuPlusService.queryProductDetailsByRecommendDetail(recommendDetailVO);
        // 2.按照oldSkuId 和 skuId 分组，因为无法区分处方中的skuId的新旧
        Map<Long, ProductDetailInfoDTO> oldSkuIdProductDetailDtoMap = productDetailInfoDTOList.stream().collect(Collectors.toMap(ProductDetailInfoDTO::getOldSkuId, dto -> dto, (v1, v2) -> v1));
        Map<Long, ProductDetailInfoDTO> skuIdProductDetailDtoMap = productDetailInfoDTOList.stream().collect(Collectors.toMap(ProductDetailInfoDTO::getSkuId, dto -> dto, (v1, v2) -> v1));
        // 3.获取处方id和购物车id的对应关系(处方服务中,协定方和中药处方实例的recom_type都是2,但都是同一张表的自增 id,这里需要转换下)
        Map<String, Long> uniqueKeyBusinessIdMap = orderShopCartDOList.stream()
                .collect(Collectors.toMap(orderShopCartDO -> {
                    if (CartProductTypeEnum.AGREEMENT_PRESCRIPTION.getCode().equals(orderShopCartDO.getBusinessType())) {
                        return CartProductTypeEnum.CHINESE_MEDICINE.getCode() + StrPool.DASHED + orderShopCartDO.getBusinessId();
                    } else {
                        return orderShopCartDO.getBusinessType() + StrPool.DASHED + orderShopCartDO.getBusinessId();
                    }
                }, OrderShopCartDO::getId, (v1, v2) -> v1));
        // 4.封装中西药处方中的价格和购物车id
        if (CollectionUtil.isNotEmpty(recommendDetailVO.getPrescriptionVOList())) {
            for (MallPrescriptionCartVO mallPrescriptionCartVO : recommendDetailVO.getPrescriptionVOList()) {
                for (MallPrescriptionVO mallPrescriptionVO : mallPrescriptionCartVO.getMallPrescriptionVOs()) {
                    Long cartItemId = uniqueKeyBusinessIdMap.get(mallPrescriptionVO.getRecomType() + StrPool.DASHED + mallPrescriptionVO.getPrescriptionId());
                    mallPrescriptionVO.setCartItemId(cartItemId);
                    mallPrescriptionVO.getPrescriptionDetailList().forEach(mallPrescriptionDetailVO -> {
                        // 设置购物车id
                        mallPrescriptionDetailVO.setCartItemId(cartItemId);
                        // 设置价格
                        ProductDetailInfoDTO productDetailInfoDTO = oldSkuIdProductDetailDtoMap.get(mallPrescriptionDetailVO.getSkuId());
                        if (Objects.isNull(productDetailInfoDTO)) {
                            productDetailInfoDTO = skuIdProductDetailDtoMap.get(mallPrescriptionDetailVO.getSkuId());
                        }
                        if (Objects.isNull(productDetailInfoDTO)) {
                            log.error("当前sku未从商品表获取到最新的商品信息，不设置价格等信息，处方id为：{}，skuId为：{}", mallPrescriptionDetailVO.getPrescriptionId(), mallPrescriptionDetailVO.getSkuId());
                            mallPrescriptionDetailVO.setSkuStatus(UpOffEnum.DOWN.getCode());
                            return;
                        }
                        // 如果处方中的sku存在套餐，取开处方时套餐对应的sku单价
                        int skuPrice;
                        BigDecimal totalPrice;
                        if (Objects.equals(Boolean.TRUE, mallPrescriptionDetailVO.getHasActivityPackage())) {
                            skuPrice = productDetailInfoDTO.getCurrentSkuPriceAsPackageCode(mallPrescriptionDetailVO.getActivityPackageCode()).intValue();
                            totalPrice = productDetailInfoDTO.calculateSkuTotalPriceAsPackageCode(mallPrescriptionDetailVO.getQuantity(), mallPrescriptionDetailVO.getActivityPackageCode());
                            mallPrescriptionDetailVO.setActivityPackageCode(mallPrescriptionDetailVO.getActivityPackageCode());
                            mallPrescriptionDetailVO.setHasActivityPackage(Boolean.TRUE);
                        } else {
                            skuPrice = productDetailInfoDTO.getOriginalSkuPrice().intValue();
                            totalPrice = productDetailInfoDTO.calculateOriginalSkuTotalPrice(mallPrescriptionDetailVO.getQuantity());
                            mallPrescriptionDetailVO.setHasActivityPackage(Boolean.FALSE);
                        }
                        mallPrescriptionDetailVO.setSalePrice(skuPrice);
                        mallPrescriptionDetailVO.setSalePriceF2Y(BigDecimalUtil.fen2Yuan(skuPrice));
                        mallPrescriptionDetailVO.setSkuStatus(productDetailInfoDTO.getSkuStatus());
                        mallPrescriptionDetailVO.setImageUrl(productDetailInfoDTO.getImageUrl());
                        mallPrescriptionDetailVO.setSkuCode(productDetailInfoDTO.getSkuCode());
                        // 设置总价
                        mallPrescriptionDetailVO.setSaleTotalPrice(totalPrice.intValue());
                        mallPrescriptionDetailVO.setSaleTotalPriceF2Y(BigDecimalUtil.fen2Yuan(totalPrice));
                    });
                }
            }
        }
        // 4.封装健康辅助方中的价格
        if (CollectionUtil.isNotEmpty(recommendDetailVO.getHealthPrescriptionVOList())) {
            for (HealthPrescriptionVO healthPrescriptionVO : recommendDetailVO.getHealthPrescriptionVOList()) {
                healthPrescriptionVO.getDetailVOS().forEach(healthRecomDetailVO -> {
                    // 设置购物车id
                    healthPrescriptionVO.setCartItemId(uniqueKeyBusinessIdMap.get(PrescriptionTypeEnum.HEALTH_TYPE.getCode() + StrPool.DASHED + healthPrescriptionVO.getPrescriptionId()));
                    // 设置价格
                    ProductDetailInfoDTO productDetailInfoDTO = oldSkuIdProductDetailDtoMap.get(healthRecomDetailVO.getSkuId());
                    if (Objects.isNull(productDetailInfoDTO)) {
                        productDetailInfoDTO = skuIdProductDetailDtoMap.get(healthRecomDetailVO.getSkuId());
                    }
                    if (Objects.isNull(productDetailInfoDTO)) {
                        log.error("当前sku未从健康用品表获取到最新的商品信息，不设置价格等信息，处方id为：{}，skuId为：{}", healthRecomDetailVO.getPrescriptionId(), healthRecomDetailVO.getSkuId());
                        healthRecomDetailVO.setSkuStatus(UpOffEnum.DOWN.getCode());
                        return;
                    }
                    // 如果处方中的sku存在套餐，取开处方时套餐对应的sku单价
                    int skuPrice;
                    BigDecimal totalPrice;
                    if (Objects.equals(Boolean.TRUE, healthRecomDetailVO.getHasActivityPackage())) {
                        skuPrice = productDetailInfoDTO.getCurrentSkuPriceAsPackageCode(healthRecomDetailVO.getActivityPackageCode()).intValue();
                        totalPrice = productDetailInfoDTO.calculateSkuTotalPriceAsPackageCode(healthRecomDetailVO.getQuantity(), healthRecomDetailVO.getActivityPackageCode());
                        healthRecomDetailVO.setHasActivityPackage(Boolean.TRUE);
                        healthRecomDetailVO.setActivityPackageCode(healthRecomDetailVO.getActivityPackageCode());
                    } else {
                        skuPrice = productDetailInfoDTO.getOriginalSkuPrice().intValue();
                        totalPrice = productDetailInfoDTO.calculateOriginalSkuTotalPrice(healthRecomDetailVO.getQuantity());
                        healthRecomDetailVO.setHasActivityPackage(Boolean.FALSE);
                    }
                    healthRecomDetailVO.setSalePrice(skuPrice);
                    healthRecomDetailVO.setSalePriceF2Y(BigDecimalUtil.fen2Yuan(skuPrice));
                    healthRecomDetailVO.setSkuStatus(productDetailInfoDTO.getSkuStatus());
                    healthRecomDetailVO.setImageUrl(productDetailInfoDTO.getImageUrl());
                    healthRecomDetailVO.setSkuCode(productDetailInfoDTO.getSkuCode());
                    // 设置总价
                    healthRecomDetailVO.setSaleTotalPrice(totalPrice.intValue());
                    healthRecomDetailVO.setSaleTotalPriceF2Y(BigDecimalUtil.fen2Yuan(totalPrice));
                });
            }
        }
    }
}