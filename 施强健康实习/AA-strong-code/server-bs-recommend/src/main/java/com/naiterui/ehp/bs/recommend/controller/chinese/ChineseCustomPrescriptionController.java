package com.naiterui.ehp.bs.recommend.controller.chinese;

import com.alibaba.fastjson.JSONObject;
//import com.drstrong.health.common.model.Result;
//import com.drstrong.health.user.api.UcUserFacade;
//import com.drstrong.health.user.dto.BusinessUserIdDTO;
//import com.drstrong.health.user.vo.UcUserIdVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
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
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseCustomPrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseCustomPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.CommonPrescriptonQueryVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@Validated
@Api(tags = Tags.CHINESE_CUSTOM_PRESCRIPTION)
@RestController
@RequestMapping("chinese/custom/prescription")
public class ChineseCustomPrescriptionController {

    @Autowired
    private IChineseCustomPrescriptionService chineseCustomPrescriptionService;
//    @Autowired
//    UcUserFacade ucUserFacade;

    @ApiOperation(value = "中医常用处方诊断初始化")
    @GetMapping("/initDiagnoses")
    public ResponseVO<Boolean> initDiagnoses() {
        chineseCustomPrescriptionService.saveInitDiagnoses();
        return PublicService.returnResponseVO(true);
    }

    @ApiOperation(value = "添加中医常用方")
    @PostMapping("/add")
    public ResponseVO<Boolean> add(@RequestBody @Valid ChineseCustomPrescriptionAddVO addVO) throws BusinessException {
        BeanValidatorUtil.check(addVO.getUsage());
        BeanValidatorUtil.check(addVO.getSummation());
        List<MedicineDetail> medicineDetails = addVO.getMedicineDetails();
        for (MedicineDetail medicineDetail : medicineDetails) {
            BeanValidatorUtil.check(medicineDetail);
        }
//        addVO.setUcDoctorId(businessId2ucId(addVO.getDoctorId()));
        return chineseCustomPrescriptionService.add(addVO);
    }

    @ApiOperation(value = "编辑中医常用方")
    @PostMapping("/update")
    public ResponseVO<Boolean> update(@RequestBody @Valid ChineseCustomPrescriptionUpdateVO updateVO) throws BusinessException {
        BeanValidatorUtil.check(updateVO.getUsage());
        BeanValidatorUtil.check(updateVO.getSummation());
        List<MedicineDetail> medicineDetails = updateVO.getMedicineDetails();
        for (MedicineDetail medicineDetail : medicineDetails) {
            BeanValidatorUtil.check(medicineDetail);
        }
        return chineseCustomPrescriptionService.update(updateVO);
    }

    @ApiOperation(value = "删除中医常用方")
    @PostMapping("/del")
    public ResponseVO<Boolean> del(@RequestBody @Valid ChineseCustomPrescriptionDelVO chineseCustomPrescriptionDelVO) throws BusinessException {
        return chineseCustomPrescriptionService.updateStatus(chineseCustomPrescriptionDelVO);
    }

    @ApiOperation(value = "中医常用方列表")
    @PostMapping("/list")
    public ResponseVO<List<ChineseCustomPrescriptionVO>> list(@RequestBody @Valid ChineseCustomPrescriptionQueryVO queryVO) {
        log.debug("中医常用方列表入参：{}", JSONObject.toJSONString(queryVO));
        return chineseCustomPrescriptionService.list(queryVO);
    }

    @ApiOperation(value = "中医常用方分页列表")
    @GetMapping("/page/list")
    public ResponseVO<PageVO<CMSChineseCustomPrescriptionVO>> pageList(@RequestBody CommonPrescriptonQueryVO commonPrescriptonQueryVO) {
        PageVO<CMSChineseCustomPrescriptionVO> pageVO = chineseCustomPrescriptionService.pageList(commonPrescriptonQueryVO);
        return PublicService.returnResponseVO(pageVO);
    }

    @ApiOperation(value = "中医常用方详情")
    @GetMapping("/detail")
    public ResponseVO<ChineseCustomPrescriptionDetailVO> detail(Long id) {
        Assert.notNull(id,"常用方ID不能为空");
        return chineseCustomPrescriptionService.detail(id);
    }
//    private Long businessId2ucId(Long id){
//        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(id).build());
//        return ucUserIdVOResult.getData().getUcDoctorId();
//    }
}
