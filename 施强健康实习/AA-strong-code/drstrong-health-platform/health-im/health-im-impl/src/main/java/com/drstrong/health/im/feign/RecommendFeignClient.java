package com.drstrong.health.im.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.recom.QueryEffectiveRecommendVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bp.bo.recommend.vo.MedicationRecomVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = ServiceNameConstants.RECOMMEND)
@Component
public interface RecommendFeignClient {
    @PostMapping("/inner/postsale/medication/v2/list-by-ids")
    Result<PageVO<MedicationRecomVO>> getListByPatientUserCenter(@RequestBody ListRecommendByParamDTO listRecommendByParamDTO);

    @PostMapping("/inner/postsale/medication/v3/list-by-ids")
    Result<List<QueryEffectiveRecommendVO>> queryRecommendByIds(@RequestBody ListRecommendByParamDTO listRecommendByParamDTO);
}

