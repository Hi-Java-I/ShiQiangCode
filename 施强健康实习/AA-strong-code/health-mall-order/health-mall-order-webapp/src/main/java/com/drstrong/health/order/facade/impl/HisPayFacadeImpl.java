package com.drstrong.health.order.facade.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.order.facade.HisPayFacade;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.entity.OrderItemPrescriptionDO;
import com.drstrong.health.order.model.response.order.RecommDetailResponse;
import com.drstrong.health.order.remote.outer.plus.PrescriptionRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.SkuPlusService;
import com.drstrong.health.order.remote.outer.plus.UserRemotePlusService;
import com.drstrong.health.order.service.IOrderItemPrescriptionService;
import com.drstrong.health.order.service.IOrderItemService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.product.model.dto.medicine.MedicineUsageDTO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomExtendBO;
import com.naiterui.ehp.bp.bo.recommend.WesternSkuDetailDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2023/9/26 11:09
 */
@Slf4j
@Service
public class HisPayFacadeImpl implements HisPayFacade {
    @Resource
    private IOrderService orderService;

    @Resource
    IOrderItemPrescriptionService orderItemPrescriptionService;

    @Resource
    IOrderItemService orderItemService;

    @Resource
    PrescriptionRemotePlusService prescriptionRemotePlusService;

    @Resource
    UserRemotePlusService userRemotePlusService;

    @Resource
    SkuPlusService skuPlusService;

    /**
     * 查询西药的处方详情
     * <p/>移动医保支付需要
     *
     * @author liuqiuyi
     * @date 2023/9/26 11:08
     */
    @Override
    public List<RecommDetailResponse> queryWesternRecommDetail(Set<String> westernOrderParentSnList) {
        if (CollectionUtil.isEmpty(westernOrderParentSnList)) {
            log.info("查询医保需要的订单信息时，参数为空，不处理");
            return Lists.newArrayList();
        }
        // 1.根据父订单号,获取子订单集合
        List<OrderDO> subOrderList = orderService.findSubOrdersByParentOrderSns(Lists.newArrayList(westernOrderParentSnList));
        if (CollectionUtil.isEmpty(subOrderList)) {
            log.info("根据订单编号未找到对应子订单,参数为:{}", subOrderList);
            return Lists.newArrayList();
        }
        // 2.根据子订单id,获取关联的处方id
        Set<String> subOrderSnList = subOrderList.stream().map(OrderDO::getOrderSn).collect(Collectors.toSet());
        List<OrderItemPrescriptionDO> orderItemPrescriptionList = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(subOrderSnList);
        if (CollectionUtil.isEmpty(orderItemPrescriptionList)) {
            log.info("未获取到订单扩展信息,参数为:{}", JSONUtil.toJsonStr(westernOrderParentSnList));
            return Lists.newArrayList();
        }
        // 3.按照订单id分组
        Map<String, List<OrderItemPrescriptionDO>> orderSnOrderItemPrescriptionListMap = orderItemPrescriptionList.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getOrderSn));
        // 4.获取订单对应的医生id
        Map<String, Long> subOrderSnDoctorIdMap = orderItemService.findItemsByOrderSns(Lists.newArrayList(subOrderSnList))
                .stream().collect(Collectors.toMap(OrderItemDO::getOrderSn, OrderItemDO::getDoctorId, (v1, v2) -> v1));
        // 5.获取医生id集合,处方id集合,skuId 集合
        List<Long> doctorIds = Lists.newArrayList(subOrderSnDoctorIdMap.values());
        Set<Long> recommendIds = Sets.newHashSetWithExpectedSize(orderSnOrderItemPrescriptionListMap.values().size());
        Set<String> skuCodes = Sets.newHashSetWithExpectedSize(orderSnOrderItemPrescriptionListMap.values().size());
        orderSnOrderItemPrescriptionListMap.values().forEach(orderItems -> orderItems.forEach(orderItem -> {
            recommendIds.add(orderItem.getBusinessId());
            skuCodes.add(orderItem.getSkuCode());
        }));
        // 6.获取sku信息
        Map<String, MedicineUsageDTO> skuCodeMedicineUsageDTOMap = skuPlusService.queryMedicineUsageBySkuCodeToMap(skuCodes);
        // 7.查询处方信息,包含了诊断信息
        Map<Long, MedicationRecomExtendBO> recomIdMedicationRecomExtendBOMap = prescriptionRemotePlusService.queryRecomToMap(recommendIds);
        // 8.查询医生信息
        Map<Long, DoctorVO> idDoctorVoMap = userRemotePlusService.selectDoctorIds(doctorIds).stream().collect(Collectors.toMap(DoctorVO::getUcUserId, dto -> dto, (v1, v2) -> v1));
        // 9.组合参数返回
        return buildRecommDetailResponse(orderSnOrderItemPrescriptionListMap, recomIdMedicationRecomExtendBOMap, idDoctorVoMap, skuCodeMedicineUsageDTOMap);
    }

    private List<RecommDetailResponse> buildRecommDetailResponse(Map<String, List<OrderItemPrescriptionDO>> orderSnOrderItemPrescriptionListMap, Map<Long, MedicationRecomExtendBO> recomIdMedicationRecomExtendBOMap, Map<Long, DoctorVO> idDoctorVoMap, Map<String, MedicineUsageDTO> skuCodeMedicineUsageDTOMap) {
        List<RecommDetailResponse> recommDetailResponses = Lists.newArrayListWithCapacity(recomIdMedicationRecomExtendBOMap.size());
        List<String> orderSnList = Lists.newArrayList(orderSnOrderItemPrescriptionListMap.keySet());
        // 查询订单 skuCode 和 订单明细详情的对应关系
        Map<String, OrderItemDO> orderSnOrderItemDoMap = orderItemService.findItemsByOrderSns(orderSnList).stream().collect(Collectors.toMap(OrderItemDO::getSkuCode, dto -> dto, (v1, v2) -> v1));
        // 查询订单 skuCode 和 订单的对应关系
        Map<String, OrderDO> orderSnOrderDoMap = orderService.findByOrderSnList(orderSnList).stream().collect(Collectors.toMap(OrderDO::getOrderSn, dto -> dto, (v1, v2) -> v1));
        // 按订单循环组装返回值
        orderSnOrderItemPrescriptionListMap.forEach((orderSn, orderItemPrescriptionList) -> {
            // 按处方分组,循环设值
            Map<Long, List<OrderItemPrescriptionDO>> recomIdOrderItemPrescriptionListMap = orderItemPrescriptionList.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getBusinessId));
            recomIdOrderItemPrescriptionListMap.forEach((recomId, orderItemPrescriptions) -> {
                if (!recomIdMedicationRecomExtendBOMap.containsKey(recomId)) {
                    log.error("未获取到处方信息,处方id为:{}", recomId);
                    return;
                }
                MedicationRecomExtendBO medicationRecomExtendBO = recomIdMedicationRecomExtendBOMap.getOrDefault(recomId, new MedicationRecomExtendBO());
                // 设值医生信息
                DoctorVO doctorVO = idDoctorVoMap.getOrDefault(medicationRecomExtendBO.getUcDoctorId(), new DoctorVO());
                // 获取诊断信息
                List<RecommDetailResponse.WesternDiagnosisDetailDTO> westernDiagnosisDetailDTOList = buildWesternDiagnosisDetailDTO(recomIdMedicationRecomExtendBOMap.get(recomId));
                // 获取西药信息
                List<RecommDetailResponse.WesternMedicineDetailDTO> medicineDetailDTOList = buildWesternMedicineDetailDTO(orderItemPrescriptions, orderSnOrderItemDoMap, skuCodeMedicineUsageDTOMap, medicationRecomExtendBO.getWesternSkuDetailList());
                // 设值
                RecommDetailResponse westernRecommDetailResponse = new RecommDetailResponse();
                OrderDO order = orderSnOrderDoMap.getOrDefault(orderSn, new OrderDO());
                westernRecommDetailResponse.setB2cOrderId(order.getId());
                westernRecommDetailResponse.setB2cOrderSn(order.getOrderSn());
                westernRecommDetailResponse.setB2cParentOrderSn(order.getParentOrderSn());
                westernRecommDetailResponse.setB2cOrderCreateTime(Date.from(order.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant()));
                westernRecommDetailResponse.setDoctorId(doctorVO.getUcUserId());
                westernRecommDetailResponse.setDoctorName(doctorVO.getName());
                westernRecommDetailResponse.setDoctorNationMedicalCode(doctorVO.getNationMedicalCode());
                westernRecommDetailResponse.setDepartmentId(Long.valueOf(Optional.ofNullable(doctorVO.getDepartmentId()).orElse(-1)));
                westernRecommDetailResponse.setDepartmentName(doctorVO.getDepartmentName());
                westernRecommDetailResponse.setBusinessType(medicationRecomExtendBO.getRecomType());
                westernRecommDetailResponse.setBusinessId(medicationRecomExtendBO.getId());
                westernRecommDetailResponse.setBusinessSn(medicationRecomExtendBO.getSerialNumber());
                westernRecommDetailResponse.setTotalAmount(Long.valueOf(Optional.ofNullable(medicationRecomExtendBO.getOrderAmount()).orElse(0)));
                westernRecommDetailResponse.setBusinessCreateTime(medicationRecomExtendBO.getCreatedAt());
                westernRecommDetailResponse.setMedicineDetailDTOList(medicineDetailDTOList);
                westernRecommDetailResponse.setDiagnosisDetailDTOList(westernDiagnosisDetailDTOList);
                recommDetailResponses.add(westernRecommDetailResponse);
            });
        });
        return recommDetailResponses;
    }

    private List<RecommDetailResponse.WesternMedicineDetailDTO> buildWesternMedicineDetailDTO(List<OrderItemPrescriptionDO> orderItemPrescriptions, Map<String, OrderItemDO> orderSnOrderItemDOMap, Map<String, MedicineUsageDTO> skuCodeMedicineUsageDTOMap, List<WesternSkuDetailDTO> westernSkuDetailDtoList) {
        if (CollectionUtils.isEmpty(orderItemPrescriptions) || CollectionUtil.isEmpty(skuCodeMedicineUsageDTOMap)) {
            return Lists.newArrayList();
        }
        // 获取处方的sku用药信息
        Map<Long, WesternSkuDetailDTO> skuIdSkuDetailMap = Optional.ofNullable(westernSkuDetailDtoList).orElse(Lists.newArrayList())
                .stream().collect(Collectors.toMap(WesternSkuDetailDTO::getSkuId, dto -> dto, (v1, v2) -> v1));
        // 组装数据
        List<RecommDetailResponse.WesternMedicineDetailDTO> medicineDetailDTOList = Lists.newArrayListWithCapacity(orderItemPrescriptions.size());
        orderItemPrescriptions.forEach(orderItemPrescription -> {
            OrderItemDO orderItemDO = orderSnOrderItemDOMap.getOrDefault(orderItemPrescription.getSkuCode(), new OrderItemDO());
            MedicineUsageDTO medicineUsageDTO = skuCodeMedicineUsageDTOMap.getOrDefault(orderItemPrescription.getSkuCode(), new MedicineUsageDTO());
            WesternSkuDetailDTO westernSkuDetail = skuIdSkuDetailMap.getOrDefault(medicineUsageDTO.getSkuId(), new WesternSkuDetailDTO());
            RecommDetailResponse.WesternMedicineDetailDTO westernMedicineDetailDTO = RecommDetailResponse.WesternMedicineDetailDTO.builder()
                    .skuId(medicineUsageDTO.getSkuId())
                    .skuName(medicineUsageDTO.getSkuName())
                    .skuCode(medicineUsageDTO.getSkuCode())
                    .skuPackingSpec(medicineUsageDTO.getPackingSpec())
                    .packingUnit(medicineUsageDTO.getPackingUnit())
                    .salePrice(Optional.ofNullable(orderItemDO.getProductAmount()).map(Long::valueOf).orElse(null))
                    .quantity(orderItemDO.getQuantity())
                    .medicationDefaultUsageId(medicineUsageDTO.getMedicineUsageId())
                    .dosageCycle(westernSkuDetail.getDosageCycle())
                    .dosageCycleUnit(westernSkuDetail.getDosageCycleUnit())
                    .dosageCount(westernSkuDetail.getDosageCount())
                    .usageMethod(westernSkuDetail.getUsageMethod())
                    .usageTime(westernSkuDetail.getUsageTime())
                    .eachDosageCount(westernSkuDetail.getEachDosageCount())
                    .eachDoseUnit(westernSkuDetail.getEachDoseUnit())
                    .drugCycle(westernSkuDetail.getDrugCycle())
                    .drugCycleUnit(westernSkuDetail.getDrugCycleUnit())
                    .build();

            medicineDetailDTOList.add(westernMedicineDetailDTO);
        });
        return medicineDetailDTOList;
    }

    /**
     * 设置西医诊断信息
     */
    private List<RecommDetailResponse.WesternDiagnosisDetailDTO> buildWesternDiagnosisDetailDTO(MedicationRecomExtendBO medicationRecomExtendBO) {
        if (Objects.isNull(medicationRecomExtendBO) || CollectionUtils.isEmpty(medicationRecomExtendBO.getWesternDiagnosisDetailList())) {
            return Lists.newArrayList();
        }
        return BeanUtil.copyToList(medicationRecomExtendBO.getWesternDiagnosisDetailList(), RecommDetailResponse.WesternDiagnosisDetailDTO.class);
    }
}
