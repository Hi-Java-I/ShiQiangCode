package com.naiterui.ehp.bs.doctor.service.search.impl.strategy;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.doctor.fegin.plus.RecomFeignPlus;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.AggregateSearchResponse;
import com.naiterui.ehp.bs.doctor.request.pharmacy.AggregateSearchRequest;
import com.naiterui.ehp.bs.doctor.service.search.SearchStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/5/13 16:14
 * @ClassName: CombinationPrescriptionSearch
 * @Description : 推荐方搜索策略类
 */
@Service
@Slf4j
public class CombinationPrescriptionSearch implements SearchStrategy {

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Value("#{${doctor.agg.limit.map:{chineseAndWestern:3,health:3,commonly:3,protocol:3,recommend:3,combination:3}}}")
    private Map<String, Integer> aggLimitMap;

    @Override
    public List<AggregateSearchResponse> search(AggregateSearchRequest request) {
        log.info("推荐方查询:{}", JSON.toJSONString(request));
        PrescriptionRecommendedReq req = new PrescriptionRecommendedReq();
        req.setDoctorId(request.getDoctorId());
        req.setUcDoctorId(request.getUcDoctorId());
        req.setPageNo(request.getPage());
        req.setPageSize(request.getIsAgg() ? aggLimitMap.get("combination") : request.getNum());
        req.setSearchKey(request.getKey());
        req.setCurrentRoleId(request.getCurrentRoleId());
        if (StrUtil.isNotBlank(request.getKey())) {
            //查询诊断or证型列表
            List<DiagnosisVO> diagnosisVOList = recomFeignPlus.selectDiagnosisVOList(request.getKey());
            req.setDiagnosisVOList(diagnosisVOList);
        }
        PageResult<PrescriptionRecommendedVO> pageResultResult = recomFeignPlus.searchCombinationPrescriptionPageByAirPharmacy(req);
        AggregateSearchResponse aggregateSearchResponse = new AggregateSearchResponse();
        aggregateSearchResponse.setSort(request.getSort());
        aggregateSearchResponse.setCombinationPrescription(pageResultResult);
        aggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.COMBINATION_PRESCRIPTION.getValue());
        return Lists.newArrayList(aggregateSearchResponse);
    }
}
