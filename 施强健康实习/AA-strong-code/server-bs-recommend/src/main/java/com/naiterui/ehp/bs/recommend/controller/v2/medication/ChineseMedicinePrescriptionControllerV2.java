package com.naiterui.ehp.bs.recommend.controller.v2.medication;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.service.IChineseMedicinePrescriptionService;
import com.naiterui.ehp.bs.recommend.service.properties.RecommendConfigProperties;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.vo.RecomResultVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicineSaveCheckRequest;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseMedicineSaveCheckResultVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.PharmacyRemarkVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@Api(tags = Tags.CHINESE_MEDICINE_PRESCRIPTION)
@RequestMapping("chinese/medicine/prescription")
@Validated
public class ChineseMedicinePrescriptionControllerV2 {
    @Autowired
    private IChineseMedicinePrescriptionService chineseMedicinePrescriptionService;

    @Resource
    private RecommendConfigProperties recommendConfigProperties;

    @ApiOperation(value = "中医处方开具确认")
    @PostMapping("/confirm/push")
    public ResponseVO<RecomResultVO> confirm(@RequestBody @Valid ChineseMedicinePrescriptionVO confirmVO) throws BusinessException {
        log.info("中医处方开具确认参数：{}", JSONObject.toJSONString(confirmVO));
        RecomResultVO vo = this.chineseMedicinePrescriptionService.saveRecomConfirmIm(confirmVO);
        return PublicService.returnResponseVO(vo);
    }

    @ApiOperation(value = "中医处方药房备注")
    @GetMapping("pharmacy-remark")
    public ResponseVO<PharmacyRemarkVO> getPharmacyRemark(Long ucDoctorId) throws BusinessException {
        return PublicService.returnResponseVO(chineseMedicinePrescriptionService.getPharmacyRemark(ucDoctorId));
    }

    /**
     * 老接口弃用掉，接口的出入参不好扩展，以后调用 com.naiterui.ehp.bs.recommend.controller.v2.medication.ChineseMedicinePrescriptionControllerV2#chineseMedicineSaveCheck(java.util.List)
     *
     * @author liuqiuyi
     * @date 2022/12/19 11:46
     */
    @Deprecated
    @ApiOperation(value = "中药材下架状态")
    @GetMapping("/medicine/status")
    public ResponseVO<Map<Long, Integer>> getMedicineValidByIds(@RequestParam("medicineIds") List<Long> medicineIds) throws BusinessException {
        return PublicService.returnResponseVO(chineseMedicinePrescriptionService.getMedicineValidByIds(medicineIds));
    }

    @ApiOperation(value = "中药材处方保存前校验，包含药材上下架、是否满足倍数开具、十八反、十九畏")
    @PostMapping("/save/check")
    public Result<ChineseMedicineSaveCheckResultVO> chineseMedicineSaveCheck(@RequestBody @Valid @NotNull(message = "中药材信息不能为空") ChineseMedicineSaveCheckRequest medicineSaveCheckRequest) {
        return Result.success(chineseMedicinePrescriptionService.chineseMedicineSaveCheck(medicineSaveCheckRequest));
    }
}
