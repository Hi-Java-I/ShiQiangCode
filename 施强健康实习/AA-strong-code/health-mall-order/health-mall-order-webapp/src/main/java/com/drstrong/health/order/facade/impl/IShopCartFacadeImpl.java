package com.drstrong.health.order.facade.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.PrescriptionRelationBusinessTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.request.prescription.MallPrescriptionReq;
import com.drstrong.health.common.request.prescription.MallTreatmentPlanReq;
import com.drstrong.health.common.response.prescription.MallPrescriptionResponse;
import com.drstrong.health.common.vo.prescription.TreatmentPlanInfoVO;
import com.drstrong.health.order.constants.constant.PrescriptionOperateConstant;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.dao.mysql.OrderShopCartDO;
import com.drstrong.health.order.facade.IShopCartFacade;
import com.drstrong.health.order.model.request.cart.AddChineseMedicationCartRequest;
import com.drstrong.health.order.model.response.cart.CalPriceResponse;
import com.drstrong.health.order.model.response.cart.UserShopCartResponse;
import com.drstrong.health.order.remote.outer.plus.PrescriptionRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.ProductRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.SkuPlusService;
import com.drstrong.health.order.service.cart.ShopCartService;
import com.drstrong.health.order.utils.BigDecimalUtil;
import com.drstrong.health.order.utils.QiWeiMessageUtil;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 购物车 facade
 *
 * @author liuqiuyi
 * @date 2021/12/29 10:19
 */
@Slf4j
@Service
public class IShopCartFacadeImpl implements IShopCartFacade {

    private static final String CHINESE_RECOMMEND = "中药处方";

    @Resource
    ShopCartService shopCartService;

    @Resource
    PrescriptionRemotePlusService prescriptionRemoteService;

    @Resource
    QiWeiMessageUtil qiWeiMessageUtil;

    @Resource
    private SkuPlusService skuPlusService;

    @Resource
    ProductRemotePlusService productRemotePlusService;

    /**
     * 更新购物车和购物车处方信息
     *
     * @param prescriptionInfo
     * @param operateType
     */
    @Override
    public void updateCartAndPrescription(Map<Integer, Set<Long>> prescriptionInfo, Integer operateType) {
        log.info("updateCartAndPrescription 更新处方、购物车状态 operateType:{},prescription:{}", operateType, prescriptionInfo);
        doClearCartAndUpdatePrescription(prescriptionInfo, operateType);
    }

    @Override
    public void clearCartAndUpdatePrescription(Map<Integer, Set<Long>> prescriptionInfo, Integer operateType) {
        log.info("clearCartAndUpdatePrescription 更新处方、购物车状态 operateType:{}, prescription:{}", operateType, prescriptionInfo);
        if (MapUtils.isEmpty(prescriptionInfo)) {
            log.warn("clearCartAndUpdatePrescription 处方信息为空！");
            return;
        }

        log.info("执行最新的购物车状态变更逻辑，operateType:{}, prescription:{}", operateType, prescriptionInfo);
        doClearCartAndUpdatePrescription(prescriptionInfo, operateType);
    }

    /**
     * 执行购物车清除和更新处方状态
     * <p/> 供应链四期迁移完成后，执行该方法，之前的方法废弃
     *
     * @author liuqiuyi
     * @date 2023/9/20 15:53
     */
    private void doClearCartAndUpdatePrescription(Map<Integer, Set<Long>> recommendTypeRecommendIdsMap, Integer operateType) {
        Set<Long> westernRecommendIs = recommendTypeRecommendIdsMap.getOrDefault(PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode(), Sets.newHashSet());
        Set<Long> chineseRecommendIs = recommendTypeRecommendIdsMap.getOrDefault(PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode(), Sets.newHashSet());
        Set<Long> healthIds = recommendTypeRecommendIdsMap.getOrDefault(PrescriptionTypeEnum.HEALTH_TYPE.getCode(), Sets.newHashSet());
        westernRecommendIs.addAll(chineseRecommendIs);
        westernRecommendIs.addAll(recommendTypeRecommendIdsMap.getOrDefault(PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode(), Sets.newHashSet()));
        // 1.根据不同的回调类型，执行不同的业务处理，参照之前的代码
        switch (operateType) {
            //支付回调处理: 仅更新处方无需更新购物车,处方更新为已购买
            case PrescriptionOperateConstant.BUY:
                prescriptionRemoteService.updateRecommendStatus(westernRecommendIs, healthIds, operateType);
                break;
            case PrescriptionOperateConstant.TO_PAY:
            case PrescriptionOperateConstant.CANCEL:
                // 更新购物车+中西药处方和健康辅助方
                Set<Long> allRecommendIds = recommendTypeRecommendIdsMap.values().stream().flatMap(Collection::stream).collect(Collectors.toSet());
                shopCartService.updateDelFlagByOperaType(allRecommendIds, operateType);
                prescriptionRemoteService.updateRecommendStatus(westernRecommendIs, healthIds, operateType);
                break;
            default:
                break;
        }
    }

    @Override
    public void addChineseMedicationCart(AddChineseMedicationCartRequest request) {
        try {
            shopCartService.addChineseMedicationCart(request);
        } catch (Exception e) {
            //企微告警
            qiWeiMessageUtil.sendQwMessage(null, QiWeiMessageUtil.ADD_CART_FAILED, request.getPrescriptionId().toString(), request.getRecommendType().toString());
            log.error("处方添加购物车异常!参数：{}", JSONUtil.toJsonStr(request), e);
            throw new BusinessException("处方加入购物车异常");
        }
    }

    @Override
    public List<UserShopCartResponse> queryByUserIdV3(Long userId, Set<Long> cartIds, Long ucDoctorId) {
        // 1.查询用户购物车信息
        List<OrderShopCartDO> orderShopCartDOList;
        if (Objects.nonNull(ucDoctorId)) {
            orderShopCartDOList = shopCartService.queryUserCanByItemV2(userId, cartIds);
        } else {
            orderShopCartDOList = shopCartService.queryUserCanByItem(userId, cartIds);
        }
        if (CollectionUtil.isEmpty(orderShopCartDOList)) {
            return Lists.newArrayList();
        }
        Map<String, Long> uniqueKeyCartIdMap = orderShopCartDOList.stream().collect(Collectors.toMap(orderShopCartDO -> orderShopCartDO.getBusinessId() + "_" + orderShopCartDO.getBusinessType(), OrderShopCartDO::getId, (v1, v2) -> v1));
        // 2.根据用户的购物车id，查询所有的治疗方案信息
        List<MallPrescriptionReq> mallPrescriptionReqList = orderShopCartDOList.stream()
                .collect(Collectors.groupingBy(OrderShopCartDO::getBusinessType, Collectors.mapping(OrderShopCartDO::getBusinessId, Collectors.toList())))
                .entrySet().stream()
                .map(businessTypeAndIdEntry -> MallPrescriptionReq.builder().prescriptionType(businessTypeAndIdEntry.getKey()).prescriptionIdList(businessTypeAndIdEntry.getValue()).build())
                .collect(Collectors.toList());
        MallPrescriptionResponse treatmentPlanInfo;
        MallTreatmentPlanReq treatmentPlanReq = MallTreatmentPlanReq.builder().mallPrescriptionReqList(mallPrescriptionReqList).ucDoctorId(ucDoctorId).build();
        try {
            treatmentPlanInfo = prescriptionRemoteService.getTreatmentPlanInfoV2(treatmentPlanReq);
        } catch (Exception e) {
            qiWeiMessageUtil.sendQwMessage(null, QiWeiMessageUtil.QUERY_RECOMMEND_FAILED, String.valueOf(userId), JSONUtil.toJsonStr(cartIds));
            throw e;
        }
        if (Objects.isNull(treatmentPlanInfo) || CollectionUtil.isEmpty(treatmentPlanInfo.getTreatmentPlanInfoVOList())) {
            //qiWeiMessageUtil.sendQwMessage(null, QiWeiMessageUtil.QUERY_RECOMMEND_FAILED, String.valueOf(userId), JSONUtil.toJsonStr(cartIds));
            log.error("根据购物车中的处方id未查询到治疗方案信息,可能是部分处方信息不全,不进行业务处理，当前的用户id为：{},购物车id为：{}", userId, JSONUtil.toJsonStr(CollectionUtil.isEmpty(cartIds) ? uniqueKeyCartIdMap.values() : cartIds));
            return Lists.newArrayList();
        }
        // 3.数据结构转换
        List<UserShopCartResponse.ShopCartRecommendInfoResponse> shopCartRecommendInfoResponseList = buildUserShopCartResponse(treatmentPlanInfo.getTreatmentPlanInfoVOList(), uniqueKeyCartIdMap);
        // 4.排序和分组
        return sortAndGroupShopCart(shopCartRecommendInfoResponseList);
    }

    private List<UserShopCartResponse> sortAndGroupShopCart(List<UserShopCartResponse.ShopCartRecommendInfoResponse> shopCartRecommendInfoResponseList) {
        if (CollectionUtil.isEmpty(shopCartRecommendInfoResponseList)) {
            return Lists.newArrayList();
        }
        // 1.找出最后一次开方的医生
        Long lastRecommendUcDoctorId = shopCartRecommendInfoResponseList.stream()
                .max(Comparator.comparing(UserShopCartResponse.ShopCartRecommendInfoResponse::getCreateTime))
                .orElseThrow(() -> new BusinessException("获取开方时间失败"))
                .getUcDoctorId();
        // 2.对结果按照医生分组,并且每个医生的治疗方案按创建时间倒序
        Map<Long, List<UserShopCartResponse.ShopCartRecommendInfoResponse>> ucDoctorIdShopCartListMap = shopCartRecommendInfoResponseList.stream()
                .collect(Collectors.groupingBy(
                        UserShopCartResponse.ShopCartRecommendInfoResponse::getUcDoctorId,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparing(UserShopCartResponse.ShopCartRecommendInfoResponse::getCreateTime).reversed())
                                        .collect(Collectors.toList())
                        )
                ));
        List<UserShopCartResponse> userShopCartResponseList = Lists.newArrayListWithCapacity(ucDoctorIdShopCartListMap.size());
        // 3.最后一次开方的医生治疗方案信息
        List<UserShopCartResponse.ShopCartRecommendInfoResponse> lastRecommendInfoResponseList = ucDoctorIdShopCartListMap.remove(lastRecommendUcDoctorId);
        UserShopCartResponse.ShopCartRecommendInfoResponse lastRecommendInfoResponse = lastRecommendInfoResponseList.get(0);
        UserShopCartResponse lastUserShopCartResponse = UserShopCartResponse.builder()
                .doctorId(lastRecommendInfoResponse.getDoctorId())
                .ucDoctorId(lastRecommendInfoResponse.getUcDoctorId())
                .doctorName(lastRecommendInfoResponse.getDoctorName())
                .shopCartRecommendInfoList(lastRecommendInfoResponseList)
                .build();
        userShopCartResponseList.add(lastUserShopCartResponse);
        // 4.拼接剩余的治疗方案信息
        ucDoctorIdShopCartListMap.forEach((ucDoctorId, recommendInfoResponseList) -> {
            UserShopCartResponse.ShopCartRecommendInfoResponse shopCartRecommendInfoResponse = recommendInfoResponseList.get(0);
            UserShopCartResponse userShopCartResponse = UserShopCartResponse.builder()
                    .doctorId(shopCartRecommendInfoResponse.getDoctorId())
                    .ucDoctorId(shopCartRecommendInfoResponse.getUcDoctorId())
                    .doctorName(shopCartRecommendInfoResponse.getDoctorName())
                    .shopCartRecommendInfoList(recommendInfoResponseList)
                    .build();
            userShopCartResponseList.add(userShopCartResponse);
        });
        return userShopCartResponseList;
    }

    private List<UserShopCartResponse.ShopCartRecommendInfoResponse> buildUserShopCartResponse(List<TreatmentPlanInfoVO> treatmentPlanInfoVOList, Map<String, Long> uniqueKeyCartIdMap) {
        // 1.过滤出不符合条件的联合处方
        treatmentPlanInfoVOList.removeIf(treatmentPlanInfoVO -> {
            if (Objects.isNull(treatmentPlanInfoVO.getTreatmentPlanFee()) || treatmentPlanInfoVO.getTreatmentPlanFee() == 0) {
                log.error("当前联合处方价格为空或者等于0,属于问题数据,不在购物车中展示,联合处方编号为:{}", treatmentPlanInfoVO.getSerialNumber());
                return true;
            } else {
                return treatmentPlanInfoVO.getPrescriptionDetailList().stream().anyMatch(prescriptionDetailVO -> {
                    if (prescriptionDetailVO.getInvalidFlag() || prescriptionDetailVO.getExpireFlag() || prescriptionDetailVO.getBuyFlag()) {
                        log.error("当前处方的状态不正确，整个联合处方不在购物车中展示，处方的编号为：{}", prescriptionDetailVO.getSerialNumber());
                        return true;
                    } else {
                        return false;
                    }
                });
            }
        });
        if (CollectionUtil.isEmpty(treatmentPlanInfoVOList)) {
            log.error("当前用户不存在有效的治疗方案信息,不处理,购物车id为:{}", JSONUtil.toJsonStr(uniqueKeyCartIdMap.values()));
            return Lists.newArrayList();
        }
        // 2.获取sku名称和图片信息
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = Lists.newArrayList();
        Set<Integer> dosageTypeList = Sets.newHashSetWithExpectedSize(4);
        treatmentPlanInfoVOList.stream()
                .flatMap(treatmentPlanInfoVO -> treatmentPlanInfoVO.getPrescriptionDetailList().stream())
                .forEach(prescriptionDetailVO -> {
                    Integer prescriptionType = prescriptionDetailVO.getPrescriptionType();
                    if (ObjectUtil.notEqual(PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode(), prescriptionType) &&
                            ObjectUtil.notEqual(PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode(), prescriptionType)) {
                        // 对于非中药和协定处方类型，添加到SKU查询请求列表
                        prescriptionDetailVO.getPrescriptionRecommendInfoList().stream()
                                .flatMap(prescriptionRecommendInfoVO -> prescriptionRecommendInfoVO.getMedicineDetailVOList().stream())
                                .map(TreatmentPlanInfoVO.MedicineDetailVO::getSkuCode)
                                .filter(StrUtil::isNotBlank)
                                .map(skuCode -> QueryAgencySkuRequest.builder().skuCode(skuCode).recommendType(prescriptionType).build())
                                .forEach(queryAgencySkuRequestList::add);
                    } else {
                        dosageTypeList.add(prescriptionDetailVO.getDosageType());
                    }
                });
        Map<String, ProductDetailInfoDTO> skuCodeProductDetailInfoMap = skuPlusService.queryProductDetailsByRecommendDetailToSkuCodeMap(queryAgencySkuRequestList);
        Map<Integer, String> dosageTypeImageMap = productRemotePlusService.queryDefaultImageByDosageType(dosageTypeList);
        // 3.组装参数
        return treatmentPlanInfoVOList.stream().map(treatmentPlanInfoVO -> {
            UserShopCartResponse.ShopCartRecommendInfoResponse shopCartRecommendInfoResponse = UserShopCartResponse.ShopCartRecommendInfoResponse.builder()
                    .doctorId(treatmentPlanInfoVO.getDoctorId())
                    .ucDoctorId(treatmentPlanInfoVO.getUcDoctorId())
                    .doctorName(treatmentPlanInfoVO.getDoctorName())
                    .parentSerialNumber(treatmentPlanInfoVO.getSerialNumber())
                    .agencyId(Long.valueOf(treatmentPlanInfoVO.getAgencyId()))
                    // treatmentPlanInfoVO 类中的总价格没有包含问诊费
                    .medicineFee(treatmentPlanInfoVO.getTreatmentPlanFee())
                    .consultationFee(treatmentPlanInfoVO.getConsultationFee())
                    .treatmentPlanFee(treatmentPlanInfoVO.getTreatmentPlanFee() + treatmentPlanInfoVO.getConsultationFee())
                    .createTime(treatmentPlanInfoVO.getCreateTime())
                    .patientName(treatmentPlanInfoVO.getPatientName())
                    .expireAt(treatmentPlanInfoVO.getExpireAt())
                    .build();
            // 4.拼装子处方信息和sku信息
            List<UserShopCartResponse.RecommendSkuInfoResponse> allRecommendSkuInfoResponseList = Lists.newArrayList();
            List<Long> allCartIds = Lists.newArrayList();
            for (TreatmentPlanInfoVO.PrescriptionDetailVO prescriptionDetailVO : treatmentPlanInfoVO.getPrescriptionDetailList()) {
                // 设置购物车id
                allCartIds.add(uniqueKeyCartIdMap.get(prescriptionDetailVO.getPrescriptionId() + "_" + prescriptionDetailVO.getPrescriptionType()));
                // 子处方sku信息,根据处方类型设值
                for (TreatmentPlanInfoVO.PrescriptionRecommendInfoVO prescriptionRecommendInfoVO : prescriptionDetailVO.getPrescriptionRecommendInfoList()) {
                    if (ObjectUtil.equal(PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode(), prescriptionDetailVO.getPrescriptionType()) ||
                            ObjectUtil.equal(PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode(), prescriptionDetailVO.getPrescriptionType())) {
                        UserShopCartResponse.RecommendSkuInfoResponse skuInfoResponse = UserShopCartResponse.RecommendSkuInfoResponse.builder()
                                .prescriptionId(prescriptionDetailVO.getPrescriptionId())
                                .prescriptionType(prescriptionDetailVO.getPrescriptionType())
                                .serialNumber(prescriptionDetailVO.getSerialNumber())
                                .build();
                        if (ObjectUtil.equal(PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode(), prescriptionDetailVO.getPrescriptionType())) {
                            BigDecimal skuPayAmount = BigDecimal.ZERO;
                            for (TreatmentPlanInfoVO.PrescriptionRecommendInfoVO recommendInfoVO : prescriptionDetailVO.getPrescriptionRecommendInfoList()) {
                                for (TreatmentPlanInfoVO.MedicineDetailVO medicineDetailVO : recommendInfoVO.getMedicineDetailVOList()) {
                                    skuPayAmount = skuPayAmount.add(calSkuPayAmount(Boolean.TRUE, medicineDetailVO.getSaleFeeInfo(), null));
                                }
                            }
                            skuInfoResponse.setSkuPayAmount(NumberUtil.round(skuPayAmount, 2));
                            skuInfoResponse.setSkuName(CHINESE_RECOMMEND);
                        } else {
                            skuInfoResponse.setSkuPayAmount(NumberUtil.round(calSkuPayAmount(Boolean.TRUE, prescriptionRecommendInfoVO.getSaleFeeInfo(), null), 2));
                            skuInfoResponse.setSkuName(prescriptionRecommendInfoVO.getBusinessName());
                        }
                        skuInfoResponse.setSkuImage(dosageTypeImageMap.get(prescriptionDetailVO.getDosageType()));
                        allRecommendSkuInfoResponseList.add(skuInfoResponse);
                    } else {
                        List<UserShopCartResponse.RecommendSkuInfoResponse> infoResponseList = prescriptionRecommendInfoVO.getMedicineDetailVOList().stream().map(medicineDetailVO -> {
                            ProductDetailInfoDTO productDetailInfoDTO = skuCodeProductDetailInfoMap.getOrDefault(medicineDetailVO.getSkuCode(), new ProductDetailInfoDTO());
                            return UserShopCartResponse.RecommendSkuInfoResponse.builder()
                                    .prescriptionId(prescriptionDetailVO.getPrescriptionId())
                                    .prescriptionType(prescriptionDetailVO.getPrescriptionType())
                                    .serialNumber(prescriptionDetailVO.getSerialNumber())
                                    .skuCode(medicineDetailVO.getSkuCode())
                                    .skuName(productDetailInfoDTO.getSkuName())
                                    .skuImage(productDetailInfoDTO.getImageUrl())
                                    .quantity(BigDecimal.valueOf(medicineDetailVO.getSkuNum()))
                                    .skuPayAmount(NumberUtil.round(calSkuPayAmount(Boolean.FALSE, medicineDetailVO.getSaleFeeInfo(), medicineDetailVO.getSkuNum()), 2))
                                    .hasActivityPackage(prescriptionRecommendInfoVO.getPrescriptionBusinessType().equals(PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue()))
                                    .build();
                        }).collect(Collectors.toList());
                        allRecommendSkuInfoResponseList.addAll(infoResponseList);
                    }
                }
            }
            shopCartRecommendInfoResponse.setShopCartSkuInfoList(allRecommendSkuInfoResponseList);
            shopCartRecommendInfoResponse.setCartIds(allCartIds);
            return shopCartRecommendInfoResponse;
        }).collect(Collectors.toList());
    }

    /**
     * 根据商品政策信息计算商品实付单价
     *
     * @param saleFeeInfo
     * @param skuNum
     * @return 协定方返回实付总价, 其余返回实付单价
     */
    private BigDecimal calSkuPayAmount(Boolean agreementPrescriptionFlag, TreatmentPlanInfoVO.SaleFeeInfo saleFeeInfo, Integer skuNum) {
        if (Objects.isNull(saleFeeInfo)) {
            return BigDecimal.ZERO;
        }
        Long totalFinalPrice = Optional.ofNullable(saleFeeInfo.getStoreFinalTotalPrice()).orElse(BigDecimal.ZERO).add(Optional.ofNullable(saleFeeInfo.getDoctorSelfSetFee()).orElse(BigDecimal.ZERO)).longValue();
        if (agreementPrescriptionFlag) {
            return BigDecimalUtil.fen2Yuan(totalFinalPrice);
        }
        Long finalPrice = BigDecimal.valueOf(totalFinalPrice).divide(BigDecimal.valueOf(skuNum), RoundingMode.HALF_UP).longValue();
        return BigDecimalUtil.fen2Yuan(finalPrice);
    }

    /**
     * 购物车治疗方案价格计算
     *
     * @param cartIds
     * @param userId
     * @author liuqiuyi
     * @date 2025/1/10 15:31
     */
    @Override
    public CalPriceResponse calPriceV3(Set<Long> cartIds, Long userId) {
        log.info("购物车治疗方案价格计算,购物车id为:{},用户id为:{}", JSONUtil.toJsonStr(cartIds), userId);
        // 1.调用查询结果,获取购物车信息
        List<UserShopCartResponse> userShopCartResponseList = queryByUserIdV3(userId, cartIds, null);
        // 2.累加所有的治疗方案价格、问诊费价格
        List<UserShopCartResponse.ShopCartRecommendInfoResponse> shopCartRecommendInfoResponseList = userShopCartResponseList.stream().flatMap(userShopCartResponse -> userShopCartResponse.getShopCartRecommendInfoList().stream()).collect(Collectors.toList());
        long allTreatmentPlanFee = shopCartRecommendInfoResponseList.stream().mapToLong(UserShopCartResponse.ShopCartRecommendInfoResponse::getTreatmentPlanFee).reduce(Long::sum).orElse(0L);
        long allConsultationFee = shopCartRecommendInfoResponseList.stream().mapToLong(UserShopCartResponse.ShopCartRecommendInfoResponse::getConsultationFee).reduce(Long::sum).orElse(0L);
        if (allTreatmentPlanFee <= 0 && CollectionUtils.isNotEmpty(shopCartRecommendInfoResponseList)) {
            qiWeiMessageUtil.sendQwMessage(null, QiWeiMessageUtil.COMPUTE_RECOMMEND_FAILED, String.valueOf(userId), JSONUtil.toJsonStr(cartIds));
            throw new BusinessException("计算购物车价格失败,请联系管理员!");
        }
        return CalPriceResponse.builder()
                .totalPrice(BigDecimalUtil.fen2Yuan(allTreatmentPlanFee))
                .consultationFee(BigDecimalUtil.fen2Yuan(allConsultationFee))
                .build();
    }
}
