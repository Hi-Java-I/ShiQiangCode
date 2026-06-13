package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.order.config.AgreementPredictDeliveryConfig;
import com.drstrong.health.product.enums.DictTypeEnum;
import com.drstrong.health.product.model.dto.DictDTO;
import com.drstrong.health.product.model.response.result.BusinessException;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.product.remote.api.product.ProductRemoteFacade;
import com.drstrong.health.product.remote.model.ProductSkuInfoDTO;
import com.drstrong.health.product.remote.model.SkuIdAndCodeDTO;
import com.drstrong.health.product.remote.model.SkuInvoiceDTO;
import com.drstrong.health.product.remote.model.request.QueryProductRequest;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName: ProductRemotePlusService
 * @Author:fant
 * @Description: 对商品远程接口的封装
 * @Date:Create in 11:46 2021/12/15
 * @version: v1.0
 */
@Service
@Slf4j
public class ProductRemotePlusService {

    @Resource
    private ProductRemoteFacade productRemoteFacade;

    @Resource
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Resource
    private AgreementPredictDeliveryConfig agreementPredictDeliveryConfig;

    /**
     * 批量获取商品信息
     *
     * @author liuqiuyi
     * @date 2021/12/29 15:36
     */
    public Map<Long, ProductSkuInfoDTO> getSkuInfoBySkuIds(List<Long> skuIds) {
        try {
            List<ProductSkuInfoDTO> productSkuInfoDTOList = invokeGetSkuInfo(Sets.newHashSet(skuIds));
            return productSkuInfoDTOList.stream().collect(Collectors.toMap(ProductSkuInfoDTO::getSkuId, product -> product, (k1, k2) -> k1));
        } catch (Exception e) {
            log.error("invoke productRemoteFacade.getSkuInfoBySkuIds an error occurred,param:{}", skuIds, e);
            throw e;
        }
    }

    private List<ProductSkuInfoDTO> invokeGetSkuInfo(Set<Long> skuIds) {
        if (CollectionUtils.isEmpty(skuIds)) {
            log.info("invoke productRemoteFacade.getSkuInfoBySkuIds param is null");
            return Lists.newArrayList();
        }
        QueryProductRequest queryProductRequest = new QueryProductRequest();
        queryProductRequest.setSkuIdList(skuIds);
        log.info("invoke productRemoteFacade.getSkuInfoBySkuIds param:{}", queryProductRequest);
        List<ProductSkuInfoDTO> productSkuInfoDTOList = productRemoteFacade.getSkuInfoBySkuIds(queryProductRequest);
        log.info("invoke productRemoteFacade.getSkuInfoBySkuIds result:{}", JSON.toJSONString(productSkuInfoDTOList));
        if (CollectionUtils.isEmpty(productSkuInfoDTOList)) {
            log.info("invoke productRemoteFacade.getSkuInfoBySkuIds return null,param:{}", JSON.toJSONString(skuIds));
            return Lists.newArrayList();
        }
        return productSkuInfoDTOList;
    }

    /**
     * 批量获取商品信息
     *
     * @author liuqiuyi
     * @date 2021/12/29 15:36
     */
    public Map<Long, ProductSkuInfoDTO> getSkuInfoContainDel(Set<Long> skuIds) {
        if (CollectionUtils.isEmpty(skuIds)) {
            log.info("invoke productRemoteFacade.getSkuInfoBySkuIdsContainDel param is null");
            return Maps.newHashMap();
        }
        try {
            QueryProductRequest queryProductRequest = new QueryProductRequest();
            queryProductRequest.setSkuIdList(skuIds);
            log.info("invoke productRemoteFacade.getSkuInfoBySkuIdsContainDel param:{}", queryProductRequest);
            List<ProductSkuInfoDTO> productSkuInfoDTOList = productRemoteFacade.getSkuInfoBySkuIdsContainDel(queryProductRequest);
            log.info("invoke productRemoteFacade.getSkuInfoBySkuIdsContainDel result:{}", JSON.toJSONString(productSkuInfoDTOList));
            if (CollectionUtils.isEmpty(productSkuInfoDTOList)) {
                log.info("invoke productRemoteFacade.getSkuInfoBySkuIdsContainDel return null,param:{}", JSON.toJSONString(skuIds));
                return Maps.newHashMap();
            }
            return productSkuInfoDTOList.stream().collect(Collectors.toMap(ProductSkuInfoDTO::getSkuId, product -> product, (k1, k2) -> k1));
        } catch (Exception e) {
            log.error("invoke productRemoteFacade.getSkuInfoBySkuIdsContainDel an error occurred,param:{}", skuIds, e);
            throw e;
        }
    }

    /**
     * 获取 skuId 对应的价格
     *
     * @author liuqiuyi
     * @date 2021/12/31 10:33
     */
    public Map<Long, BigDecimal> getSkuIdPriceMap(Set<Long> skuIds) {
        List<ProductSkuInfoDTO> skuInfoDTOList = invokeGetSkuInfo(skuIds);
        return skuInfoDTOList.stream().collect(Collectors.toMap(ProductSkuInfoDTO::getSkuId, ProductSkuInfoDTO::getProductAmount, (k1, k2) -> k1));
    }

    /**
     * 获取商品信息
     *
     * @author liuqiuyi
     * @date 2021/12/29 15:36
     */
    public ProductSkuInfoDTO getSkuInfoBySkuIdOrCode(Long skuId, String skuCode) {
        if (Objects.isNull(skuId) && StringUtils.isBlank(skuCode)) {
            log.info("invoke ProductRemotePlusService.getSkuInfoBySkuIdOrCode param is null");
            return null;
        }
        try {
            log.info("invoke productRemoteFacade.getSkuInfoBySkuIdOrCode param:{},{}", skuId, skuCode);
            QueryProductRequest queryProductRequest = new QueryProductRequest();
            if (Objects.nonNull(skuId)) {
                queryProductRequest.setSkuIdList(Sets.newHashSet(skuId));
            }
            if (StringUtils.isNotBlank(skuCode)) {
                queryProductRequest.setSkuCodeList(Sets.newHashSet(skuCode));
            }
            List<ProductSkuInfoDTO> productSkuInfoDTOList = productRemoteFacade.getSkuInfoBySkuIds(queryProductRequest);
            log.info("invoke productRemoteFacade.getSkuInfoBySkuIds result:{}", JSON.toJSONString(productSkuInfoDTOList));
            if (CollectionUtils.isEmpty(productSkuInfoDTOList)) {
                log.info("invoke productRemoteFacade.getSkuInfoBySkuIds return null,param:{},{}", skuId, skuCode);
                return null;
            }
            return productSkuInfoDTOList.get(0);
        } catch (Exception e) {
            log.error("invoke productRemoteFacade.getSkuInfoBySkuIds an error occurred,param:{},{}", skuId, skuCode, e);
            throw e;
        }
    }

    /**
     * 批量获取商品信息
     *
     * @author liuqiuyi
     * @date 2021/12/29 15:36
     */
    public List<ProductSkuInfoDTO> listSkuInfoBySkuIdOrCode(Set<Long> skuIds, Set<String> skuCodes) {
        if (CollectionUtils.isEmpty(skuIds) && CollectionUtils.isEmpty(skuCodes)) {
            log.info("invoke ProductRemotePlusService.getSkuInfoBySkuIdOrCode param is null");
            return Lists.newArrayList();
        }
        try {
            log.info("invoke productRemoteFacade.getSkuInfoBySkuIdOrCode param:{},{}", skuIds, skuCodes);
            QueryProductRequest queryProductRequest = new QueryProductRequest();
            queryProductRequest.setSkuIdList(skuIds);
            queryProductRequest.setSkuCodeList(skuCodes);
            List<ProductSkuInfoDTO> productSkuInfoDTOList = productRemoteFacade.getSkuInfoBySkuIds(queryProductRequest);
            log.info("invoke productRemoteFacade.getSkuInfoBySkuIds result:{}", JSON.toJSONString(productSkuInfoDTOList));
            if (CollectionUtils.isEmpty(productSkuInfoDTOList)) {
                log.info("invoke productRemoteFacade.getSkuInfoBySkuIds return null,param:{},{}", skuIds, skuCodes);
                return Lists.newArrayList();
            }
            return productSkuInfoDTOList;
        } catch (Exception e) {
            log.error("invoke productRemoteFacade.getSkuInfoBySkuIds an error occurred,param:{},{}", skuIds, skuCodes, e);
            throw e;
        }
    }

    /**
     * 根据 skuCode 换取 skuId,并转成 map
     *
     * @param skuCodeList sku 编码
     * @return map.key = skuCode,map.value = skuId
     * @author liuqiuyi
     * @date 2021/12/29 15:27
     */
    public Map<String, Long> skuCodeToSkuId(Set<String> skuCodeList) {
        if (CollectionUtils.isEmpty(skuCodeList)) {
            return Maps.newHashMap();
        }
        List<SkuIdAndCodeDTO> idAndCodeDTOList = getSkuIdOrCode(skuCodeList, null);
        return idAndCodeDTOList.stream().collect(Collectors.toMap(SkuIdAndCodeDTO::getSkuCode, SkuIdAndCodeDTO::getSkuId, (v1, v2) -> v1));
    }

    /**
     * skuId 和 skuCode 进行转换
     *
     * @author liuqiuyi
     * @date 2021/12/24 20:36
     */
    public List<SkuIdAndCodeDTO> getSkuIdOrCode(Set<String> skuCodeList, Set<Long> skuIdList) {
        if (CollectionUtils.isEmpty(skuCodeList) && CollectionUtils.isEmpty(skuIdList)) {
            throw new BusinessException("查询参数不能为空");
        }
        try {
            log.info("invoke productRemoteFacade.getSkuIdOrCode param:{},{}", skuCodeList, skuIdList);
            QueryProductRequest queryProductRequest = new QueryProductRequest();
            queryProductRequest.setSkuIdList(skuIdList);
            queryProductRequest.setSkuCodeList(skuCodeList);
            List<SkuIdAndCodeDTO> skuIdAndCodeDTOList = productRemoteFacade.listSkuIdOrCode(queryProductRequest);
            log.info("invoke productRemoteFacade.getSkuIdOrCode result:{}", JSON.toJSONString(skuIdAndCodeDTOList));
            if (CollectionUtils.isEmpty(skuIdAndCodeDTOList)) {
                log.info("invoke productRemoteFacade.getSkuInfoBySkuIds return null,param:{},{}", skuCodeList, skuIdList);
                return Lists.newArrayList();
            }
            return skuIdAndCodeDTOList;
        } catch (Exception e) {
            log.error("invoke productRemoteFacade.getSkuIdOrCode an error occurred,param:{},{}", skuCodeList, skuIdList, e);
            throw e;
        }
    }

    /**
     * 获取订单对应的发票是否可以开票
     *
     * @param orderSnAndSkuIdsMap
     * @return
     */
    public List<String> getCanNotInvoiceOrder(Map<String, Set<Long>> orderSnAndSkuIdsMap) {
        if (CollectionUtils.isEmpty(orderSnAndSkuIdsMap)) {
            return Lists.newArrayList();
        }
        Set<Long> skuIds = orderSnAndSkuIdsMap.values().stream().flatMap(Collection::stream).collect(Collectors.toSet());
        List<SkuInvoiceDTO> skuInvoiceList;
        try {
            log.info("invoke productRemoteFacade.getCanNotInvoiceOrder param:{}", orderSnAndSkuIdsMap);
            QueryProductRequest queryProductRequest = new QueryProductRequest();
            queryProductRequest.setSkuIdList(skuIds);
            skuInvoiceList = productRemoteFacade.listInvoiceBySkuIds(queryProductRequest);
            log.info("invoke productRemoteFacade.getCanNotInvoiceOrder result:{}", JSON.toJSONString(skuInvoiceList));
            if (CollectionUtils.isEmpty(skuInvoiceList)) {
                log.info("invoke productRemoteFacade.getCanNotInvoiceOrder return null,param:{}", orderSnAndSkuIdsMap);
                skuInvoiceList = Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("invoke productRemoteFacade.getCanNotInvoiceOrder an error occurred,param:{}", orderSnAndSkuIdsMap, e);
            throw e;
        }
        Map<Long, String> skuIdAndRevenueCodeMap = Maps.newHashMap();
        for (SkuInvoiceDTO skuInvoiceDTO : skuInvoiceList) {
            skuIdAndRevenueCodeMap.put(skuInvoiceDTO.getSkuId(), skuInvoiceDTO.getRevenueCode());
        }
        List<String> canNotInvoiceOrderSn = Lists.newArrayList();
        orderSnAndSkuIdsMap.forEach((orderSn, skuIdSet) -> {
            for (Long skuId : skuIdSet) {
                String revenueCode = skuIdAndRevenueCodeMap.get(skuId);
                if (null == revenueCode) {
                    canNotInvoiceOrderSn.add(orderSn);
                    break;
                }
            }
        });
        return canNotInvoiceOrderSn;
    }

    /**
     * 根据字典类型获取字典数据
     *
     * @param dictType
     * @return
     */
    public List<DictDTO> getDictByType(String dictType) {
        try {
            if (StrUtil.isBlank(dictType)) {
                return Lists.newArrayList();
            }
            ResultVO<List<DictDTO>> resultVO = productBussinessRemoteApi.getDictByType(dictType);
            if (Objects.isNull(resultVO) || Objects.isNull(resultVO.getData())) {
                return Lists.newArrayList();
            }
            return resultVO.getData();
        } catch (Exception e) {
            log.error("invoke productRemoteFacade.getDictByType an error occurred,param:{}", dictType, e);
            return Lists.newArrayList();
        }
    }

    /**
     * 获取中药默认展示图片
     *
     * @param dosageType 协定方剂型
     * @return
     */
    public String getChinesefDefaultImage(Integer dosageType) {
        if (Objects.isNull(dosageType)) {
            return CharSequenceUtil.EMPTY;
        }
        List<DictDTO> dictDTOList = this.getDictByType(DictTypeEnum.CHINESE_SHOW_IMAGE_DICT.getCode());
        Map<Integer, String> map = dictDTOList.stream().collect(Collectors.toMap(s -> Integer.valueOf(s.getDictCode()), DictDTO -> DictDTO.getDictValue()));
        return map.getOrDefault(dosageType, CharSequenceUtil.EMPTY);
    }

    /**
     * 根据类型批量获取默认图片信息
     *
     * @author liuqiuyi
     * @date 2025/1/13 14:30
     */
    public Map<Integer, String> queryDefaultImageByDosageType(Set<Integer> dosageTypeList) {
        if (CollectionUtil.isEmpty(dosageTypeList)) {
            return Maps.newHashMap();
        }
        List<DictDTO> dictDTOList = this.getDictByType(DictTypeEnum.CHINESE_SHOW_IMAGE_DICT.getCode());
        return dictDTOList.stream()
                .filter(dictDTO -> dosageTypeList.contains(Integer.valueOf(dictDTO.getDictCode())))
                .collect(Collectors.toMap(s -> Integer.valueOf(s.getDictCode()), DictDTO::getDictValue));
    }
}