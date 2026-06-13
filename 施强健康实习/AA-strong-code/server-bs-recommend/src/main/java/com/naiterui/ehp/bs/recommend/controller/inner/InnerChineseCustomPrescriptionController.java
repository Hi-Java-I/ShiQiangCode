package com.naiterui.ehp.bs.recommend.controller.inner;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.prescription.ChineseCustomPrescriptionQueryVO;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.service.IChineseCustomPrescriptionService;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.sub.ChineseCustomPrescriptionSubVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/inner/chinese/custom/prescription")
@Slf4j
public class InnerChineseCustomPrescriptionController {

    @Autowired
    private IChineseCustomPrescriptionService chineseCustomPrescriptionService;

    @ApiOperation(value = "聚合搜索查询中药常用方")
    @PostMapping("/list")
    public ResponseVO<PageResult<ChineseCustomPrescriptionSubVO>> list(@RequestBody @Valid ChineseCustomPrescriptionQueryVO queryVO) {
        log.info("聚合搜索查询中药常用方列表入参：{}", JSONObject.toJSONString(queryVO));
        PageResult<ChineseCustomPrescriptionSubVO> list = chineseCustomPrescriptionService.listV2(queryVO);
        return PublicService.returnResponseVO(list);
    }

    @ApiOperation(value = "聚合搜索查询中药常用方不分页")
    @PostMapping("/list/v2")
    public ResponseVO<ChineseCustomPrescriptionSubVO> listV2(@RequestBody @Valid ChineseCustomPrescriptionQueryVO queryVO) {
        log.info("聚合搜索查询中药常用方列表入参：{}", JSONObject.toJSONString(queryVO));
        List<ChineseCustomPrescriptionSubVO> list = chineseCustomPrescriptionService.listV3(queryVO);
        return new ResponseVO<>(0, list);
    }
}
