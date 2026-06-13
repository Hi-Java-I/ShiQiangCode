package com.naiterui.ehp.bs.doctor.controller.workbench;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.doctor.reponse.workbench.BdSalesResponse;
import com.naiterui.ehp.bs.doctor.request.workbench.BdSalesCommonRequest;
import com.naiterui.ehp.bs.doctor.request.workbench.BdSalesRequest;
import com.naiterui.ehp.bs.facade.stat.BdStatSaleFacade;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author chengliangliang
 */
@Api(tags = "BD工作台-统计销售额")
@RestController
@RequestMapping("/bd/month/")
@Slf4j
public class BdStatSaleController {

    @Resource
    private BdStatSaleFacade bdStatSaleFacade;

    @ApiOperation("根据条件获取BD对应的销售额信息")
    @PostMapping("statSaleVolume")
    @ResponseBody
    public Result<BdSalesResponse> getBdStatSaleVolume(@RequestBody @Valid BdSalesCommonRequest bdSalesRequest){
       return Result.success(bdStatSaleFacade.getBdSaleStatData(bdSalesRequest));
    }
}
