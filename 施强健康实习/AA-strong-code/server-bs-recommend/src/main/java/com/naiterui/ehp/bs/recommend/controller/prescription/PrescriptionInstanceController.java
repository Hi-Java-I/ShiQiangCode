package com.naiterui.ehp.bs.recommend.controller.prescription;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.DoctorPrescriptionRecordReq;
import com.drstrong.health.common.request.prescription.PrescriptionInstancePushReq;
import com.drstrong.health.common.request.prescription.PrescriptionInstanceRequest;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.prescription.DoctorPrescriptionRecordInfoVO;
import com.drstrong.health.common.vo.prescription.DoctorPrescriptionRecordQuantityVO;
import com.drstrong.health.common.vo.prescription.UnifiedPrescriptionInstanceInfoVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.service.IChineseMedicinePrescriptionService;
import com.naiterui.ehp.bs.recommend.service.IRecomCreaterService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.vo.RecomResultVO;
import com.naiterui.ehp.bs.recommend.vo.RecomVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;


/**
 * @author zhangzhenwu
 */
@Slf4j
@RestController
@RequestMapping("/prescription/instance")
public class PrescriptionInstanceController {

    @Resource
    private IChineseMedicinePrescriptionService chineseMedicinePrescriptionService;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private IRecomCreaterService recomCreaterService;

    @Resource
    private IPrescriptionService prescriptionService;


    @ApiOperation("【医生端】-保存中医协定方")
    @PostMapping("/save/chinese/protocol-prescription")
    public Result<RecomVO> saveProtocolPrescription(@RequestBody ChineseMedicinePrescriptionAddVO vo) throws BusinessException {
        return Result.success(chineseMedicinePrescriptionService.saveProtocolPrescription(vo));
    }

    @ApiOperation("【医患中台】-处方实例分页列表(线上、线下、健康辅助方)")
    @PostMapping("/getPatientPreInstancePageList")
    public Result<PageResult<UnifiedPrescriptionInstanceInfoVO>> getPatientPreInstancePageList(@RequestBody PrescriptionInstanceRequest request) {
        return Result.success(instanceRelationService.getPatientPreInstancePageList(request));
    }


    /**
     * 西药处方实例发送
     *
     * @param pushReq
     * @return
     * @throws BusinessException
     */
    @ApiOperation("【医生端】-西药处方实例发送")
    @PostMapping("/westernMedicine/confirm/push")
    public Result<RecomResultVO> westernMedicineConfirmPush(@RequestBody PrescriptionInstancePushReq pushReq) throws BusinessException {
        log.info("西药处方实例发送start, param:{}", JSONUtil.toJsonStr(pushReq));
        long start = System.currentTimeMillis();
        pushReq.setUcDoctorId(UserUtil.getUserId());
        RecomResultVO vo = recomCreaterService.saveWesternMedicineConfirmPush(pushReq);
        log.info("西药处方实例发送end. cost:{}, preInstanceParentSn:{}", System.currentTimeMillis() - start, pushReq.getPreInstanceParentSn());
        return Result.success(vo);
    }


    @PostMapping("/getDoctorPrescriptionRecordQuantity")
    @ApiOperation("获取医生处方记录数量信息")
    public Result<DoctorPrescriptionRecordQuantityVO> getDoctorPrescriptionRecordQuantity(@RequestBody DoctorPrescriptionRecordReq doctorPrescriptionRecordReq) throws Exception {
        return Result.success(prescriptionService.getDoctorPrescriptionRecordQuantity(doctorPrescriptionRecordReq));
    }

    @PostMapping("/pageQueryDoctorPrescriptionRecord")
    @ApiOperation("获取医生处方记录")
    public Result<PageResult<DoctorPrescriptionRecordInfoVO>> pageQueryDoctorPrescriptionRecord(@RequestBody DoctorPrescriptionRecordReq doctorPrescriptionRecordReq) throws Exception {
        return Result.success(prescriptionService.pageQueryDoctorPrescriptionRecord(doctorPrescriptionRecordReq));
    }

}

