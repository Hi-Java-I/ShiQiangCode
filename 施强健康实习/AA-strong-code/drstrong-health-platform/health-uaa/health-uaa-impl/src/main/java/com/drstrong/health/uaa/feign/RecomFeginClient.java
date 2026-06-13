package com.drstrong.health.uaa.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.AmrRelationPrescriptionVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = ServiceNameConstants.RECOMMEND)
public interface RecomFeginClient {


    @ApiOperation("通过处方sn查询关联的amr")
    @PostMapping("/inner/recommend/getAmrListByPrescriptionSns")
    Result<List<AmrRelationPrescriptionVO>> getAmrListByPrescriptionSns(@RequestBody List<String> prescriptionSns);
}
