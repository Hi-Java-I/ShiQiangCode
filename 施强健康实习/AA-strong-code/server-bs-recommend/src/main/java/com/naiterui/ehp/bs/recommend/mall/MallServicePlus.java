package com.naiterui.ehp.bs.recommend.mall;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.Opt;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.dto.OrderChinesePrescriptionDetailDTO;
import com.drstrong.health.order.model.dto.OrderInfoDTO;
import com.drstrong.health.order.remote.api.order.OrderPrescriptionRemoteApi;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.MedicinePriceInfoVO;
import com.drstrong.health.product.model.dto.product.PackageDetailResponse;
import com.drstrong.health.product.model.dto.product.RecommendedPackageVO;
import com.drstrong.health.product.model.request.chinese.ChineseQueryDosageRequest;
import com.drstrong.health.product.model.request.chinese.QueryChineseSkuRequest;
import com.drstrong.health.product.model.request.incentive.QuerySkuPolicyIdRequest;
import com.drstrong.health.product.model.request.product.*;
import com.drstrong.health.product.model.request.store.AgencyStoreVO;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoExtendVO;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoVO;
import com.drstrong.health.product.model.response.product.ProductInfoVO;
import com.drstrong.health.product.model.response.product.RecommendProductPriceVO;
import com.drstrong.health.product.model.response.result.BusinessException;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.model.response.servicePackage.ServicePackageDetailVO;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.drstrong.health.product.model.response.store.delievy.DeliveryPriorityVO;
import com.drstrong.health.product.remote.api.chinese.ChineseRemoteApi;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.product.remote.api.product.SkuBusinessRemoteApi;
import com.drstrong.health.product.remote.api.store.DeliveryRemoteApi;
import com.drstrong.health.product.remote.model.ChineseMedicineDTO;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.bo.medication.MedicationDefaultUsageBO;
import com.naiterui.ehp.bp.constants.AgencyEnum;
import com.naiterui.ehp.bp.constants.ChineseConstant;
import com.naiterui.ehp.bs.recommend.bo.RecordHospitalBO;
import com.naiterui.ehp.bs.recommend.controller.v2.util.PatientUtil;
import com.naiterui.ehp.bs.recommend.dto.ChineseMedicationDTO;
import com.naiterui.ehp.bs.recommend.dto.MedicinePriceDTO;
import com.naiterui.ehp.bs.recommend.dto.StockQueryResult;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.util.PrescriptionCalUtil;
import com.naiterui.ehp.bs.recommend.vo.MedicationPriceVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.mall.MallPrescriptionDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

/**
 * 商城服务提供的接口处理
 *
 * @Author zkp
 * @Date 2022/8/6 19:59
 **/
@Slf4j
@Service
public class MallServicePlus {

    @Resource
    private ChineseRemoteApi chineseRemoteApi;

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private OrderRemoteApi orderRemoteApi;

    @Resource
    private DeliveryRemoteApi deliveryRemoteApi;

    @Resource
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Resource
    private SkuBusinessRemoteApi skuBusinessRemoteApi;

    @Resource
    private OrderPrescriptionRemoteApi orderPrescriptionRemoteApi;

    /**
     * 获取医生互联网医院id
     *
     * @return
     */
    public Long getDoctorAgencyId(Long ucDoctorId) {
        //获取医生互联网医院id
        Long doctorId = PatientUtil.getDoctorIdByUcDoctorId(ucDoctorId);
        log.info("根据 doctorId:{} 获取备案医院", doctorId);
        RecordHospitalBO recordHospital = doctorFeignClient.getRecordHospitalByDoctor(doctorId);
        log.info("doctorId:{}，备案医院：{}", doctorId, recordHospital);
        return recordHospital.getId().longValue();
    }

    /**
     * 根据id获取药材信息
     *
     * @param ids
     * @return
     */
    public List<ChineseMedicationDTO> getChineseMedicationByIds(List<Long> ids, Integer agencyId) {
        if (CollectionUtils.isEmpty(ids) || Objects.isNull(agencyId)) {
            return Lists.newArrayList();
        }
        QueryChineseSkuRequest request = buildQueryChineseSkuRequest(ids, agencyId);
        log.info("调用商城获取药材信息，request：{}", request);
        ResultVO<ProductInfoVO> resultVO = chineseRemoteApi.queryStoreSku(request);
        if (!Objects.equals(resultVO.getCode(), ResultVO.success().getCode())) {
            log.error("调用商城获取药材信息失败 msg:{}", resultVO.getMsg());
            return Lists.newArrayList();
        }
        return buildMedicineDetailDTO(resultVO.getData().getChineseSkuInfoExtendVOList());
    }

    private List<ChineseMedicationDTO> buildMedicineDetailDTO(List<ChineseSkuInfoExtendVO> chineseSkuExtendVOList) {
        return Optional.ofNullable(chineseSkuExtendVOList).orElse(Lists.newArrayList()).stream().filter(Objects::nonNull).map(skuExtendVO -> {
            ChineseMedicationDTO medicationDTO = new ChineseMedicationDTO();
            medicationDTO.setId(skuExtendVO.getMedicineId());
            medicationDTO.setName(skuExtendVO.getSkuName());
            medicationDTO.setGramPrice(BigDecimalUtil.F2Y(skuExtendVO.getPrice()));
            medicationDTO.setMaxDosage(skuExtendVO.getMaxDosage());
            medicationDTO.setCode(skuExtendVO.getSkuCode());
            return medicationDTO;
        }).collect(Collectors.toList());
    }

    private QueryChineseSkuRequest buildQueryChineseSkuRequest(List<Long> ids, Integer agencyId) {
        Set medicineIdList = new HashSet<>(ids);
        QueryChineseSkuRequest request = new QueryChineseSkuRequest();
        request.setAgencyId(agencyId.longValue());
        request.setMedicineIdList(medicineIdList);
        return request;
    }

    /**
     * 商城中药药材信息转换
     *
     * @param medicineDetails
     * @param summation
     * @return 处方总金额
     */
    public BigDecimal getMallMedicationDetailAndSummation(List<MedicineDetail> medicineDetails, Summation summation, Long doctorId, Integer agencyId, Integer postsNum) {
        BigDecimal prescriptionAmount = BigDecimal.ZERO;
        if (Objects.nonNull(doctorId)) {
            RecordHospitalBO recordHospital = doctorFeignClient.getRecordHospitalByDoctor(doctorId);
            agencyId = recordHospital.getId().intValue();
        }
        QueryChineseSkuRequest request = buildQueryChineseSkuRequest(medicineDetails.stream().map(MedicineDetail::getId).collect(Collectors.toList()), agencyId);
        log.info("调用商城获取药材信息，request：{}", request);
        ResultVO<ProductInfoVO> resultVO = chineseRemoteApi.queryStoreSku(request);
        if (!Objects.equals(resultVO.getCode(), ResultVO.success().getCode())) {
            log.error("调用商城获取药材信息失败 msg:{}", resultVO.getMsg());
            return prescriptionAmount;
        }
        BigDecimal prices = BigDecimal.ZERO;
        List<ChineseSkuInfoExtendVO> skuInfoExtendVOList = Optional.ofNullable(resultVO.getData().getChineseSkuInfoExtendVOList()).orElse(Lists.newArrayList());
        Map<Long, ChineseSkuInfoExtendVO> infoExtendVOMap = skuInfoExtendVOList.stream().collect(toMap(ChineseSkuInfoVO::getMedicineId, Function.identity()));
        for (MedicineDetail medicineDetail : medicineDetails) {
            ChineseSkuInfoExtendVO chineseSkuInfoExtendVO = infoExtendVOMap.get(medicineDetail.getId());
            if (Objects.isNull(chineseSkuInfoExtendVO)) {
                log.warn("未从商城中查询到最新的中药材信息，可能已经被删除，药材id为：{}", medicineDetail.getId());
                continue;
            }
            medicineDetail.setName(chineseSkuInfoExtendVO.getMedicineName());
            medicineDetail.setCode(chineseSkuInfoExtendVO.getSkuCode());
            medicineDetail.setGramPrice(BigDecimalUtil.F2Y(chineseSkuInfoExtendVO.getPrice()));
            medicineDetail.setPrice(BigDecimalUtil.F2Y(medicineDetail.getDecoctionGram().multiply(chineseSkuInfoExtendVO.getPrice()).setScale(2, BigDecimal.ROUND_HALF_UP)));

            medicineDetail.setTotalPrice(chineseSkuInfoExtendVO.getPrice().multiply(new BigDecimal(postsNum.toString())));
            prescriptionAmount = prescriptionAmount.add(PrescriptionCalUtil.calChinesePrice(chineseSkuInfoExtendVO.getPrice(), medicineDetail.getDecoctionMilliGram().intValue(), postsNum));

            prices = prices.add(medicineDetail.getPrice());
        }
        if (Objects.nonNull(summation)) {
            summation.setPrices(prices);
        }
        return prescriptionAmount;
    }

    /**
     * 获取处方关联订单药材信息
     *
     * @param medicineDetails
     * @param summation
     * @return 处方总金额
     */
    public BigDecimal getMallMedicationDetailAndSummationByOrder(List<MedicineDetail> medicineDetails, Summation summation, Long prescriptionId, Integer postsNum) {
        log.info("已购处方调用商城通过订单获取处订单方药材信息，prescriptionId：{}", prescriptionId);
        BigDecimal prescriptionAmount = BigDecimal.ZERO;
        List<OrderChinesePrescriptionDetailDTO> orderChinesePrescriptionList = null;
        try {
            orderChinesePrescriptionList = orderRemoteApi.getChinesePrescriptionInfo(prescriptionId);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (CollectionUtils.isEmpty(orderChinesePrescriptionList)) {
            log.warn("已购处方调用商城通过订单获取处订单方药材信息为空，处方id:{}", prescriptionId);
            return prescriptionAmount;
        }

        BigDecimal prices = BigDecimal.ZERO;
        Map<Long, OrderChinesePrescriptionDetailDTO> orderChinesePrescriptionMap = orderChinesePrescriptionList.stream().collect(toMap(OrderChinesePrescriptionDetailDTO::getProductId, Function.identity()));
        for (MedicineDetail medicineDetail : medicineDetails) {
            OrderChinesePrescriptionDetailDTO orderChinesePrescriptionDetailDTO = orderChinesePrescriptionMap.get(medicineDetail.getId());
            BigDecimal price = new BigDecimal(orderChinesePrescriptionDetailDTO.getProductAmount());
            medicineDetail.setName(orderChinesePrescriptionDetailDTO.getProductName());
            medicineDetail.setCode(orderChinesePrescriptionDetailDTO.getSkuCode());
            medicineDetail.setGramPrice(BigDecimalUtil.F2Y(price));
            medicineDetail.setPrice(BigDecimalUtil.F2Y(medicineDetail.getDecoctionGram().multiply(price).setScale(2, BigDecimal.ROUND_HALF_UP)));

            PrescriptionCalUtil.calChinesePrice(price, medicineDetail.getDecoctionMilliGram().intValue(), postsNum);

            medicineDetail.setTotalPrice(price.multiply(new BigDecimal(postsNum.toString())));
            prescriptionAmount = prescriptionAmount.add(PrescriptionCalUtil.calChinesePrice(price, medicineDetail.getDecoctionMilliGram().intValue(), postsNum));

            prices = prices.add(medicineDetail.getPrice());
        }
        if (Objects.nonNull(summation)) {
            summation.setPrices(PrescriptionCalUtil.handleOneFenPrice(prices));
        }
        return prescriptionAmount;
    }


    public BigDecimal getCancelMallMedicationDetailAndSummationByOrder(List<MedicineDetail> medicineDetails, Summation summation, Long prescriptionId, Integer agencyId, Integer postsNum) {
        log.info("已取消处方调用商城通过订单获取处订单方药材信息，prescriptionId：{}, agencyId:{}", prescriptionId, agencyId);
        List<OrderChinesePrescriptionDetailDTO> orderChinesePrescriptionList = null;
        try {
            orderChinesePrescriptionList = orderRemoteApi.getChinesePrescriptionInfo(prescriptionId);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (CollectionUtils.isEmpty(orderChinesePrescriptionList)) {
            log.warn("已取消处方调用商城通过订单获取处订单方药材信息为空，处方id:{}", prescriptionId);
            //取实时价
            return getMallMedicationDetailAndSummation(medicineDetails, summation, null, agencyId, postsNum);
        } else {
            return getMallMedicationDetailAndSummationByOrder(medicineDetails, summation, prescriptionId, postsNum);
        }
    }


    /**
     * 校验处方订单状态
     *
     * @param prescriptionId
     * @param prescriptionType
     * @return
     */
    public Boolean checkPrecisionOrderStatus(Long prescriptionId, Integer prescriptionType) {
        log.info("调用商城获取中药处方订单信息 prescriptionId:{}, prescriptionType:{}", prescriptionId, prescriptionType);
        List<OrderInfoDTO> orderInfoDTOList = null;
        try {
            orderInfoDTOList = orderRemoteApi.getOrderByPrescriptionId(prescriptionId, prescriptionType);
        } catch (Exception e) {
            log.error("调用商城获取中药处方订单信息异常 prescriptionId:{}, prescriptionType:{}", prescriptionId, prescriptionType, e);
        }
        if (CollectionUtils.isEmpty(orderInfoDTOList)) {
            return Boolean.TRUE;
        }
        Boolean flag = Boolean.TRUE;
        for (OrderInfoDTO orderInfoDTO : orderInfoDTOList) {
            //非待付款或已取消或待审核 不可作废 ————————> 非取消订单不可作废
            if (!(OrderStatusEnum.isCanceled(orderInfoDTO.getOrderStatusCode()))) {
                log.info("prescriptionId:{}, 订单状态：{}, 不可作废", prescriptionId, orderInfoDTO.getOrderStatusCode());
                flag = Boolean.FALSE;
            }
        }
        return flag;
    }


    public void getPrice(List<MallPrescriptionDetailVO> mallPrescriptionDetailVOList) {
        if (CollectionUtils.isEmpty(mallPrescriptionDetailVOList)) {
            return;
        }

        Map<Integer, List<MallPrescriptionDetailVO>> agencyMap = mallPrescriptionDetailVOList.stream().collect(Collectors.groupingBy(MallPrescriptionDetailVO::getAgencyId));
        List<MallPrescriptionDetailVO> tongLu = agencyMap.get(AgencyEnum.TONGLU.getCode());
        List<MallPrescriptionDetailVO> haiNan = agencyMap.get(AgencyEnum.HAINAN.getCode());

        if (CollectionUtils.isNotEmpty(tongLu)) {
            QueryChineseSkuRequest request = buildQueryChineseSkuRequest(tongLu.stream().map(MallPrescriptionDetailVO::getSkuId).collect(Collectors.toList()), AgencyEnum.TONGLU.getCode());
            log.info("调用商城获取药材信息，request：{}", request);
            ResultVO<ProductInfoVO> resultVO = chineseRemoteApi.queryStoreSku(request);
            if (!Objects.equals(resultVO.getCode(), ResultVO.success().getCode())) {
                log.error("调用商城获取药材信息失败 msg:{}", resultVO.getMsg());
            }
            List<ChineseSkuInfoExtendVO> skuInfoExtendVOList = resultVO.getData().getChineseSkuInfoExtendVOList();
            Map<Long, ChineseSkuInfoExtendVO> infoExtendVOMap = skuInfoExtendVOList.stream().collect(toMap(ChineseSkuInfoVO::getMedicineId, Function.identity()));
            mallPrescriptionDetailVOList.forEach(item -> {
                ChineseSkuInfoExtendVO chineseSkuInfoExtendVO = infoExtendVOMap.get(item.getMedicineId());
                if (Objects.isNull(chineseSkuInfoExtendVO)) {
                    return;
                }
                item.setSalePrice(chineseSkuInfoExtendVO.getPrice().intValue());
            });
        }
        if (CollectionUtils.isNotEmpty(haiNan)) {
            QueryChineseSkuRequest request = buildQueryChineseSkuRequest(haiNan.stream().map(MallPrescriptionDetailVO::getSkuId).collect(Collectors.toList()), AgencyEnum.HAINAN.getCode());
            log.info("调用商城获取药材信息，request：{}", request);
            ResultVO<ProductInfoVO> resultVO = chineseRemoteApi.queryStoreSku(request);
            if (!Objects.equals(resultVO.getCode(), ResultVO.success().getCode())) {
                log.error("调用商城获取药材信息失败 msg:{}", resultVO.getMsg());
            }
            List<ChineseSkuInfoExtendVO> skuInfoExtendVOList = resultVO.getData().getChineseSkuInfoExtendVOList();
            Map<Long, ChineseSkuInfoExtendVO> infoExtendVOMap = skuInfoExtendVOList.stream().collect(toMap(ChineseSkuInfoVO::getMedicineId, Function.identity()));
            mallPrescriptionDetailVOList.forEach(item -> {
                ChineseSkuInfoExtendVO chineseSkuInfoExtendVO = infoExtendVOMap.get(item.getMedicineId());
                if (Objects.isNull(chineseSkuInfoExtendVO)) {
                    log.warn("未从商城中查询到最新的中药材信息，可能已经被删除，药材id为：{}", item.getMedicineId());
                    return;
                }
                item.setSalePrice(chineseSkuInfoExtendVO.getPrice().intValue());
            });
        }
    }

    /**
     * 根据医生 id,查询所属互联网医院店铺下所有存在倍数限制的中药材
     *
     * @param ucDoctorId 医生 id
     * @return map.key = 老的药材 id, value = 倍数
     * @author liuqiuyi
     * @date 2022/12/9 11:20
     */
    public Map<Long, Integer> queryAllDosage(Long ucDoctorId) {
        ChineseQueryDosageRequest chineseQueryDosageRequest = new ChineseQueryDosageRequest();
        chineseQueryDosageRequest.setUcDoctorId(ucDoctorId);
        try {
            ResultVO<List<ChineseSkuInfoVO>> listResultVO = chineseRemoteApi.queryAllDosage(chineseQueryDosageRequest);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke chineseRemoteApi.queryAllDosage result is null or error! result:{},param:{}", JSONUtil.toJsonStr(listResultVO), JSONUtil.toJsonStr(chineseQueryDosageRequest));
            } else {
                return Opt.ofNullable(listResultVO.getData()).orElse(Lists.newArrayList()).stream()
                        .collect(toMap(ChineseSkuInfoVO::getMedicineId, ChineseSkuInfoVO::getDosageValue, (v1, v2) -> v1));
            }
        } catch (Exception e) {
            log.error("invoke chineseRemoteApi.queryAllDosage an error occurred! param:{}", JSONUtil.toJsonStr(chineseQueryDosageRequest), e);
        }
        return Maps.newHashMap();
    }

    /**
     * 根据药材 id,查询药材的最大剂量
     *
     * @param medicineIds 药材 id
     * @return key = 药材 id, value = 最大剂量值
     * @author liuqiuyi
     * @date 2022/12/9 15:26
     */
    public Map<Long, BigDecimal> queryMaxDosageByMedicineId(Set<Long> medicineIds) {
        try {
            ResultVO<List<ChineseMedicineDTO>> listResultVO = chineseRemoteApi.getChineseMedicineDTOListByIds(medicineIds);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke chineseRemoteApi.getChineseMedicineDTOListByIds result is null or error! result:{},param:{}", JSONUtil.toJsonStr(listResultVO), JSONUtil.toJsonStr(medicineIds));
            } else {
                return Opt.ofNullable(listResultVO.getData()).orElse(Lists.newArrayList()).stream()
                        .collect(toMap(ChineseMedicineDTO::getId, ChineseMedicineDTO::getMaxDosage, (v1, v2) -> v1));
            }
        } catch (Exception e) {
            log.error("invoke chineseRemoteApi.getChineseMedicineDTOListByIds an error occurred! param:{}", JSONUtil.toJsonStr(medicineIds), e);
        }
        return Maps.newHashMap();
    }

    /**
     * 根据医生id获取店铺id
     *
     * @author liuqiuyi
     * @date 2022/12/20 16:54
     */
    public Long getStoreIdByDoctorId(Long ucDoctorId) {
        Long agencyId = getDoctorAgencyId(ucDoctorId);
        Assert.notNull(agencyId, "医生的互联网医院id为空，请检查");

        try {
            ResultVO<List<AgencyStoreVO>> listResultVO = chineseRemoteApi.listStoreByAgencyIds(Sets.newHashSet(agencyId));
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke deliveryRemoteApi.getDeliveryInfo result is null or error! result:{},param:{}", JSONUtil.toJsonStr(listResultVO), agencyId);
            } else {
                return Opt.ofNullable(listResultVO.getData()).map(agencyStoreVOS -> agencyStoreVOS.get(0)).orElse(new AgencyStoreVO()).getStoreId();
            }
        } catch (Exception e) {
            log.error("invoke chineseRemoteApi.listStoreByAgencyIds an error occurred! param:{}", agencyId, e);
        }
        return null;
    }

    /**
     * 根据医生id获取店铺id
     *
     * @author liuqiuyi
     * @date 2022/12/20 16:54
     */
    public Long getStoreIdByAgencyId(Long agencyId) {
        Assert.notNull(agencyId, "互联网医院id为空，请检查");

        try {
            ResultVO<List<AgencyStoreVO>> listResultVO = chineseRemoteApi.listStoreByAgencyIds(Sets.newHashSet(agencyId));
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke deliveryRemoteApi.getDeliveryInfo result is null or error! result:{},param:{}", JSONUtil.toJsonStr(listResultVO), agencyId);
            } else {
                return Opt.ofNullable(listResultVO.getData()).map(agencyStoreVOS -> agencyStoreVOS.get(0)).orElse(new AgencyStoreVO()).getStoreId();
            }
        } catch (Exception e) {
            log.error("invoke chineseRemoteApi.listStoreByAgencyIds an error occurred! param:{}", agencyId, e);
        }
        return null;
    }

    /**
     * 获取店铺的默认配送优先级
     *
     * @author liuqiuyi
     * @date 2022/12/20 16:27
     */
    public List<Long> getStoreDefaultDelivery(Long storeId) {
        Assert.notNull(storeId, "店铺id不能为空");
        try {
            ResultVO<DeliveryPriorityVO> remoteApiDeliveryInfo = deliveryRemoteApi.getDeliveryInfo(storeId);
            if (Objects.isNull(remoteApiDeliveryInfo) || !remoteApiDeliveryInfo.isSuccess()) {
                log.error("invoke deliveryRemoteApi.getDeliveryInfo result is null or error! result:{},param:{}", JSONUtil.toJsonStr(remoteApiDeliveryInfo), storeId);
            } else {
                return Opt.ofNullable(remoteApiDeliveryInfo.getData()).map(DeliveryPriorityVO::getDefaultDeliveries).orElse(Lists.newArrayList());
            }
        } catch (Exception e) {
            log.error("invoke deliveryRemoteApi.getDeliveryInfo an error occurred! param:{}", storeId, e);
        }
        return Lists.newArrayList();
    }

    /**
     * 获取店铺下sku的库存
     *
     * @return map.key = 供应商id   map.value.key = 药材id，map.value.value = 药材的库存数量
     * @author liuqiuyi
     * @date 2022/12/20 17:01
     */
    public Map<Long, Map<Long, BigDecimal>> queryStoreSku(Long storeId, Set<Long> medicineIdList, List<Long> storeDeliveryList) {
        Assert.notNull(storeId, "店铺id不能为空");
        Assert.notEmpty(medicineIdList, "药材id不能为空");

        QueryChineseSkuRequest queryChineseSkuRequest = new QueryChineseSkuRequest();
        queryChineseSkuRequest.setStoreId(storeId);
        queryChineseSkuRequest.setNeedQueryStock(Boolean.TRUE);
        queryChineseSkuRequest.setMedicineIdList(medicineIdList);
        try {
            log.info("invoke chineseRemoteApi.queryStoreSku param:{}", JSONUtil.toJsonStr(queryChineseSkuRequest));
            ResultVO<ProductInfoVO> productInfoVOResultVO = chineseRemoteApi.queryStoreSku(queryChineseSkuRequest);
            if (Objects.isNull(productInfoVOResultVO) || !productInfoVOResultVO.isSuccess()) {
                log.error("invoke chineseRemoteApi.queryStoreSku result is null or error! result:{},param:{},{}", JSONUtil.toJsonStr(productInfoVOResultVO), storeId, JSONUtil.toJsonStr(medicineIdList));
            } else {
                Map<Long, Map<Long, BigDecimal>> supplierIdMedicineIdStockNumMap = Maps.newHashMap();
                Optional.ofNullable(productInfoVOResultVO.getData()).map(ProductInfoVO::getChineseSkuInfoExtendVOList).orElse(Lists.newArrayList())
                        .forEach(chineseSkuInfoExtendVO -> {
                            // 库存信息
                            Optional.ofNullable(chineseSkuInfoExtendVO.getStockInfoVOList()).orElse(Lists.newArrayList()).forEach(stockInfoVO -> {
                                // 如果药材的供应商不在店铺的默认优先级下
                                if (!storeDeliveryList.contains(stockInfoVO.getSupplierId())) {
                                    return;
                                }
                                // 供应商不存在，新增到 map，存在设置供应商下的药材库存
                                supplierIdMedicineIdStockNumMap.putIfAbsent(stockInfoVO.getSupplierId(), Maps.newHashMap());
                                supplierIdMedicineIdStockNumMap.get(stockInfoVO.getSupplierId()).put(chineseSkuInfoExtendVO.getMedicineId(), stockInfoVO.getVirtualQuantity());
                            });
                        });
                return supplierIdMedicineIdStockNumMap;
            }
        } catch (Exception e) {
            log.error("invoke chineseRemoteApi.queryStoreSku an error occurred! param:{}", storeId, e);
        }
        return Maps.newHashMap();
    }

    public StockQueryResult queryStoreSkuV2(Long storeId, Set<Long> medicineIdList, List<Long> storeDeliveryList) {
        Assert.notNull(storeId, "店铺id不能为空");
        Assert.notEmpty(medicineIdList, "药材id不能为空");

        QueryChineseSkuRequest queryChineseSkuRequest = new QueryChineseSkuRequest();
        queryChineseSkuRequest.setStoreId(storeId);
        queryChineseSkuRequest.setNeedQueryStock(Boolean.TRUE);
        queryChineseSkuRequest.setMedicineIdList(medicineIdList);
        try {
            log.info("invoke chineseRemoteApi.queryStoreSkuv2 param:{}", JSONUtil.toJsonStr(queryChineseSkuRequest));
            ResultVO<ProductInfoVO> productInfoVOResultVO = chineseRemoteApi.queryStoreSku(queryChineseSkuRequest);
            if (Objects.isNull(productInfoVOResultVO) || !productInfoVOResultVO.isSuccess()) {
                log.error("invoke chineseRemoteApi.queryStoreSkuv2 result is null or error! result:{},param:{},{}", JSONUtil.toJsonStr(productInfoVOResultVO), storeId, JSONUtil.toJsonStr(medicineIdList));
                return new StockQueryResult(null, Maps.newHashMap());
            } else {
                ProductInfoVO productInfoVO = productInfoVOResultVO.getData();
                Map<Long, Map<Long, BigDecimal>> supplierIdMedicineIdStockNumMap = Maps.newHashMap();
                // 过滤库存基于店铺配送列表
                Optional.ofNullable(productInfoVO).map(ProductInfoVO::getChineseSkuInfoExtendVOList).orElse(Lists.newArrayList())
                        .forEach(chineseSkuInfoExtendVO -> {
                            Optional.ofNullable(chineseSkuInfoExtendVO.getStockInfoVOList()).orElse(Lists.newArrayList()).forEach(stockInfoVO -> {
                                if (!storeDeliveryList.contains(stockInfoVO.getSupplierId())) {
                                    return;
                                }
                                supplierIdMedicineIdStockNumMap.putIfAbsent(stockInfoVO.getSupplierId(), Maps.newHashMap());
                                supplierIdMedicineIdStockNumMap.get(stockInfoVO.getSupplierId()).put(chineseSkuInfoExtendVO.getMedicineId(), stockInfoVO.getVirtualQuantity());
                            });
                        });
                return new StockQueryResult(productInfoVO, supplierIdMedicineIdStockNumMap);
            }
        } catch (Exception e) {
            log.error("invoke chineseRemoteApi.queryStoreSkuV2 an error occurred! param:{}", storeId, e);
            return new StockQueryResult(null, Maps.newHashMap());
        }
    }

    public List<MedicationPriceVO> queryPrescriptionMedicationPrice(Integer type, List<Long> ids) {
        Assert.notEmpty(ids, "药品id不能为空");
        List<MedicationPriceVO> result = new ArrayList<>();
        try {
            Long ucUserId = UserUtil.getUserId();
            int agencyId = getDoctorAgencyId(ucUserId).intValue();
            if (ObjectUtil.equals(ChineseConstant.CHINESE, type)) {
                List<ChineseMedicationDTO> medicationList = getChineseMedicationByIds(ids, agencyId);
                if (CollectionUtils.isNotEmpty(medicationList)) {
                    result = medicationList.stream()
                            .filter(obj -> Optional.ofNullable(obj.getGramPrice()).isPresent())
                            .map(obj -> new MedicationPriceVO(obj.getId(), obj.getGramPrice().setScale(2, RoundingMode.HALF_UP).toString()))
                            .collect(Collectors.toList());
                }
            }
        } catch (Exception e) {
            log.error("MallServicePlus.queryPrescriptionMedicinePrice error! param:{}", type, ids, e);
        }
        return result;
    }

    /**
     * 计算处方商品总价格(不包含中药)
     *
     * @param medicinePriceDTO
     * @return
     */
    public RecommendProductPriceVO getRecommendProductPrice(MedicinePriceDTO medicinePriceDTO) {
        if (CollectionUtil.isEmpty(medicinePriceDTO.getMedicineInfoList())) {
            return new RecommendProductPriceVO();
        }
        try {
            Long ucUserId = UserUtil.getUserId();
            int agencyId = getDoctorAgencyId(ucUserId).intValue();
            Boolean allowDiscount = medicinePriceDTO.getAllowDiscount();
            if (CollectionUtils.isNotEmpty(medicinePriceDTO.getMedicineInfoList())) {
                List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
                for (MedicinePriceDTO.MedicineInfo medicineInfo : medicinePriceDTO.getMedicineInfoList()) {
                    recommendSkuInfoList.add(RecommendSkuInfo.builder()
                            .skuId(medicineInfo.getSkuId())
                            .quantity(medicineInfo.getQuantity())
                            .allowDiscount(allowDiscount)
                            .build());
                }
                RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                        .agencyId(agencyId)
                        .recommendSkuInfoList(recommendSkuInfoList)
                        .build();
                return productBussinessRemoteApi.getRecommendProductPrice(recommendSkuRequest).getData();
            }
        } catch (Exception e) {
            log.error("MallServicePlus.getMedicationNewestPrice error! medicinePriceDTO:{}", JSONUtil.toJsonStr(medicinePriceDTO));
            throw new BusinessException("处方价格商品计算异常");
        }
        return null;
    }

    /**
     * 根据老的skuId查询最新的sku信息
     *
     * @author liuqiuyi
     * @date 2024/4/1 21:14
     */
    public List<ProductDetailInfoDTO> queryProductDetailsByAgencySku(List<QueryAgencySkuRequest> queryAgencySkuRequestList) {
        try {
            ResultVO<List<ProductDetailInfoDTO>> listResultVO = skuBusinessRemoteApi.queryProductDetailsByAgencySku(queryAgencySkuRequestList);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke skuBusinessRemoteApi.queryProductDetailsByAgencySku result is null or error! result:{},param:{}", JSONUtil.toJsonStr(listResultVO), JSONUtil.toJsonStr(queryAgencySkuRequestList));
            } else {
                return listResultVO.getData();
            }
        } catch (Exception e) {
            log.error("skuBusinessRemoteApi.queryProductDetailsByAgencySku error!param:{}", JSONUtil.toJsonStr(queryAgencySkuRequestList), e);
        }
        return Lists.newArrayList();
    }

    public List<SkuBaseDetailInfoResponse> querySkuBaseDetailInfoBySkuCodes(List<QueryAgencySkuRequest> queryAgencySkuRequestList) {
        log.info("invoke skuBusinessRemoteApi.querySkuBaseDetailInfoBySkuCodes param:{}", JSONUtil.toJsonStr(queryAgencySkuRequestList));
        try {
            ResultVO<List<SkuBaseDetailInfoResponse>> result = skuBusinessRemoteApi.querySkuBaseDetailInfoBySkuCodes(queryAgencySkuRequestList);
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.error("invoke skuBusinessRemoteApi.querySkuBaseDetailInfoBySkuCodes result is null or error! result:{},param:{}", JSONUtil.toJsonStr(result), JSONUtil.toJsonStr(queryAgencySkuRequestList));
            } else {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("skuBusinessRemoteApi.querySkuBaseDetailInfoBySkuCodes error!param:{}", JSONUtil.toJsonStr(queryAgencySkuRequestList), e);
        }
        return Lists.newArrayList();
    }

    public List<PackageDetailResponse> getPackageDetailInfoList(PackageDetailReq packageDetailReq) {
        log.info("invoke productBussinessRemoteApi.getPackageDetailInfoList param:{}", JSONUtil.toJsonStr(packageDetailReq));
        try {
            ResultVO<List<PackageDetailResponse>> packageDetailInfoResult = productBussinessRemoteApi.getPackageDetailInfoList(packageDetailReq);
            if (Objects.isNull(packageDetailInfoResult) || !packageDetailInfoResult.isSuccess()) {
                log.error("invoke productBussinessRemoteApi.getPackageDetailInfoList result is null or error! result:{},param:{}", JSONUtil.toJsonStr(packageDetailInfoResult), JSONUtil.toJsonStr(packageDetailReq));
            } else {
                return packageDetailInfoResult.getData();
            }
        } catch (Exception e) {
            log.error("productBussinessRemoteApi.getPackageDetailInfoList error!param:{}", JSONUtil.toJsonStr(packageDetailReq), e);
        }
        return Lists.newArrayList();
    }

    public List<PrescriptionRecommendedVO> getRecommendedMedicineList(RecommendedMedicineReq recommendedMedicineReq) {
        log.info("invoke productBussinessRemoteApi.getRecommendedMedicineList param:{}", JSONUtil.toJsonStr(recommendedMedicineReq));
        try {
            ResultVO<List<PrescriptionRecommendedVO>> recommendedMedicineListResultVO = productBussinessRemoteApi.getRecommendedMedicineList(recommendedMedicineReq);
            if (Objects.isNull(recommendedMedicineListResultVO) || !recommendedMedicineListResultVO.isSuccess()) {
                log.error("invoke productBussinessRemoteApi.getRecommendedMedicineList result is null or error! result:{},param:{}", JSONUtil.toJsonStr(recommendedMedicineListResultVO), JSONUtil.toJsonStr(recommendedMedicineReq));
            } else {
                return recommendedMedicineListResultVO.getData();
            }
        } catch (Exception e) {
            log.error("productBussinessRemoteApi.getRecommendedMedicineList error!param:{}", JSONUtil.toJsonStr(recommendedMedicineReq), e);
        }
        return Lists.newArrayList();
    }

    public List<RecommendedPackageVO> getRecommendedPackageVOList(RecommendedPackageReq recommendedMedicineReq) {
        log.info("invoke productBussinessRemoteApi.getRecommendedPackageVOList param:{}", JSONUtil.toJsonStr(recommendedMedicineReq));
        try {
            ResultVO<List<RecommendedPackageVO>> recommendedMedicineListResultVO = productBussinessRemoteApi.getRecommendedPackageVOList(recommendedMedicineReq);
            if (Objects.isNull(recommendedMedicineListResultVO) || !recommendedMedicineListResultVO.isSuccess()) {
                log.error("invoke productBussinessRemoteApi.getRecommendedPackageVOList result is null or error! result:{},param:{}", JSONUtil.toJsonStr(recommendedMedicineListResultVO), JSONUtil.toJsonStr(recommendedMedicineReq));
            } else {
                return recommendedMedicineListResultVO.getData();
            }
        } catch (Exception e) {
            log.error("productBussinessRemoteApi.getRecommendedPackageVOList error!param:{}", JSONUtil.toJsonStr(recommendedMedicineReq), e);
        }
        return Lists.newArrayList();
    }

    public List<MedicineDetailInfoVO> querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq medicineDetailReq) {
//        log.info("invoke productBussinessRemoteApi.getMedicineDetailInfoList param:{}", JSONUtil.toJsonStr(medicineDetailReq));
        try {
            ResultVO<List<MedicineDetailInfoVO>> medicineDetailInfoResult = productBussinessRemoteApi.getMedicineDetailInfoList(medicineDetailReq);
            if (Objects.isNull(medicineDetailInfoResult) || !medicineDetailInfoResult.isSuccess()) {
                log.error("invoke productBussinessRemoteApi.getMedicineDetailInfoList result is null or error! result:{},param:{}", JSONUtil.toJsonStr(medicineDetailInfoResult), JSONUtil.toJsonStr(medicineDetailReq));
            } else {
//                log.info("end invoke productBussinessRemoteApi.getMedicineDetailInfoList result:{}", JSONUtil.toJsonStr(medicineDetailInfoResult.getData()));
                return medicineDetailInfoResult.getData();
            }
        } catch (Exception e) {
            log.error("productBussinessRemoteApi.getMedicineDetailInfoList error!param:{}", JSONUtil.toJsonStr(medicineDetailReq), e);
        }
        return Lists.newArrayList();
    }

    public RecommendProductPriceVO getRecommendProductPrice(RecommendSkuRequest recommendSkuRequest) {
        log.info("invoke productBussinessRemoteApi.getRecommendProductPrice param:{}", JSONUtil.toJsonStr(recommendSkuRequest));
        try {
            ResultVO<RecommendProductPriceVO> productPriceVOResultVO = productBussinessRemoteApi.getRecommendProductPrice(recommendSkuRequest);
            if (Objects.isNull(productPriceVOResultVO) || !productPriceVOResultVO.isSuccess()) {
                log.error("invoke productBussinessRemoteApi.getRecommendProductPrice result is null or error! result:{},param:{}", JSONUtil.toJsonStr(productPriceVOResultVO), JSONUtil.toJsonStr(recommendSkuRequest));
            } else {
                return productPriceVOResultVO.getData();
            }
        } catch (Exception e) {
            log.error("productBussinessRemoteApi.getRecommendProductPrice error!param:{}", JSONUtil.toJsonStr(recommendSkuRequest), e);
        }
        return null;
    }


    public Map<String, Long> getSkuPolicyId(QuerySkuPolicyIdRequest querySkuPolicyIdRequest) {
        log.info("invoke productBussinessRemoteApi.getSkuPolicyId param:{}", JSONUtil.toJsonStr(querySkuPolicyIdRequest));
        try {
            ResultVO<Map<String, Long>> skuPolicyIdResp = productBussinessRemoteApi.getSkuPolicyId(querySkuPolicyIdRequest);
            if (Objects.isNull(skuPolicyIdResp) || !skuPolicyIdResp.isSuccess()) {
                log.error("invoke productBussinessRemoteApi.getSkuPolicyId result is null or error! result:{},param:{}", JSONUtil.toJsonStr(querySkuPolicyIdRequest), JSONUtil.toJsonStr(skuPolicyIdResp));
            } else {
                Map<String, Long> data = skuPolicyIdResp.getData();
                log.info("政策id查询结果,result:{}", JSONUtil.toJsonStr(data));
                return data;
            }
        } catch (Exception e) {
            log.error("productBussinessRemoteApi.getSkuPolicyId error!param:{}", JSONUtil.toJsonStr(querySkuPolicyIdRequest), e);
        }
        return MapUtil.newHashMap();
    }

    public List<MedicationDefaultUsageBO> getMedicineDefaultUsage(Set<Long> skuIds) {
        log.info("invoke productBussinessRemoteApi.getMedicineDefaultUsage param:{}", JSONUtil.toJsonStr(skuIds));
        try {
            ResultVO<List<MedicationDefaultUsageBO>> defaultUsageResp = productBussinessRemoteApi.getMedicineDefaultUsage(skuIds);
            if (Objects.isNull(defaultUsageResp) || !defaultUsageResp.isSuccess()) {
                log.error("invoke productBussinessRemoteApi.getMedicineDefaultUsage result is null or error! result:{},param:{}", JSONUtil.toJsonStr(defaultUsageResp), JSONUtil.toJsonStr(skuIds));
            } else {
                List<MedicationDefaultUsageBO> data = defaultUsageResp.getData();
                log.info("默认用法用量查询结果,result:{}", JSONUtil.toJsonStr(data));
                return data;
            }
        } catch (Exception e) {
            log.error("productBussinessRemoteApi.getMedicineDefaultUsage error!param:{}", JSONUtil.toJsonStr(skuIds), e);
        }
        return Collections.emptyList();
    }

    public ProductInfoVO queryChineseStoreSku(QueryChineseSkuRequest chineseSkuRequest) {
        log.info("invoke chineseRemoteApi.queryStoreSku param:{}", JSONUtil.toJsonStr(chineseSkuRequest));
        try {
            ResultVO<ProductInfoVO> productInfoVOResultVO = chineseRemoteApi.queryStoreSku(chineseSkuRequest);
            if (Objects.isNull(productInfoVOResultVO) || !productInfoVOResultVO.isSuccess()) {
                log.error("invoke chineseRemoteApi.queryStoreSku result is null or error! result:{},param:{}", JSONUtil.toJsonStr(productInfoVOResultVO), JSONUtil.toJsonStr(chineseSkuRequest));
            } else {
                ProductInfoVO data = productInfoVOResultVO.getData();
                log.info("chineseRemoteApi.queryStoreSku,result:{}", JSONUtil.toJsonStr(data));
                return data;
            }
        } catch (Exception e) {
            log.error("chineseRemoteApi.queryStoreSku error!param:{}", JSONUtil.toJsonStr(chineseSkuRequest), e);
        }
        return null;
    }

    public List<MedicinePriceInfoVO> getMedicinePriceInfo(QueryMedicinePriceReq queryMedicinePriceReq) {
        log.info("invoke productBussinessRemoteApi.getMedicinePriceInfo param:{}", JSONUtil.toJsonStr(queryMedicinePriceReq));
        try {
            ResultVO<List<MedicinePriceInfoVO>> resultVO = productBussinessRemoteApi.getMedicinePriceInfo(queryMedicinePriceReq);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke productBussinessRemoteApi.getMedicinePriceInfo result is null or error! result:{},param:{}", JSONUtil.toJsonStr(resultVO), JSONUtil.toJsonStr(queryMedicinePriceReq));
            } else {
                List<MedicinePriceInfoVO> data = resultVO.getData();
                log.info("productBussinessRemoteApi.getMedicinePriceInfo,result:{}", JSONUtil.toJsonStr(data));
                return data;
            }
        } catch (Exception e) {
            log.error("productBussinessRemoteApi.getMedicinePriceInfo error!param:{}", JSONUtil.toJsonStr(queryMedicinePriceReq), e);
        }
        return CollUtil.newArrayList();
    }

    public ServicePackageDetailVO matchServicePackage(Long agencyId, BigDecimal policyFee) {
        log.info("invoke productBussinessRemoteApi.matchServicePackage agencyId:{},policyFee:{}", agencyId, policyFee);
        try {
            ResultVO<ServicePackageDetailVO> resultVO = productBussinessRemoteApi.matchServicePackage(agencyId, policyFee);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke productBussinessRemoteApi.matchServicePackage result is null or error! result:{},agencyId:{},policyFee:{}", JSONUtil.toJsonStr(resultVO), agencyId, policyFee);
            } else {
                ServicePackageDetailVO data = resultVO.getData();
                log.info("productBussinessRemoteApi.matchServicePackage,result:{}", JSONUtil.toJsonStr(data));
                return data;
            }
        } catch (Exception e) {
            log.error("productBussinessRemoteApi.matchServicePackage error!agencyId:{},policyFee:{}", agencyId, policyFee, e);
        }
        return null;
    }

    public List<ServicePackageDetailVO> batchMatchServicePackage(Long agencyId, BigDecimal policyFee, BigDecimal doctorSelfSetFee) {
        log.info("invoke productBussinessRemoteApi.batchMatchServicePackage agencyId:{},policyFee:{}", agencyId, policyFee);
        try {
            ResultVO<List<ServicePackageDetailVO>> result = productBussinessRemoteApi.batchMatchServicePackage(agencyId, policyFee, doctorSelfSetFee);
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.error("invoke productBussinessRemoteApi.batchMatchServicePackage result is null or error! result:{},agencyId:{},policyFee:{}", JSONUtil.toJsonStr(result), agencyId, policyFee);
            } else {
                List<ServicePackageDetailVO> data = result.getData();
                log.info("productBussinessRemoteApi.batchMatchServicePackage,result:{}", JSONUtil.toJsonStr(data));
                return data;
            }
        } catch (Exception e) {
            log.error("productBussinessRemoteApi.batchMatchServicePackage error!agencyId:{},policyFee:{}", agencyId, policyFee, e);
        }
        return Collections.emptyList();
    }

    public Map<String, String> queryParentInstanceSnByCompleteOrder(List<String> parentInstanceSnList) {
        log.info("查询订单已签收的处方父SN，parentInstanceSnList:{}", parentInstanceSnList);
        try {
            Result<Map<String, String>> result = orderPrescriptionRemoteApi.queryParentInstanceSnByCompleteOrder(parentInstanceSnList);
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.error("查询订单已签收的处方父SN失败，parentInstanceSnList:{}", parentInstanceSnList);
            } else {
                log.info("查询订单已签收的处方父SN成功，result:{}", result);
                return result.getData();
            }
        } catch (Exception e) {
            log.error("查询订单已签收的处方父SN报错，parentInstanceSnList:{}, e:", parentInstanceSnList, e);
        }
        return Maps.newHashMap();
    }
}
