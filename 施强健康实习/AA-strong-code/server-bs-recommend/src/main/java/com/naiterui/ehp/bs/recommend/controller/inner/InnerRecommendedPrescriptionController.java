package com.naiterui.ehp.bs.recommend.controller.inner;

import com.drstrong.health.common.dto.prescription.DrPrescriptionRecommendListDTO;
import com.drstrong.health.common.vo.prescription.DrPrescriptionRecommendVO;
import com.drstrong.health.common.vo.team.DoctorTeamRecommendResponse;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 推荐处方相关
 */
@RequestMapping("/inner/recommended/prescription/")
@RestController
public class InnerRecommendedPrescriptionController {

    @Autowired
    private IPrescriptionRecommendService prescriptionRecommendService;

    @ApiOperation(value = "医生推荐处方列表查询")
    @PostMapping("/doctor/list")
    public ResponseVO<PageVO<DrPrescriptionRecommendVO>> doctorPrescriptionRecomListV2(@RequestBody @Valid DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO) {
        return PublicService.returnResponseVO(prescriptionRecommendService.doctorPrescriptionRecomListV2(drPrescriptionRecommendListDTO, 0));
    }

    @ApiOperation(value = "我的推荐处方列表查询")
    @PostMapping("/doctor/my/list")
    public ResponseVO<PageVO<DrPrescriptionRecommendVO>> doctorPrescriptionRecomList(@RequestBody @Valid DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO) {
        return PublicService.returnResponseVO(prescriptionRecommendService.doctorPrescriptionRecomListV2(drPrescriptionRecommendListDTO, 1));
    }

    @ApiOperation(value = "医生端推荐处方简略信息列表查询")
    @PostMapping("/doctor/single/list")
    public ResponseVO<PageVO<DrPrescriptionRecommendVO>> singlePrescriptionRecomList(@RequestBody @Valid DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO) {
        return PublicService.returnResponseVO(prescriptionRecommendService.singlePrescriptionRecomList(drPrescriptionRecommendListDTO));
    }

    @ApiOperation(value = "治疗方案列表基本信息查询")
    @PostMapping("/parent/info/list")
    public ResponseVO<List<DoctorTeamRecommendResponse>> parentPrescriptionRecomList(@RequestBody List<String> parentSnList) {
        return PublicService.returnResponseVO(prescriptionRecommendService.parentPrescriptionRecomList(parentSnList));
    }

}
