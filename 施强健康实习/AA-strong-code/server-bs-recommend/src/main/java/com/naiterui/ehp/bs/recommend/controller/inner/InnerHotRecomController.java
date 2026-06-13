package com.naiterui.ehp.bs.recommend.controller.inner;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.prescription.WesternCustomPrescriptionQueryVO;
import com.drstrong.health.common.vo.recom.HotRecomInfoVO;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.service.IDrCommonPrescriptionService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequestMapping("/inner/hotRecom/")
@RestController
public class InnerHotRecomController {

    @Autowired
    private IDrCommonPrescriptionService drCommonPrescriptionService;


    @PostMapping("/group/list")
    @ApiOperation(value = "常用西药处方", notes = "常用西药处方", httpMethod = "POST")
    public ResponseVO<PageResult<HotRecomInfoVO>> westernCustomPrescription(@RequestBody WesternCustomPrescriptionQueryVO westernCustomPrescriptionQueryVO) {
        PageResult<HotRecomInfoVO> list = drCommonPrescriptionService.westernCustomPrescription(westernCustomPrescriptionQueryVO);
        return PublicService.returnResponseVO(list);
    }

    @PostMapping("/group/list/v2")
    @ApiOperation(value = "常用西药处方不分页", notes = "常用西药处方", httpMethod = "POST")
    public ResponseVO<HotRecomInfoVO> westernCustomPrescriptionV2(@RequestBody WesternCustomPrescriptionQueryVO westernCustomPrescriptionQueryVO) {
        List<HotRecomInfoVO> list = drCommonPrescriptionService.westernCustomPrescriptionV2(westernCustomPrescriptionQueryVO);
        return new ResponseVO<>(0, list);
    }
}
