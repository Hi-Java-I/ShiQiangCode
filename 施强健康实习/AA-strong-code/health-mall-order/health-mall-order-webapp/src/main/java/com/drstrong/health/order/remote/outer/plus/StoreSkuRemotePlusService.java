package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.exception.ParamValiateException;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.PrescriptionRelationBusinessTypeEnum;
import com.drstrong.health.common.vo.prescription.TreatmentPlanInfoVO;
import com.drstrong.health.finance.model.request.policy.CommonPolicyInfoRequest;
import com.drstrong.health.finance.model.request.policy.DoctorTeamPolicyInfoRequest;
import com.drstrong.health.finance.model.response.policy.CommonPolicyInfoResponse;
import com.drstrong.health.finance.model.response.policy.DoctorTeamPolicyInfoResponse;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.model.old.prescription.CartPrescriptionDTO;
import com.drstrong.health.order.model.vo.OrderConfirmResultVO;
import com.drstrong.health.product.model.dto.product.ProductDiscountInfoVO;
import com.drstrong.health.product.model.request.medicine.QueryStoreSkuRequest;
import com.drstrong.health.product.model.request.product.BackCategoryInfoReq;
import com.drstrong.health.product.model.response.category.v4.BackCategorySearchVO;
import com.drstrong.health.product.model.response.medicine.OrderSkuInfoExtendVO;
import com.drstrong.health.product.model.response.product.OrderSkuInfoVO;
import com.drstrong.health.product.model.response.product.ProductInvoiceConfigVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.product.remote.api.store.StoreRemoteApi;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description 对商品服务远程接口二次封装
 * @since 2023/10/31
 */
@Service
@Slf4j
public class StoreSkuRemotePlusService {

    @Resource
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Resource
    private StoreRemoteApi storeRemoteApi;

    @Resource
    private DoctorRemotePlusService doctorRemotePlusService;

    @Resource
    private FinanceRemoteApiPlus financeRemoteApiPlus;

    /**
     * 批量获取处方sku信息
     *
     * @param cartPrescriptionDTO
     * @return
     */
    public OrderSkuInfoVO getStoreSkuInfo(OrderConfirmResultVO orderConfirmResultVO, CartPrescriptionDTO cartPrescriptionDTO) {
        Map<Long, List<Integer>> agreementPolicyIdMap = Maps.newHashMap();
        List<QueryStoreSkuRequest.StoreSkuInfo> storeSkuInfoList = Lists.newArrayList();
        List<DoctorTeamPolicyInfoRequest> doctorTeamPolicyInfoRequestList = Lists.newArrayList();
        Set<Long> doctorIds = cartPrescriptionDTO.getTreatmentPlanInfoVOList().stream().map(TreatmentPlanInfoVO::getDoctorId).collect(Collectors.toSet());
        Map<Long, Long> doctorTeamIdMap = doctorRemotePlusService.getTeamIdByDoctorId(doctorIds);
        for (TreatmentPlanInfoVO treatmentPlanInfoVO : cartPrescriptionDTO.getTreatmentPlanInfoVOList()) {
            for (TreatmentPlanInfoVO.PrescriptionDetailVO prescriptionDetailVO : treatmentPlanInfoVO.getPrescriptionDetailList()) {
                if (CollectionUtils.isEmpty(prescriptionDetailVO.getPrescriptionRecommendInfoList())) {
                    continue;
                }
                List<TreatmentPlanInfoVO.PrescriptionRecommendInfoVO> prescriptionRecommendInfoList = prescriptionDetailVO.getPrescriptionRecommendInfoList();
                Boolean chineseFlag = PrescriptionTypeEnum.checkChinesePrescriptionType(prescriptionDetailVO.getPrescriptionType());
                if (chineseFlag) {
                    //协定方、普通中药方
                    TreatmentPlanInfoVO.PrescriptionRecommendInfoVO prescriptionRecommendInfoVO = prescriptionRecommendInfoList.iterator().next();
                    if (PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(prescriptionDetailVO.getPrescriptionType())) {
                        DoctorTeamPolicyInfoRequest doctorTeamPolicyInfoRequest = new DoctorTeamPolicyInfoRequest();
                        doctorTeamPolicyInfoRequest.setUcDoctorId(treatmentPlanInfoVO.getUcDoctorId());
                        doctorTeamPolicyInfoRequest.setDoctorTeamId(doctorTeamIdMap.get(treatmentPlanInfoVO.getDoctorId()));
                        doctorTeamPolicyInfoRequest.setSkuCode(prescriptionRecommendInfoVO.getBusinessCode());
                        doctorTeamPolicyInfoRequest.setPolicyInfoOwnerIds(prescriptionRecommendInfoVO.getSaleFeeInfo().getPolicyInfoOwnerIds());
                        doctorTeamPolicyInfoRequestList.add(doctorTeamPolicyInfoRequest);
                        List<Integer> policyIdList = agreementPolicyIdMap.getOrDefault(treatmentPlanInfoVO.getUcDoctorId(), Lists.newArrayList());
                        Map<String, List<Integer>> policyOwnerMap = JSONObject.parseObject(prescriptionRecommendInfoVO.getPolicyValueInfo(), Map.class);
                        policyIdList.addAll(policyOwnerMap.get("1"));
                        agreementPolicyIdMap.put(treatmentPlanInfoVO.getUcDoctorId(), policyIdList);
                    }
                    for (TreatmentPlanInfoVO.MedicineDetailVO medicineDetailVO : prescriptionRecommendInfoVO.getMedicineDetailVOList()) {
                        QueryStoreSkuRequest.StoreSkuInfo storeSkuInfo = QueryStoreSkuRequest.StoreSkuInfo.builder()
                                .recommendId(prescriptionDetailVO.getPrescriptionId())
                                .serialNumber(prescriptionDetailVO.getSerialNumber())
                                .skuId(medicineDetailVO.getSkuId())
                                .quantity(medicineDetailVO.getSkuNum())
                                .recommendType(prescriptionDetailVO.getPrescriptionType())
                                .build();
                        if (PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode().equals(prescriptionDetailVO.getPrescriptionType())) {
                            DoctorTeamPolicyInfoRequest doctorTeamPolicyInfoRequest = new DoctorTeamPolicyInfoRequest();
                            doctorTeamPolicyInfoRequest.setUcDoctorId(treatmentPlanInfoVO.getUcDoctorId());
                            doctorTeamPolicyInfoRequest.setDoctorTeamId(doctorTeamIdMap.get(treatmentPlanInfoVO.getDoctorId()));
                            doctorTeamPolicyInfoRequest.setSkuCode(medicineDetailVO.getSkuCode());
                            doctorTeamPolicyInfoRequest.setPolicyInfoOwnerIds(medicineDetailVO.getSaleFeeInfo().getPolicyInfoOwnerIds());
                            doctorTeamPolicyInfoRequestList.add(doctorTeamPolicyInfoRequest);
                            OrderSkuInfoExtendVO.SkuIncentivePolicyInfo incentivePolicyInfo = OrderSkuInfoExtendVO.SkuIncentivePolicyInfo.builder()
                                    .sourceType(prescriptionRecommendInfoVO.getPrescriptionBusinessType())
                                    .sourceCode(prescriptionRecommendInfoVO.getBusinessCode())
                                    .quantity(prescriptionRecommendInfoVO.getQuantity())
                                    .skuNum(medicineDetailVO.getSkuNum())
                                    .policyId(medicineDetailVO.getPolicyId())
                                    .policyValueInfo(medicineDetailVO.getPolicyValueInfo())
                                    .policyExtendInfo(medicineDetailVO.getPolicyExtendInfo())
                                    .saleFeeInfo(BeanUtil.copyProperties(medicineDetailVO.getSaleFeeInfo(), OrderSkuInfoExtendVO.SaleFeeInfo.class))
                                    .build();
                            storeSkuInfo.setSkuIncentivePolicyInfoList(Lists.newArrayList(incentivePolicyInfo));
                        }
                        storeSkuInfoList.add(storeSkuInfo);
                    }
                } else {
                    /**
                     * 最新版本: 新收入模式
                     * 西药处方包含: 单药品政策(西药 + 健康药品)、套餐、推荐处方
                     * 原则: 处方实例中的单个商品价格必须一致！！！
                     *  - 例如一个西药处方实例包含多个推荐处方和单药品,此时没有活动套餐
                     *  - 如果存在活动套餐,则不存在包含相同sku的推荐处方和单药品
                     */
                    Map<Long, QueryStoreSkuRequest.StoreSkuInfo> storeSkuInfoMap = Maps.newHashMap();
                    for (TreatmentPlanInfoVO.PrescriptionRecommendInfoVO prescriptionRecommendInfoVO : prescriptionRecommendInfoList) {
                        List<TreatmentPlanInfoVO.MedicineDetailVO> medicineDetailVOList = prescriptionRecommendInfoVO.getMedicineDetailVOList();
                        if (CollectionUtils.isEmpty(medicineDetailVOList)) {
                            continue;
                        }
                        for (TreatmentPlanInfoVO.MedicineDetailVO medicineDetailVO : medicineDetailVOList) {
                            QueryStoreSkuRequest.StoreSkuInfo storeSkuInfo = storeSkuInfoMap.get(medicineDetailVO.getSkuId());
                            if (Objects.nonNull(storeSkuInfo)) {
                                storeSkuInfo.setQuantity(storeSkuInfo.getQuantity() + medicineDetailVO.getSkuNum());
                            } else {
                                DoctorTeamPolicyInfoRequest doctorTeamPolicyInfoRequest = new DoctorTeamPolicyInfoRequest();
                                doctorTeamPolicyInfoRequest.setUcDoctorId(treatmentPlanInfoVO.getUcDoctorId());
                                doctorTeamPolicyInfoRequest.setDoctorTeamId(doctorTeamIdMap.get(treatmentPlanInfoVO.getDoctorId()));
                                doctorTeamPolicyInfoRequest.setSkuCode(medicineDetailVO.getSkuCode());
                                doctorTeamPolicyInfoRequest.setPolicyInfoOwnerIds(medicineDetailVO.getSaleFeeInfo().getPolicyInfoOwnerIds());
                                doctorTeamPolicyInfoRequestList.add(doctorTeamPolicyInfoRequest);
                                storeSkuInfo = QueryStoreSkuRequest.StoreSkuInfo.builder()
                                        .recommendId(prescriptionDetailVO.getPrescriptionId())
                                        .serialNumber(prescriptionDetailVO.getSerialNumber())
                                        .skuId(medicineDetailVO.getSkuId())
                                        .recommendType(prescriptionDetailVO.getPrescriptionType())
                                        .quantity(medicineDetailVO.getSkuNum())
                                        .build();
                            }
                            //商品政策明细(例如:西药处方的sku同时来源于推荐处方和单药品)
                            List<OrderSkuInfoExtendVO.SkuIncentivePolicyInfo> skuIncentivePolicyInfoList = Optional.ofNullable(storeSkuInfo.getSkuIncentivePolicyInfoList()).orElse(Lists.newArrayList());
                            skuIncentivePolicyInfoList.addAll(prescriptionRecommendInfoVO.getMedicineDetailVOList().stream().filter(s -> s.getSkuId().equals(medicineDetailVO.getSkuId())).map(s -> OrderSkuInfoExtendVO.SkuIncentivePolicyInfo.builder()
                                    .sourceType(prescriptionRecommendInfoVO.getPrescriptionBusinessType())
                                    .sourceCode(prescriptionRecommendInfoVO.getBusinessCode())
                                    .quantity(prescriptionRecommendInfoVO.getQuantity())
                                    .skuNum(medicineDetailVO.getSkuNum())
                                    .policyId(medicineDetailVO.getPolicyId())
                                    .policyValueInfo(medicineDetailVO.getPolicyValueInfo())
                                    .policyExtendInfo(medicineDetailVO.getPolicyExtendInfo())
                                    .saleFeeInfo(BeanUtil.copyProperties(medicineDetailVO.getSaleFeeInfo(), OrderSkuInfoExtendVO.SaleFeeInfo.class))
                                    .build()).collect(Collectors.toList()));
                            storeSkuInfo.setSkuIncentivePolicyInfoList(skuIncentivePolicyInfoList);
                            if (PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue().equals(prescriptionRecommendInfoVO.getPrescriptionBusinessType())) {
                                storeSkuInfo.setPackageCode(prescriptionRecommendInfoVO.getBusinessCode());
                            }
                            storeSkuInfoMap.put(storeSkuInfo.getSkuId(), storeSkuInfo);
                        }
                    }
                    storeSkuInfoList.addAll(storeSkuInfoMap.values());
                }
            }
        }
        Map<Long, Map<String, DoctorTeamPolicyInfoResponse>> doctorTeamolicyInfos = financeRemoteApiPlus.getDoctorTeamPolicyInfos(doctorTeamPolicyInfoRequestList);
        cartPrescriptionDTO.setDoctorTeamolicyInfos(doctorTeamolicyInfos);
        Boolean hasAddress = orderConfirmResultVO.getHasAddress();
        QueryStoreSkuRequest queryStoreSkuRequest = QueryStoreSkuRequest.builder()
                .storeId(cartPrescriptionDTO.getStoreId())
                .agencyId(cartPrescriptionDTO.getAgencyId())
                .needQueryPriority(orderConfirmResultVO.getHasAddress())
                .needQueryStock(hasAddress)
                .needQuerySupplierPostage(hasAddress)
                .storeSkuInfoList(storeSkuInfoList)
                .build();
        if (CollectionUtil.isNotEmpty(cartPrescriptionDTO.getVirtualGoodsInfoList())) {
            List<QueryStoreSkuRequest.StoreSkuInfo> virtualStoreSkuInfoList = cartPrescriptionDTO.getVirtualGoodsInfoList().stream().map(virtualGoodsInfo -> QueryStoreSkuRequest.StoreSkuInfo.builder()
                    .recommendId(virtualGoodsInfo.getRecommendId())
                    .skuCode(virtualGoodsInfo.getSkuCode())
                    .quantity(virtualGoodsInfo.getQuantity())
                    .build()).collect(Collectors.toList());
            queryStoreSkuRequest.setVirtualStoreSkuInfoList(virtualStoreSkuInfoList);
        }
        Map<Long, CommonPolicyInfoResponse> agreementPolicyMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(agreementPolicyIdMap)) {
            List<CommonPolicyInfoResponse> commonPolicyInfoResponses = Lists.newArrayList();
            agreementPolicyIdMap.forEach((ucDoctorId, policyIdList) -> {
                CommonPolicyInfoRequest request = new CommonPolicyInfoRequest();
                request.setUcDoctorId(ucDoctorId);
                request.setPolicyInfoOwnerIds(policyIdList.stream().map(Long::valueOf).collect(Collectors.toList()));
                commonPolicyInfoResponses.addAll(financeRemoteApiPlus.simpleQueryRecommendPolicy(request));
            });
            agreementPolicyMap.putAll(commonPolicyInfoResponses.stream().collect(Collectors.toMap(s -> Long.valueOf(s.getPolicyInfoOwnerId()), dto -> dto, (v1, v2) -> v1)));
        }
        cartPrescriptionDTO.setAgreementPolicyMap(agreementPolicyMap);
        if (hasAddress) {
            queryStoreSkuRequest.setAreaId(orderConfirmResultVO.getCityId());
        }
        ResultVO<OrderSkuInfoVO> orderSkuInfoVOResultVO;
        try {
            log.info("StoreSkuRemotePlusService.getStoreSkuInfo start invoke productBussinessRemoteApi.getStoreSkuList,queryStoreSkuRequest:{}", JSONObject.toJSONString(queryStoreSkuRequest));
            orderSkuInfoVOResultVO = productBussinessRemoteApi.getStoreSkuList(queryStoreSkuRequest);
            if (Objects.isNull(orderSkuInfoVOResultVO) || Objects.isNull(orderSkuInfoVOResultVO.getData()) || !Objects.equals(OrderConstant.SUCCEED, orderSkuInfoVOResultVO.getCode())) {
                log.error("调用获取商品信息远程接口失败,请求参数:param:{}", queryStoreSkuRequest);
                throw new ParamValiateException("获取商品信息异常");
            }
            log.info("StoreSkuRemotePlusService.getStoreSkuInfo end invoke productBussinessRemoteApi.getStoreSkuList,orderSkuInfoVOResultVO:{}", JSONObject.toJSONString(orderSkuInfoVOResultVO));
        } catch (
                Exception e) {
            log.error("invoke StoreSkuRemotePlusService.queryStoreSku an error occurred,param:{}", queryStoreSkuRequest, e);
            throw new ParamValiateException("获取商品信息异常");
        }
        return orderSkuInfoVOResultVO.getData();
    }

    public Map<String, ProductInvoiceConfigVO> getSkuInvoiceInfoToMap(Set<String> skuCodeList) {
        return getSkuInvoiceInfo(skuCodeList).stream().collect(Collectors.toMap(ProductInvoiceConfigVO::getSkuCode, dto -> dto, (v1, v2) -> v1));
    }

    /**
     * 查询商品税率信息
     *
     * @param skuCodeList
     * @return
     */
    public List<ProductInvoiceConfigVO> getSkuInvoiceInfo(Set<String> skuCodeList) {
        try {
            ResultVO<List<ProductInvoiceConfigVO>> listResultVO = productBussinessRemoteApi.getSkuInvoiceInfo(skuCodeList);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("获取sku的税率失败,参数为:{},返回值为:{}", JSONUtil.toJsonStr(skuCodeList), JSONUtil.toJsonStr(listResultVO));
                return Lists.newArrayList();
            }
            return listResultVO.getData();
        } catch (Exception e) {
            log.error("invoke productBussinessRemoteApi.getSkuInvoiceInfo an error occurred,param:{}", JSONUtil.toJsonStr(skuCodeList), e);
            return Lists.newArrayList();
        }
    }

    /**
     * 查询商品优惠信息
     *
     * @param codeList
     * @return
     */
    public List<ProductDiscountInfoVO> getDiscountInfo(Set<String> codeList) {
        try {
            ResultVO<List<ProductDiscountInfoVO>> listResultVO = productBussinessRemoteApi.getDiscountInfo(codeList);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("查询商品优惠信息失败,参数为:{},返回值为:{}", JSONUtil.toJsonStr(codeList), JSONUtil.toJsonStr(listResultVO));
                return Lists.newArrayList();
            }
            return listResultVO.getData();
        } catch (Exception e) {
            log.error("invoke productBussinessRemoteApi.getDiscountInfo an error occurred,param:{}", JSONUtil.toJsonStr(codeList), e);
            return Lists.newArrayList();
        }
    }

    /**
     * 查询商品后台分类信息
     *
     * @param backCategoryIdList
     * @return
     */
    public List<BackCategorySearchVO> getBackCategoryInfo(Set<Long> backCategoryIdList) {
        try {
            BackCategoryInfoReq categoryInfoReq = BackCategoryInfoReq.builder()
                    .backCategoryIdList(backCategoryIdList)
                    .build();
            ResultVO<List<BackCategorySearchVO>> listResultVO = productBussinessRemoteApi.getBackCategoryInfo(categoryInfoReq);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("查询商品后台分类信息失败,参数为:{},返回值为:{}", JSONUtil.toJsonStr(backCategoryIdList), JSONUtil.toJsonStr(listResultVO));
                return Lists.newArrayList();
            }
            return listResultVO.getData();
        } catch (Exception e) {
            log.error("invoke productBussinessRemoteApi.getBackCategoryInfo an error occurred,param:{}", JSONUtil.toJsonStr(backCategoryIdList), e);
            return Lists.newArrayList();
        }
    }

    /**
     * 校验店铺发票信息是否配置
     *
     * @param storeId
     * @return
     */
    public Boolean checkStoreInvoiceInfo(Long storeId) {
        try {
            ResultVO<Boolean> listResultVO = storeRemoteApi.checkStoreInvoiceInfo(storeId);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("校验店铺发票信息是否配置失败,参数为:{},返回值为:{}", JSONUtil.toJsonStr(storeId), storeId);
                return Boolean.FALSE;
            }
            return listResultVO.getData();
        } catch (Exception e) {
            log.error("invoke productBussinessRemoteApi.checkStoreInvoiceInfo an error occurred,param:{}", storeId, e);
            return Boolean.FALSE;
        }
    }

}
