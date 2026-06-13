package com.naiterui.ehp.bs.recommend.controller.inner;


import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.vo.RecomMaxEndTimeVO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IAssistService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomOfflineService;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionV2Service;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.util.UserUtils;
import com.naiterui.ehp.bs.recommend.vo.assist.DrugRemindParamVO;
import com.naiterui.ehp.bs.recommend.vo.assist.DrugRemindVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 用药提醒相关
 *
 * @author gaoliangliang
 * @date 2019-06-19 14:35
 * @since 1.0.0
 */
@Api(tags = " DrugRemindController", value = "用药提醒相关接口")
@RequestMapping("inner/drugremind")
@RestController
public class InnerDrugRemindController {

    private final IAssistService assistService;

    public InnerDrugRemindController(IAssistService assistService) {
        this.assistService = assistService;
    }

    @Autowired
    private IPrescriptionV2Service prescriptionV2Service;

    @Autowired
    private IDrMedicationRecomOfflineService drMedicationRecomOfflineService;

    private static final Logger LOGGER = LoggerFactory.getLogger(InnerDrugRemindController.class);


    @GetMapping
    @ApiOperation(tags = { Tags.RECOMMEND_ASSIST, Tags.WX }, value = "用药提醒设置信息", notes = "用药提醒设置信息", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "recomId", value = "处方ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<DrugRemindVO> drugRemind(Long recomId) {
        DrugRemindVO drugRemindVO = assistService.drugRemind(recomId);
        return PublicService.returnResponseVO(drugRemindVO);
    }


    @PostMapping
    @ApiOperation(tags = { Tags.RECOMMEND_ASSIST, Tags.WX }, value = "保存用药提醒设置", notes = "保存用药提醒设置", httpMethod = "POST")
    public ResponseVO<Void> saveDrugRemind(DrugRemindParamVO drugRemindParamVO) throws BusinessException {
        LOGGER.info("保存用药提醒设置：drugRemindParamVO:{}", drugRemindParamVO);
        assistService.saveDrugRemind(drugRemindParamVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }




    @GetMapping("/del")
    @ApiOperation(tags = { Tags.RECOMMEND_ASSIST, Tags.WX }, value = "移除用药提醒", notes = "移除用药提醒", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "id", value = "用药提醒ID", required = true, dataType = "String", paramType = "query") })
    public ResponseVO delDrugRemind(String id) {
        assistService.del(id);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    @GetMapping("/detail")
    @ApiOperation(tags = { Tags.RECOMMEND_ASSIST, Tags.WX }, value = "用药提醒详情", notes = "用药提醒详情", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "id", value = "用药提醒 id", required = true, dataType = "String", paramType = "query") })
    public ResponseVO<DrugRemindVO> drugRemindList(String id) {
        LOGGER.info("获取用药提醒详情：id:{}", id);
        DrugRemindVO remind = assistService.detail(id);
        return PublicService.returnResponseVO(remind);
    }



    @GetMapping("/list")
    @ApiOperation(tags = { Tags.RECOMMEND_ASSIST, Tags.WX }, value = "用药提醒列表", notes = "用药提醒列表", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者 id", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<List<DrugRemindVO>> list(@RequestHeader String token) {
        Long userId = UserUtils.getUserId(token);
        LOGGER.info("获取用药提醒列表：userId:{}", userId);
        List<DrugRemindVO> remindVOS = assistService.drugRemindList(userId);
        return PublicService.returnResponseVO(remindVOS);
    }



    @GetMapping("/history")
    @ApiOperation(tags = { Tags.RECOMMEND_ASSIST, Tags.WX }, value = "用药提醒历史记录(待分页)", notes = "用药提醒历史记录", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者 id", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<PageVO<List<DrugRemindVO>>> drugRemindHistory(PageParamVO pageParamVO, @RequestHeader String token) {
        Long userId = UserUtils.getUserId(token);
        LOGGER.info("获取用药提醒历史记录：patienId:{}, pageParam：{}", userId, pageParamVO);
        PageVO<List<DrugRemindVO>> remindVOS = assistService.drugRemindHistoryList(userId, pageParamVO);
        return PublicService.returnResponseVO(remindVOS);
    }


    @GetMapping("/getIsDrugArchiveByDoctorPatientId")
    public ResponseVO<Integer> getIsDrugArchiveByDoctorPatientId(@RequestParam("doctorId") Long doctorId,
                                                                 @RequestParam("patientId") Long patientId) {
        LOGGER.info("获取患者线上病历是否建档：patientId:{}, doctorId：{}", patientId, doctorId);
        Integer archiveFlag = prescriptionV2Service.getIsDrugArchiveByDoctorPatientId(doctorId, patientId);
        return PublicService.returnResponseVO(archiveFlag);
    }

    @GetMapping("/getIsDrugArchiveByUcDoctorPatientId")
    public ResponseVO<Integer> getIsDrugArchiveByUcDoctorPatientId(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                   @RequestParam("ucPatientId") Long ucPatientId) {
        LOGGER.info("获取患者线上病历是否建档：ucDoctorId:{}, ucPatientId：{}", ucDoctorId, ucPatientId);
        Integer archiveFlag = prescriptionV2Service.getIsDrugArchiveByUcDoctorPatientId(ucDoctorId, ucPatientId);
        return PublicService.returnResponseVO(archiveFlag);
    }

    @GetMapping("/getIsDrugArchiveByUcDoctorPatientIdBusinessTime")
    public ResponseVO<Integer> getIsDrugArchiveByUcDoctorPatientIdBusinessTime(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                               @RequestParam("ucPatientId") Long ucPatientId,
                                                                               @RequestParam("businessTimeTimeStamp") Long businessTimeTimeStamp) {
        LOGGER.info("获取业务时间到现在患者线上病历是否建档：ucDoctorId:{}, ucPatientId：{}, businessTime：{}", ucDoctorId, ucPatientId, businessTimeTimeStamp);
        Integer archiveFlag = prescriptionV2Service.getIsDrugArchiveByUcDoctorPatientIdBusinessTime(ucDoctorId, ucPatientId, businessTimeTimeStamp);
        return PublicService.returnResponseVO(archiveFlag);
    }

    @GetMapping("/getPatientIdArchiveListByDoctorId")
    public ResponseVO<List<Long>> getPatientIdArchiveListByDoctorId(@RequestParam("doctorId") Long doctorId) {
        LOGGER.info("获取该医生的建档患者id:{}", doctorId);
        return PublicService.returnResponseVO(prescriptionV2Service.getPatientIdArchiveListByDoctorId(doctorId));
    }

    @GetMapping("/getDrugByDoctorIdAndDate")
    public ResponseVO<List<RecomMaxEndTimeVO>> getDrugByDoctorIdAndDate(@RequestParam("doctorId") Long doctorId) {
        LOGGER.info("西药处方查询医生的用药到期患者:doctorId:{}", doctorId);
        return PublicService.returnResponseVO(assistService.getDrugByDoctorIdAndDate(doctorId));
    }

    @GetMapping("/getOfflineDrugByDoctorIdAndDate")
    public ResponseVO<List<RecomMaxEndTimeVO>> getOfflineDrugByDoctorIdAndDate(@RequestParam("doctorId") Long doctorId) {
        LOGGER.info("线下处方查询医生的用药到期患者:doctorId:{}", doctorId);
        return PublicService.returnResponseVO(drMedicationRecomOfflineService.getOfflineDrugByDoctorIdAndDate(doctorId));
    }
}

