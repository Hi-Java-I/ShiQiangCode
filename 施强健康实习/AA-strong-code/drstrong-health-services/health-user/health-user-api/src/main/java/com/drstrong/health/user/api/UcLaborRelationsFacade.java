package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.EsignDTO;
import com.drstrong.health.user.dto.LaborRelationsDTO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Instant;
import java.util.List;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/labor-relations")
public interface UcLaborRelationsFacade {

    @ApiOperation("保存用户劳动关系")
    @PostMapping("/save")
    Result<Void> saveLaborRelations(@RequestBody LaborRelationsDTO laborRelationsDTO);

    @ApiOperation("更新用户劳动关系")
    @PostMapping("/update")
    Result<Void> saveOrUpdateLaborRelations(@RequestBody LaborRelationsDTO laborRelationsDTO);


    @ApiOperation("批量保存用户劳动关系")
    @PostMapping("/batch/save")
    Result<Void> batchLaborRelations(@RequestBody List<LaborRelationsDTO> laborRelationsDTOList);

    @ApiOperation("获取劳动关系")
    @GetMapping("/get")
    Result<Integer> getLaborRelations(@RequestParam("ucUserId") Long ucUserId);
}
