package com.drstrong.health.assistant.feign;

import com.drstrong.health.assistant.model.domain.BdInfo;
import com.drstrong.health.assistant.model.domain.StaffInfo;
import com.drstrong.health.assistant.model.request.BdInfosRequest;
import com.drstrong.health.assistant.model.request.bonus.BonusRequest;
import com.drstrong.health.assistant.model.response.bonus.BonusDetailResponse;
import com.drstrong.health.assistant.model.response.bonus.BonusResponse;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = ServiceNameConstants.ASSISTANT)
public interface AdAssistantFeignClient {
    @PostMapping("/inner/bonus/page")
    @ApiOperation(value = "销售提成统计——分页查询")
    Result<PageResult<BonusResponse>> page(@RequestBody BonusRequest request);
    @PostMapping("/inner/bonus/list")
    @ApiOperation(value = "销售提成统计——查询")
    Result<List<BonusResponse>> list(@RequestBody BonusRequest request);

    @PostMapping("/inner/bonus/detail/page")
    @ApiOperation(value = "销售提成统计——详情——分页查询")
    Result<PageResult<BonusDetailResponse>> detailPage(@RequestBody BonusRequest request);

    @PostMapping("/inner/bonus/detail/list")
    @ApiOperation(value = "销售提成统计——详情——分页查询")
    Result<List<BonusDetailResponse>> detailList(@RequestBody BonusRequest request);

    @ApiOperation("批量获取BD信息")
    @PostMapping("/inner/assistant/getBdInfos")
    Result<List<BdInfo>> getBdInfos(@RequestBody BdInfosRequest bdInfosRequest);

    @ApiOperation("查询基本信息包括管辖部门ids 根据ucUserId或者erpId")
    @GetMapping("/inner/assistant/getBaseInfoAndJurisdictionDeptIds")
    Result<StaffInfo> getBaseInfoAndJurisdictionDeptIds(@RequestParam(value = "ucUserId", required = false) Long ucUserId,
                                                        @RequestParam(value = "erpId", required = false) String erpId);
}
