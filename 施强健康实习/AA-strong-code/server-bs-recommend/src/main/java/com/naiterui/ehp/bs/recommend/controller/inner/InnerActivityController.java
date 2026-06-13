package com.naiterui.ehp.bs.recommend.controller.inner;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.prescription.ActivityRecordBO;
import com.drstrong.health.common.vo.prescription.PresActivityInfoBO;
import com.drstrong.health.common.vo.prescription.PresActivityRelationInfoBO;
import com.drstrong.health.followup.remote.domain.vo.ActivityTemplateInfoVO;
import com.drstrong.health.followupengine.remote.domain.dto.ActivityTemplateListDTO;
import com.drstrong.health.followupengine.remote.domain.vo.ActivityTemplateListVO;
import com.drstrong.health.order.model.old.prescription.request.QueryRecommendDetailRequest;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityInfoBO;
import com.naiterui.ehp.bp.bo.recommend.activity.PresActivityRelationBO;
import com.naiterui.ehp.bp.domain.activity.ActivityRecord;
import com.naiterui.ehp.bp.domain.activity.ActivityRecordBaseInfoVO;
import com.naiterui.ehp.bp.domain.group.PatientActGroupRelavantRecomInfoVO;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.dto.ActivityInfoDTO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IActivityPresRelationService;
import com.naiterui.ehp.bs.recommend.service.IActivityRecordService;
import com.naiterui.ehp.bs.recommend.service.IActivityTemplateService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomService;
import com.naiterui.ehp.bs.recommend.vo.activity.ActivityGroupDetailVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/inner/activity")
@Slf4j
public class InnerActivityController {

    @Autowired
    private IActivityRecordService activityService;

    @Autowired
    private IActivityTemplateService activityTemplateService;

    @Autowired
    private IActivityPresRelationService activityPresRelationService;

    @Autowired
    private IDrMedicationRecomService iDrMedicationRecomService;

    /**
     * 获取处方的活动信息【批量】
     *
     * @param presIds
     * @return
     */
    @ApiOperation(value = "获取C处方的活动信息【批量】")
    @GetMapping("/batch/status")
    public List<PresActivityRelationBO> batchGetPresActivityStatus(@RequestParam("presIds") List<Long> presIds) {

        return activityService.batchGetOnLinePresActivityStatus(presIds);
    }

    /**
     * 获取线上处方临观获取标志信息
     * key:处方id  value:临观标记描述
     *
     * @param recomIds
     * @return {@link Map}<{@link Long}, {@link String}>
     */
    @PostMapping("/getRecomActivityInfoMapByRecomIds")
    public Map<Long, String> getRecomActivityInfoMapByRecomIds(@RequestBody List<Long> recomIds) {
        return iDrMedicationRecomService.getRecomActivityInfoMapByRecomIds(recomIds);
    }

    @PostMapping("/info-with-recom")
    public Map<String, String> activityInfoWithRecom(@RequestBody QueryRecommendDetailRequest queryRecommendDetailRequest) {
        return iDrMedicationRecomService.activityInfoWithRecom(queryRecommendDetailRequest);
    }

    /**
     * 获取处方的活动信息【批量】
     *
     * @param serialNumber
     * @return
     */
    @ApiOperation(value = "根据处方笺获取活动信息")
    @GetMapping("/getPresActivityRelation")
    public ResponseVO<ActivityRecord> getPresActivityRelation(@RequestParam("serialNumber") String serialNumber) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, activityService.getPresActivityRelation(serialNumber));
    }

    /**
     * 根据处方笺获取活动信息  package包
     *
     * @param serialNumber
     * @return
     */
    @ApiOperation(value = "根据处方笺获取活动记录信息")
    @GetMapping("/info")
    public ActivityRecordBO getActivityRecordInfo(@RequestParam("serialNumber") String serialNumber) {
        return activityService.getActivityRecordInfo(serialNumber);
    }

    /**
     * 根据处方笺编号批量获取参与的活动信息
     * @param serialNumbers
     * @return
     */
    @GetMapping("templateInfo")
    public List<ActivityTemplateInfoVO> getActivityTemplateInfo(@RequestParam("serialNumbers") List<String> serialNumbers) {
        return activityService.getActivityTemplateInfo(serialNumbers);
    }

    /**
     * 根据处方笺获取活动信息  可能不是不是临观活动
     */
    @ApiOperation(value = "根据处方笺获取活动记录信息")
    @GetMapping("/info/new")
    public ResponseVO<ActivityRecord> getActivityRecordFromAll(@RequestParam("serialNumber") String serialNumber) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, activityService.getActivityRecordFromAll(serialNumber));
    }

    /**
     * 获取处方的活动关联信息【批量】
     *
     * @param serialNumbers
     * @return
     */
    @ApiOperation(value = "根据处方笺获取活动信息")
    @GetMapping("/relation/infos")
    public List<PresActivityRelationInfoBO> getActivityRelationBySerialNumbers(@RequestParam("serialNumbers") List<String> serialNumbers) {

        return activityPresRelationService.getActivityRelationBySerialNumbers(serialNumbers);
    }

    /**
     * 获取线下处方相关信息
     *
     * @param serialNumber
     * @return
     */
    @ApiOperation(value = "根据处方笺获取处方信息")
    @GetMapping("/pres/infos")
    public PresActivityInfoBO getPresActivityInfoBySerialNumber(@RequestParam("serialNumber") String serialNumber) {

        return activityService.getPresActivityInfoBySerialNumber(serialNumber);
    }

    /**
     * 获取处方的活动信息【批量】
     *
     * @param presIds
     * @return
     */
    @ApiOperation(value = "获取处方活动标签【批量】")
    @GetMapping("/getPresIfExistActivity")
    public ResponseVO<Map<Long, Integer>> getPresIfExistActivity(@RequestParam("presIds") List<Long> presIds, @RequestParam("prescriptionType") Integer prescriptionType) {
        return PublicService.returnResponseVO(activityPresRelationService.getPresIfExistActivity(presIds, prescriptionType));
    }
    /**
     * 获取处方的活动信息【批量】
     *
     * @param serials
     * @return
     */
    @ApiOperation(value = "根据处方笺编号获取处方活动标签【批量】")
    @GetMapping("/getPresNoteInActivity")
    public Map<String, Integer> getPresNoteIfExistActivity(@RequestParam("serials") List<String> serials) {
        return activityPresRelationService.getPresNoteIfExistActivity(serials);
    }
    /**
     * 活动分页列表
     *
     * @param activityInfoDTO
     * @return
     */
    @RequestMapping("/getActivityInfoPage")
    public PageResult<ActivityInfoBO> getActivityInfoPage(@RequestBody ActivityInfoDTO activityInfoDTO) {
        return activityService.getActivityInfoPage(activityInfoDTO);
    }

    /**
     * 更新随访计划id
     *
     * @param serialNumber
     * @param daPlanId
     * @return
     */
    @PostMapping("/modify/daPlanId")
    public boolean updateActivityDaPlanId(@RequestParam("serialNumber") String serialNumber, @RequestParam("daPlanId") Long daPlanId) {
        return activityService.updateActivityDaPlanId(serialNumber, daPlanId);
    }




    /**
     * 获取1小时内线下处方是否开具
     *
     * @param doctorId
     * @return
     */
    @GetMapping("/getRecomOfflineFlag")
    public boolean getRecomOfflineFlag(@RequestParam("doctorId") Long doctorId,@RequestParam("patientId") Long patientId,@RequestParam(value = "times",required = false) String times) {
        log.info("获取1小时内线下处方是否开具：doctorId{}：patientId{}：times{}",doctorId,patientId,times);
        return activityService.getRecomOfflineFlag(doctorId,patientId,times);
    }

    @GetMapping("/valid/group/activity/record")
    public ActivityRecord getActivityRecordWithValidGroup(@RequestParam("recommendId") Long recommendId) {
        log.info("获取有效组的临观活动记录参数recommendId:{}", recommendId);
        return activityService.getActivityRecordWithValidGroup(recommendId);
    }

    @GetMapping("/valid/group/activity/record/serialNumber")
    public ActivityRecord getActivityRecordWithValidGroupBySerialNum(@RequestParam("serialNumber") String serialNumber) {
        log.info("获取有效组的临观活动记录参数serialNumber:{}", serialNumber);
        return activityService.getActivityRecordWithValidGroupBySerialNum(serialNumber);
    }

    @PostMapping("/activityTemplateList")
    public PageResult<ActivityTemplateListVO> activityTemplateList(@RequestBody ActivityTemplateListDTO dto) {
        log.info("activityTemplateList:ActivityTemplateListDTO={}", dto);
        return activityService.activityTemplateList(dto);
    }

    /**
     * 筛选出有正在进行中随访计划的患者
     * @return
     */
    @PostMapping("/getPatientsActivityFollowUp")
    @ApiOperation(value = "筛选出有正在进行中随访计划的患者", httpMethod = "POST")
    public ResponseVO<List<Long>> getPatientsActivityFollowUp(@RequestParam("activityId") Long activityId,
                                                              @RequestParam("ucDoctorId") Long ucDoctorId,
                                                              @RequestParam("ucPatientIdList") List<Long> ucPatientIdList) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, activityService.getPatientsActivityFollowUp(activityId, ucDoctorId, ucPatientIdList));
    }

    @PostMapping("/getActivityGroupNameById")
    @ApiOperation(value = "根据临观活动id查询组名称", httpMethod = "POST")
    public ResponseVO<String> getActivityGroupNameById(@RequestParam("activityId") Long activityId) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, activityService.getActivityGroupNameById(activityId));
    }

    @PostMapping("/getActivityGroupNameListByIdList")
    @ApiOperation(value = "根据临观活动id集合批量查询组名称", httpMethod = "POST")
    public ResponseVO<List<ActivityRecordBaseInfoVO>> getActivityGroupNameListByIdList(@RequestParam("activityIdList") List<Long> activityIdList) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, activityService.getActivityGroupNameListByIdList(activityIdList));
    }

    @GetMapping("/getActivityRecordList")
    @ApiOperation(value = "获取临观活动列表", httpMethod = "GET")
    public ResponseVO<List<ActivityRecordBaseInfoVO>> getActivityRecordList(@RequestParam("agencyId") Integer agencyId) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, activityService.getActivityRecordList(agencyId, null));
    }

    @GetMapping("/getActivityHistoryRecordById")
    @ApiOperation(value = "获取临观历史活动信息", httpMethod = "GET")
    public ResponseVO<ActivityRecordBaseInfoVO> getActivityHistoryRecordById(@RequestParam("activityTemplateId") Long activityTemplateId) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, activityService.getActivityHistoryRecordById(activityTemplateId));
    }

    @PostMapping("/getPatientJoinActGroupRelavantRecom")
    @ApiOperation(value = "查询患者临观组关联处方", httpMethod = "POST")
    public ResponseVO<String> getPatientJoinActGroupRelavantRecom(@RequestParam("activityId") Long activityId, @RequestParam("patientId") Long patientId, @RequestParam("doctorId") Long doctorId) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, activityService.getPatientJoinActGroupRelavantRecom(activityId, patientId, doctorId));
    }

    @PostMapping("/getPatientActGroupRelavantRecomList")
    @ApiOperation(value = "查询患者临观组关联处方集合", httpMethod = "POST")
    public ResponseVO<List<PatientActGroupRelavantRecomInfoVO>> getPatientActGroupRelavantRecomList(@RequestParam("activityId") Long activityId, @RequestParam("patientIdList") List<Long> patientIdList, @RequestParam("doctorId") Long doctorId) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, activityService.getPatientActGroupRelavantRecomList(activityId, patientIdList, doctorId));
    }

    @GetMapping("/getActivityRecordDetail")
    @ApiOperation(value = "获取临观活动详情", httpMethod = "GET")
    public ActivityGroupDetailVO getActivityGroupDetail(@RequestParam("doctorId") Long doctorId, @RequestParam("activityId") Long activityId) {
        return activityService.getActivityGroupDetail(activityId, doctorId);
    }

    @GetMapping("/checkActivityIsCommon")
    @ApiOperation(value = "查询临观活动状态是否正常", httpMethod = "GET")
    public ResponseVO<Boolean> checkActivityIsCommon(@RequestParam("activityId") Long activityId) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, activityTemplateService.checkActivityIsCommon(activityId));
    }

    @PostMapping("/getActivityIdBySerialNumber")
    @ApiOperation(value = "根据处方笺编号获取临观活动id", httpMethod = "POST")
    public ResponseVO<Long> getActivityIdBySerialNumber(@RequestParam("serialNumber") String serialNumber) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, activityTemplateService.getActivityIdBySerialNumber(serialNumber));
    }

}
