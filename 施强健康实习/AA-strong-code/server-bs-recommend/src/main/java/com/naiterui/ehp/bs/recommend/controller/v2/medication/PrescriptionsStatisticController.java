package com.naiterui.ehp.bs.recommend.controller.v2.medication;


import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionsStatisticService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@Api(tags = Tags.INTELLIGENT_RECOMMEND)
@RestController
@RequestMapping("prescriptions/statistic")
public class PrescriptionsStatisticController {

    @Autowired
    private IPrescriptionsStatisticService statisticService;

    @ApiOperation(value = "定时统计更新推荐sku信息")
    @PostMapping("/update")
    public void prescriptionsStatistic() throws BusinessException {
        statisticService.prescriptionsStatistic();
    }
}
