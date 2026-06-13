/*
package com.naiterui.ehp.bs.recommend.controller.v2.chinese;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.vo.BusinessUserIdVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.service.IChineseCustomPrescriptionService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.util.BeanValidatorUtil;
import com.naiterui.ehp.bs.recommend.vo.chinese.CMSChineseCustomPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomPrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomPrescriptionDelVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomPrescriptionQueryVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomPrescriptionUpdateVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseCustomPrescriptionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@Validated
@Api(tags = Tags.CHINESE_CUSTOM_PRESCRIPTION)
@RestController
@RequestMapping("test/chinese/custom/prescription")
public class ChineseCustomPrescriptionControllerV2 {

    @Autowired
    private IChineseCustomPrescriptionService chineseCustomPrescriptionService;

    @Autowired
    UcUserFacade ucUserFacade;

    @ApiOperation(value = "添加中医常用方")
    @PostMapping("/add")
    public ResponseVO<Boolean> add(@RequestBody @Valid ChineseCustomPrescriptionAddVO addVO) throws BusinessException {
        BeanValidatorUtil.check(addVO.getUsage());
        BeanValidatorUtil.check(addVO.getSummation());
        addVO.setDoctorId(ucId2businessId(addVO.getUcDoctorId()));
        List<MedicineDetail> medicineDetails = addVO.getMedicineDetails();
        for (MedicineDetail medicineDetail : medicineDetails) {
            BeanValidatorUtil.check(medicineDetail);
        }
        return chineseCustomPrescriptionService.add(addVO);
    }

    @ApiOperation(value = "编辑中医常用方")
    @PostMapping("/update")
    public ResponseVO<Boolean> update(@RequestBody @Valid ChineseCustomPrescriptionUpdateVO updateVO) throws BusinessException {
        BeanValidatorUtil.check(updateVO.getUsage());
        BeanValidatorUtil.check(updateVO.getSummation());
        List<MedicineDetail> medicineDetails = updateVO.getMedicineDetails();
        updateVO.setDoctorId(ucId2businessId(updateVO.getUcDoctorId()));
        for (MedicineDetail medicineDetail : medicineDetails) {
            BeanValidatorUtil.check(medicineDetail);
        }
        return chineseCustomPrescriptionService.update(updateVO);
    }

    @ApiOperation(value = "中医常用方列表")
    @PostMapping("/list")
    public ResponseVO<List<ChineseCustomPrescriptionVO>> list(@RequestBody @Valid ChineseCustomPrescriptionQueryVO queryVO) {
        log.debug("中医常用方列表入参：{}", JSONObject.toJSONString(queryVO));
        queryVO.setDoctorId(ucId2businessId(queryVO.getUcDoctorId()));
        return chineseCustomPrescriptionService.list(queryVO);
    }

    private Long ucId2businessId(Long ucId){
        Result<BusinessUserIdVO> businessUserIdVOResult = ucUserFacade.ucId2businessId(UcUserIdDTO.builder()
                .ucDoctorId(ucId)
                .build());
       return businessUserIdVOResult.getData().getDoctorId();
    }
}
*/
