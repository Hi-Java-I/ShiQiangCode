package com.naiterui.ehp.bs.doctor.service.search.impl.strategy;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.dto.prescription.DrPrescriptionRecommendListDTO;
import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.drstrong.health.common.vo.prescription.DrPrescriptionRecommendVO;
import com.drstrong.health.common.vo.recom.RecommendedPrescriptionVO;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.doctor.constants.AggregateSearchConstants;
import com.naiterui.ehp.bs.doctor.fegin.plus.RecomFeignPlus;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.AggregateSearchResponse;
import com.naiterui.ehp.bs.doctor.request.pharmacy.AggregateSearchRequest;
import com.naiterui.ehp.bs.doctor.service.search.SearchStrategy;
import com.naiterui.ehp.bs.doctor.utils.ReflectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
public class RecommendedPrescriptionSearch implements SearchStrategy {


    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Value("#{${doctor.agg.limit.map:{chineseAndWestern:3,health:3,commonly:3,protocol:3,recommend:3}}}")
    private Map<String, Integer> aggLimitMap;

    @Override
    public List<AggregateSearchResponse> search(AggregateSearchRequest request) {
        // 这里执行推荐处方的搜索逻辑
        log.info("推荐处方查询:{}", JSON.toJSONString(request));

        if (Objects.equals(AggregateSearchConstants.PLATFORM_RECOMMENDED_PRESCRIPTION, request.getRecommendedPrescriptionType())) {
            //平台推荐处方
            return handlePlatformRecommendedPrescription(request);
        } else if (Objects.equals(AggregateSearchConstants.MY_RECOMMENDED_PRESCRIPTION, request.getRecommendedPrescriptionType())) {
            //我的推荐处方
            return handleMyRecommendedPrescription(request);
        }
        return Lists.newArrayList(new AggregateSearchResponse());
    }

    /**
     * 我的推荐处方
     *
     * @param request
     * @return
     */
    private List<AggregateSearchResponse> handleMyRecommendedPrescription(AggregateSearchRequest request) {
        DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO = new DrPrescriptionRecommendListDTO();
        drPrescriptionRecommendListDTO.setDoctorId(request.getDoctorId());
        drPrescriptionRecommendListDTO.setUcDoctorId(request.getUcDoctorId());
        drPrescriptionRecommendListDTO.setSearchField(StrUtil.isNotBlank(request.getKey()) ? request.getKey() : null);
        drPrescriptionRecommendListDTO.setAuditStatus(request.getAuditStatus());
        drPrescriptionRecommendListDTO.setPageNo(request.getPage());
        drPrescriptionRecommendListDTO.setPageSize(request.getNum());
        PageVO<DrPrescriptionRecommendVO> pageVOResponseVO = recomFeignPlus.doctorPrescriptionRecomList(drPrescriptionRecommendListDTO);
        PageVO<RecommendedPrescriptionVO> recommendedPrescriptionVOPageVO = new PageVO<>();
        BeanUtil.copyProperties(pageVOResponseVO, recommendedPrescriptionVOPageVO);
        AggregateSearchResponse aggregateSearchResponse = new AggregateSearchResponse();
        aggregateSearchResponse.setSort(request.getSort());
        aggregateSearchResponse.setRecommendedPrescription(recommendedPrescriptionVOPageVO);
        aggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
        return Lists.newArrayList(aggregateSearchResponse);

    }

    /**
     * 平台推荐处方
     *
     * @param request
     * @return
     */
    private List<AggregateSearchResponse> handlePlatformRecommendedPrescription(AggregateSearchRequest request) {
        DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO = new DrPrescriptionRecommendListDTO();
        drPrescriptionRecommendListDTO.setDoctorId(request.getDoctorId());
        drPrescriptionRecommendListDTO.setUcDoctorId(request.getUcDoctorId());
        drPrescriptionRecommendListDTO.setSearchField(StrUtil.isNotBlank(request.getKey()) ? request.getKey() : null);
        drPrescriptionRecommendListDTO.setCategoryId(request.getCategoryId());
        drPrescriptionRecommendListDTO.setPageNo(request.getPage());
        drPrescriptionRecommendListDTO.setPageSize(request.getIsAgg() ? aggLimitMap.get("recommend") : request.getNum());
        PageVO<DrPrescriptionRecommendVO> pageVOResponseVO;
        if (Objects.equals(1, request.getRecommendedPrescriptionSearchType())) {
            pageVOResponseVO = recomFeignPlus.singlePrescriptionRecomList(drPrescriptionRecommendListDTO);
        } else {
            pageVOResponseVO = recomFeignPlus.doctorPrescriptionRecomListV2(drPrescriptionRecommendListDTO);
        }
        PageVO<RecommendedPrescriptionVO> recommendedPrescriptionVOPageVO = ReflectionUtil.convertRecommend(pageVOResponseVO);
        AggregateSearchResponse aggregateSearchResponse = new AggregateSearchResponse();
        aggregateSearchResponse.setSort(request.getSort());
        aggregateSearchResponse.setRecommendedPrescription(recommendedPrescriptionVOPageVO);
        aggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
        return Lists.newArrayList(aggregateSearchResponse);
    }
}
