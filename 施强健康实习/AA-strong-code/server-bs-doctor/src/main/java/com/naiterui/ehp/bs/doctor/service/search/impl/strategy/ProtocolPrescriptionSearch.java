package com.naiterui.ehp.bs.doctor.service.search.impl.strategy;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.prescription.QueryPrescriptionReq;
import com.drstrong.health.common.vo.prescription.QueryPagePrescriptionVO;
import com.drstrong.health.common.vo.recom.ProtocolPrescriptionVO;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.page.PageVO;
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

/**
 * 协定方搜索策略类
 */
@Service
@Slf4j
public class ProtocolPrescriptionSearch implements SearchStrategy {

    @Resource
    private RecomFeignPlus recomFeignPlus;
    @Value("#{${doctor.agg.limit.map:{chineseAndWestern:3,health:3,commonly:3,protocol:3,recommend:3}}}")
    private Map<String,Integer> aggLimitMap;


    @Override
    public List<AggregateSearchResponse> search(AggregateSearchRequest request) {
        // 这里执行协定方的搜索逻辑
        log.info("协定方查询:{}", JSON.toJSONString(request));
        QueryPrescriptionReq queryPrescriptionReq = new QueryPrescriptionReq();
        queryPrescriptionReq.setKey(request.getKey());
        queryPrescriptionReq.setPageNo(request.getPage());
        queryPrescriptionReq.setPageSize(request.getIsAgg() ? aggLimitMap.get("protocol") : request.getNum());
        queryPrescriptionReq.setCategoryId(request.getCategoryId());
        queryPrescriptionReq.setUcDoctorId(request.getUcDoctorId());
        PageResult<QueryPagePrescriptionVO> pageResultResult = recomFeignPlus.aggPageQuery(queryPrescriptionReq);
        PageVO<QueryPagePrescriptionVO> queryPagePrescriptionVOPageVO = new PageVO<>();
        ReflectionUtil.copyPropertiesWithMapping(pageResultResult, queryPagePrescriptionVOPageVO);
        PageVO<ProtocolPrescriptionVO> protocolPrescriptionVOPageVO = ReflectionUtil.convert(queryPagePrescriptionVOPageVO);
        AggregateSearchResponse aggregateSearchResponse = new AggregateSearchResponse();
        aggregateSearchResponse.setSort(request.getSort());
        aggregateSearchResponse.setProtocolPrescription(protocolPrescriptionVOPageVO);
        aggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        return Lists.newArrayList(aggregateSearchResponse);
    }
}
