package com.naiterui.ehp.bs.recommend.controller.medication;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityTemplateBO;
import com.naiterui.ehp.bs.recommend.dto.PresOfflineListDaDTO;
import com.naiterui.ehp.bs.recommend.dto.PresOfflineSubmitDTO;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomOfflineService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.vo.prescription.activity.InitUploadOfflinePresVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.offline.PresOfflineDetailDalVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.offline.PresOfflineDetailImlVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.offline.PresOfflineListDalVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.offline.PresOfflineSimpleVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 线下处方表 前端控制器
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-22
 */
@Api(tags = Tags.PRESCRIPTION_OFFLINE)
@RestController
@RequestMapping("/pres-offline")
@Slf4j
public class DrMedicationRecomOfflineController {

    @Autowired
    private IDrMedicationRecomOfflineService medicationRecomOfflineService;

    /**
     * 处方-医生端-线下处方上传初始化接口
     *
     * @param patientId
     * @return
     */
    @GetMapping("/initUpload")
    @ApiOperation(value = "处方-医生端-线下处方上传初始化接口", httpMethod = "GET")
    public CommonResponse<InitUploadOfflinePresVO> prescriptionOfflineInitUpload(@RequestParam("patientId") Long patientId) {

        return medicationRecomOfflineService.prescriptionOfflineInitUpload(patientId);
    }


    @GetMapping("/activity/get")
    @ApiOperation(value = "获取活动列表", httpMethod = "GET")
    public CommonResponse<List<ActivityTemplateBO>> getActivityList() {
        return medicationRecomOfflineService.getActivityList();
    }


    /**
     * 处方-医生端-线下处方上传提交接口
     *
     * @param presOfflineSubmitDTO
     * @return
     */
    @PostMapping("/submit")
    @ApiOperation(value = "处方-医生端-线下处方上传提交接口", httpMethod = "POST")
    public CommonResponse<Void> prescriptionOfflineSubmit(@RequestBody @Valid PresOfflineSubmitDTO presOfflineSubmitDTO) {
        log.info("线下处方上传:{}",presOfflineSubmitDTO);
        return medicationRecomOfflineService.prescriptionOfflineSubmit(presOfflineSubmitDTO);
    }

    /**
     * 处方-医助端-线下处方活动修改接口
     *
     * @param presOfflineId
     * @param activityTemplateId
     * @return
     */
    @PostMapping("/modify")
    @ApiOperation(value = "处方-医助端-线下处方活动修改接口  修改无活动时传0或者null", httpMethod = "POST")
    public CommonResponse<Void> prescriptionOfflineModify(@RequestParam("presOfflineId") Long presOfflineId,
                                                          @RequestParam("activityTemplateId") Long activityTemplateId) {

        return medicationRecomOfflineService.prescriptionOfflineModify(presOfflineId, activityTemplateId);
    }

    /**
     * 处方-医助端-线下处方列表接口
     *
     * @param presOfflineListDaDTO
     * @return
     */
    @PostMapping("/list/da")
    @ApiOperation(value = "处方-医助端-线下处方列表接口", httpMethod = "GET")
    public CommonResponse<PageResult<PresOfflineListDalVO>> prescriptionOfflineListDa(@RequestBody @Valid PresOfflineListDaDTO presOfflineListDaDTO) {

        return medicationRecomOfflineService.prescriptionOfflineListDa(presOfflineListDaDTO);
    }

    /**
     * 处方-IM页-线下处方详情接口
     *
     * @param presOfflineId
     * @return
     */
    @GetMapping("/detail/im")
    @ApiOperation(value = "处方-IM页-线下处方详情接口", httpMethod = "GET")
    public CommonResponse<PresOfflineDetailImlVO> prescriptionOfflineDetailIm(@RequestParam("presOfflineId") Long presOfflineId) {

        return medicationRecomOfflineService.prescriptionOfflineDetailIm(presOfflineId);
    }

    /**
     * 处方-医助端-线下处方详情接口
     *
     * @param presOfflineId
     * @return
     */
    @GetMapping("/detail/da")
    @ApiOperation(value = "处方-医助端-线下处方详情接口", httpMethod = "GET")
    public CommonResponse<PresOfflineDetailDalVO> prescriptionOfflineDetailDa(@RequestParam("presOfflineId") Long presOfflineId) {

        return medicationRecomOfflineService.prescriptionOfflineDetailDa(presOfflineId);
    }

    /**
     * 处方-医助端-线下处方详情接口-处方笺编号
     *
     * @param serialNumber
     * @return
     */
    @GetMapping("/detail/serial")
    @ApiOperation(value = "处方-医助端-线下处方详情接口-处方笺编号", httpMethod = "GET")
    public CommonResponse<PresOfflineDetailDalVO> offlineDetailBySerial(@RequestParam("serialNumber") String serialNumber) {

        return medicationRecomOfflineService.offlineDetail(serialNumber);
    }

    /**
     * 处方-查询线下处方基本信息接口-处方笺编号
     *
     * @param serialNumber
     * @return
     */
    @GetMapping("/simple/serial")
    @ApiOperation(value = "处方-查询线下处方基本信息接口-处方笺编号", httpMethod = "GET")
    public CommonResponse<PresOfflineSimpleVO> offlineSimpleBySerial(@RequestParam("serialNumber") String serialNumber) {

        return medicationRecomOfflineService.offlineSimpleBySerial(serialNumber);
    }
}
