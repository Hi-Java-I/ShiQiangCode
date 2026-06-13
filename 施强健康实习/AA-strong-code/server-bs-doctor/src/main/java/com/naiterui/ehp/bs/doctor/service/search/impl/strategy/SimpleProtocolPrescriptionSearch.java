package com.naiterui.ehp.bs.doctor.service.search.impl.strategy;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.prescription.QueryPrescriptionReq;
import com.drstrong.health.common.vo.prescription.QueryPagePrescriptionVO;
import com.drstrong.health.common.vo.recom.ProtocolPrescriptionVO;
import com.drstrong.health.user.enums.AgencyEnum;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.doctor.fegin.plus.RecomFeignPlus;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.SimpleAggregateSearchResponse;
import com.naiterui.ehp.bs.doctor.request.pharmacy.SimpleAggregateSearchRequest;
import com.naiterui.ehp.bs.doctor.service.search.SimpleSearchStrategy;
import com.naiterui.ehp.bs.doctor.utils.ReflectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 协定方搜索策略类
 */
@Service
@Slf4j
public class SimpleProtocolPrescriptionSearch implements SimpleSearchStrategy {

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Override
    public List<SimpleAggregateSearchResponse> search(SimpleAggregateSearchRequest request) {
        log.info("simpleCallWord 协定方查询:{}", JSON.toJSONString(request));
        QueryPrescriptionReq queryPrescriptionReq = new QueryPrescriptionReq();
        queryPrescriptionReq.setKey(request.getKey());
        queryPrescriptionReq.setPageNo(request.getPage());
        queryPrescriptionReq.setPageSize(request.getNum());
        queryPrescriptionReq.setAgencyId(AgencyEnum.TONGLU.getCode());
        PageResult<QueryPagePrescriptionVO> pageResultResult = recomFeignPlus.simpleAggPageQuery(queryPrescriptionReq);

        PageVO<QueryPagePrescriptionVO> queryPagePrescriptionVOPageVO = new PageVO<>();
        ReflectionUtil.copyPropertiesWithMapping(pageResultResult, queryPagePrescriptionVOPageVO);
        PageVO<ProtocolPrescriptionVO> protocolPrescriptionVOPageVO = ReflectionUtil.convert(queryPagePrescriptionVOPageVO);
        SimpleAggregateSearchResponse simpleAggregateSearchResponse = new SimpleAggregateSearchResponse();
        simpleAggregateSearchResponse.setProtocolPrescription(protocolPrescriptionVOPageVO);
        simpleAggregateSearchResponse.setMedicineType(AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        return Lists.newArrayList(simpleAggregateSearchResponse);
    }
}
