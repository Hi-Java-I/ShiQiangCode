package com.naiterui.ehp.bs.doctor.service.search.impl.strategy;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.prescription.ChineseCustomPrescriptionQueryVO;
import com.drstrong.health.common.vo.prescription.WesternCustomPrescriptionQueryVO;
import com.drstrong.health.common.vo.recom.*;
import com.drstrong.health.product.model.dto.product.ProductListInfoVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.doctor.constants.AggregateSearchConstants;
import com.naiterui.ehp.bs.doctor.fegin.plus.RecomFeignPlus;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.AggregateSearchResponse;
import com.naiterui.ehp.bs.doctor.request.pharmacy.AggregateSearchRequest;
import com.naiterui.ehp.bs.doctor.service.IMedicationBoxService;
import com.naiterui.ehp.bs.doctor.service.search.SearchStrategy;
import com.naiterui.ehp.bs.doctor.vo.HabitualMedicationVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CommonPrescriptionSearch implements SearchStrategy {


    @Resource
    private RecomFeignPlus recomFeignPlus;


    @Resource
    private IMedicationBoxService medicationBoxService;
    @Value("#{${doctor.agg.limit.map:{chineseAndWestern:3,health:3,commonly:3,protocol:3,recommend:3}}}")
    private Map<String, Integer> aggLimitMap;


    @Override
    public List<AggregateSearchResponse> search(AggregateSearchRequest request) {
        // 这里执行常用药方的搜索逻辑
        log.info("常用方查询:{}", JSON.toJSONString(request));
        if (Objects.equals(AggregateSearchConstants.COMMON_PRESCRIPTION_TYPE_HABITUAL, request.getCommonPrescriptionType())) {
            // 习惯用药
            switch (request.getCategoryId().intValue()) {
                case AggregateSearchConstants.CATEGORY_CHINESE_AND_WESTERN_MEDICINE:
                    // 中西药处理逻辑
                    return handleChineseAndWesternMedicine(request);
                case AggregateSearchConstants.CATEGORY_HEALTH_MEDICINE:
                    // 健康药品处理逻辑
                    return handleHealthMedicine(request);
                case AggregateSearchConstants.CATEGORY_PROTOCOL_PRESCRIPTION:
                    // 协定方处理逻辑
                    return handleProtocolPrescription(request);
                default:
                    log.warn("无效的 categoryId: {}", request.getCategoryId());
                    break;
            }
        }
        if (Objects.equals(AggregateSearchConstants.COMMON_PRESCRIPTION_TYPE_COMMON, request.getCommonPrescriptionType())) {
            //常用方
            request.setNum(request.getIsAgg() ? aggLimitMap.get("commonly") : request.getNum());
            switch (request.getCategoryId().intValue()) {
                case AggregateSearchConstants.CATEGORY_COMMON_WESTERN_MEDICINE:
                    //常用中药方
                case AggregateSearchConstants.CATEGORY_COMMON_CHINESE_MEDICINE:
                    //常用西药方
                    return handleCommonChineseAndWesternMedicine(request);
                default:
                    log.warn("无效的 categoryId: {}", request.getCategoryId());
                    break;
            }
        }
        return Lists.newArrayList(new AggregateSearchResponse());
    }

    private List<AggregateSearchResponse> handleCommonChineseAndWesternMedicine(AggregateSearchRequest request) {
        WesternCustomPrescriptionQueryVO westernQueryVO = new WesternCustomPrescriptionQueryVO();
        westernQueryVO.setKeyword(request.getKey());
        westernQueryVO.setDoctorId(request.getDoctorId());
        westernQueryVO.setPage(request.getPage());
        westernQueryVO.setNum(request.getNum());
        List<HotRecomInfoVO> hotRecomInfoVOS = recomFeignPlus.westernCustomPrescriptionV2(westernQueryVO);
        ChineseCustomPrescriptionQueryVO chineseQueryVO = new ChineseCustomPrescriptionQueryVO();
        chineseQueryVO.setKeyword(request.getKey());
        chineseQueryVO.setDoctorId(request.getDoctorId());
        chineseQueryVO.setPage(request.getPage());
        chineseQueryVO.setNum(request.getNum());
        List<ChineseCustomPrescriptionSubVO> chineseCustomPrescriptionVOS = recomFeignPlus.chineseCustomPrescriptionV2(chineseQueryVO);
        List<CommonWesternOrChinesePrescription> commonWesternOrChinesePrescriptions = new ArrayList<>();
        //处理西药
        if (CollUtil.isNotEmpty(hotRecomInfoVOS)) {
            hotRecomInfoVOS.forEach(w -> {
                CommonWesternOrChinesePrescription commonWesternOrChinesePrescription = new CommonWesternOrChinesePrescription();
                commonWesternOrChinesePrescription.setPrescriptionType(0);
                commonWesternOrChinesePrescription.setId(w.getId());
                commonWesternOrChinesePrescription.setName(w.getName());
                commonWesternOrChinesePrescription.setDiagnosis(w.getDiagnosis());
                commonWesternOrChinesePrescription.setWesternMedicineDetails(w.getSkus());
                commonWesternOrChinesePrescription.setGroupName(w.getGroupName());
                commonWesternOrChinesePrescription.setCreatedAt(w.getCreatedAt());
                commonWesternOrChinesePrescriptions.add(commonWesternOrChinesePrescription);
            });
        }
        //处理中药
        if (ObjectUtil.notEqual(AggregateSearchConstants.CATEGORY_COMMON_CHINESE_MEDICINE, request.getCategoryId().intValue())
                && CollUtil.isNotEmpty(chineseCustomPrescriptionVOS)) {
            chineseCustomPrescriptionVOS.forEach(c -> {
                CommonWesternOrChinesePrescription commonWesternOrChinesePrescription = new CommonWesternOrChinesePrescription();
                commonWesternOrChinesePrescription.setPrescriptionType(1);
                commonWesternOrChinesePrescription.setId(c.getId());
                commonWesternOrChinesePrescription.setName(c.getName());
                commonWesternOrChinesePrescription.setDiagnosis(c.getDiagnosesList().stream().map(DiagnosesVO::getName).collect(Collectors.toList()));
                commonWesternOrChinesePrescription.setChineseMedicineDetails(c.getMedicineDetails());
                commonWesternOrChinesePrescription.setCreatedAt(c.getCreatedAt());
                commonWesternOrChinesePrescriptions.add(commonWesternOrChinesePrescription);
            });
        }
        commonWesternOrChinesePrescriptions.sort(Comparator.comparing(CommonWesternOrChinesePrescription::getCreatedAt).reversed());
        // 分页处理
        int totalCount = commonWesternOrChinesePrescriptions.size();
        int currPage = request.getPage();
        int pageSize = request.getNum();
        int startIndex = (currPage - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalCount);
        List<CommonWesternOrChinesePrescription> paginatedList = commonWesternOrChinesePrescriptions.subList(startIndex, endIndex);
        PageResult<CommonWesternOrChinesePrescription> result = new PageResult<>(paginatedList, totalCount, pageSize, currPage);
        AggregateSearchResponse aggregateSearchResponse = new AggregateSearchResponse();
        aggregateSearchResponse.setSort(request.getSort());
        aggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.COMMON_PRESCRIPTION.getValue());
        CommonPrescriptionVO commonPrescriptionVO = new CommonPrescriptionVO();
        commonPrescriptionVO.setWesternOrChinesePrescription(result);
        aggregateSearchResponse.setCommonPrescription(commonPrescriptionVO);
        return Lists.newArrayList(aggregateSearchResponse);
    }

    /**
     * 协定方
     *
     * @param request
     * @return
     */
    private List<AggregateSearchResponse> handleProtocolPrescription(AggregateSearchRequest request) {
        HabitualMedicationVO medicationBoxList = medicationBoxService.getMedicationBoxList(request.getUcDoctorId(), AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), request.getKey(), request.getPage(), request.getNum());
        PageResult<ProtocolPrescriptionVO> protocolPrescriptionList = medicationBoxList.getProtocolPrescriptionList();
        AggregateSearchResponse aggregateSearchResponse = new AggregateSearchResponse();
        CommonPrescriptionVO commonPrescriptionVO = new CommonPrescriptionVO();
        commonPrescriptionVO.setProtocolPrescriptionVO(protocolPrescriptionList);
        aggregateSearchResponse.setSort(request.getSort());
        aggregateSearchResponse.setCommonPrescription(commonPrescriptionVO);
        aggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.COMMON_PRESCRIPTION.getValue());
        return Lists.newArrayList(aggregateSearchResponse);
    }

    /**
     * 健康药品
     *
     * @param request
     * @return
     */
    private List<AggregateSearchResponse> handleHealthMedicine(AggregateSearchRequest request) {
        HabitualMedicationVO medicationBoxList = medicationBoxService.getMedicationBoxList(request.getUcDoctorId(), AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue(), request.getKey(), request.getPage(), request.getNum());
        PageResult<ProductListInfoVO> healthMedicineList = medicationBoxList.getHealthMedicineList();
        AggregateSearchResponse aggregateSearchResponse = new AggregateSearchResponse();
        CommonPrescriptionVO commonPrescriptionVO = new CommonPrescriptionVO();
        List<com.drstrong.health.common.vo.recom.ProductListInfoVO> productListInfoVOS = healthMedicineList.getList().stream().map(w -> {
            com.drstrong.health.common.vo.recom.ProductListInfoVO productListInfoVO = new com.drstrong.health.common.vo.recom.ProductListInfoVO();
            BeanUtil.copyProperties(w, productListInfoVO);
            return productListInfoVO;
        }).collect(Collectors.toList());
        PageResult<com.drstrong.health.common.vo.recom.ProductListInfoVO> tPageResult = new PageResult<>(productListInfoVOS, healthMedicineList.getTotalCount(), healthMedicineList.getPageSize(), healthMedicineList.getCurrPage());
        commonPrescriptionVO.setProductListInfoVO(tPageResult);
        aggregateSearchResponse.setSort(request.getSort());
        aggregateSearchResponse.setCommonPrescription(commonPrescriptionVO);
        aggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.COMMON_PRESCRIPTION.getValue());
        return Lists.newArrayList(aggregateSearchResponse);
    }

    /**
     * 中西药
     *
     * @param request
     * @return
     */
    private List<AggregateSearchResponse> handleChineseAndWesternMedicine(AggregateSearchRequest request) {
        HabitualMedicationVO medicationBoxList = medicationBoxService.getMedicationBoxList(request.getUcDoctorId(), AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue(), request.getKey(), request.getPage(), request.getNum());
        PageResult<ProductListInfoVO> westernMedicineList = medicationBoxList.getWesternMedicineList();
        AggregateSearchResponse aggregateSearchResponse = new AggregateSearchResponse();
        CommonPrescriptionVO commonPrescriptionVO = new CommonPrescriptionVO();
        List<com.drstrong.health.common.vo.recom.ProductListInfoVO> productListInfoVOS = westernMedicineList.getList().stream().map(w -> {
            com.drstrong.health.common.vo.recom.ProductListInfoVO productListInfoVO = new com.drstrong.health.common.vo.recom.ProductListInfoVO();
            BeanUtil.copyProperties(w, productListInfoVO);
            return productListInfoVO;
        }).collect(Collectors.toList());
        PageResult<com.drstrong.health.common.vo.recom.ProductListInfoVO> tPageResult = new PageResult<>(productListInfoVOS, westernMedicineList.getTotalCount(), westernMedicineList.getPageSize(), westernMedicineList.getCurrPage());
        commonPrescriptionVO.setProductListInfoVO(tPageResult);
        aggregateSearchResponse.setSort(request.getSort());
        aggregateSearchResponse.setCommonPrescription(commonPrescriptionVO);
        aggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.COMMON_PRESCRIPTION.getValue());
        return Lists.newArrayList(aggregateSearchResponse);
    }

    /**
     * 常用中药方
     *
     * @param request
     * @return
     */
    private List<AggregateSearchResponse> handleCommonChineseMedicine(AggregateSearchRequest request) {
        ChineseCustomPrescriptionQueryVO queryVO = new ChineseCustomPrescriptionQueryVO();
        queryVO.setKeyword(request.getKey());
        queryVO.setDoctorId(request.getDoctorId());
        queryVO.setPage(request.getPage());
        queryVO.setNum(request.getNum());
        PageResult<ChineseCustomPrescriptionSubVO> chineseCustomPrescriptionVOS = recomFeignPlus.chineseCustomPrescription(queryVO);
        AggregateSearchResponse aggregateSearchResponse = new AggregateSearchResponse();
        CommonPrescriptionVO commonPrescriptionVO = new CommonPrescriptionVO();
        commonPrescriptionVO.setChineseCustomPrescription(chineseCustomPrescriptionVOS);
        aggregateSearchResponse.setCommonPrescription(commonPrescriptionVO);
        aggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.COMMON_PRESCRIPTION.getValue());
        return Lists.newArrayList(aggregateSearchResponse);
    }

    /**
     * 常用西药方
     *
     * @param request
     * @return
     */
    private List<AggregateSearchResponse> handleCommonWesternMedicine(AggregateSearchRequest request) {
        WesternCustomPrescriptionQueryVO queryVO = new WesternCustomPrescriptionQueryVO();
        queryVO.setKeyword(request.getKey());
        queryVO.setDoctorId(request.getDoctorId());
        queryVO.setPage(request.getPage());
        queryVO.setNum(request.getNum());
        PageResult<HotRecomInfoVO> hotRecomInfoVOS = recomFeignPlus.westernCustomPrescription(queryVO);
        AggregateSearchResponse aggregateSearchResponse = new AggregateSearchResponse();
        CommonPrescriptionVO commonPrescriptionVO = new CommonPrescriptionVO();
        commonPrescriptionVO.setHotRecomInfo(hotRecomInfoVOS);
        aggregateSearchResponse.setCommonPrescription(commonPrescriptionVO);
        aggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.COMMON_PRESCRIPTION.getValue());
        return Lists.newArrayList(aggregateSearchResponse);
    }

}
