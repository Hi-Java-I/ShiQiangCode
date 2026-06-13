package com.naiterui.ehp.bs.recommend.remote;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.constant.SwaggerTag;
import com.drstrong.health.common.dto.DoctorCooperationStatusDTO;
import com.drstrong.health.common.dto.survey.PictureSurveySendDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientCaseInfoRequest;
import com.drstrong.health.common.vo.activityGroup.ActivityGroupPatientDetailVO;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.drstrong.health.order.model.request.DoctorQueryRequest;
import com.naiterui.ehp.bp.bo.doctor.DoctorCityInfo;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.recommend.param.RecomBuyNotifyParamBO;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import com.naiterui.ehp.bp.domain.activity.GroupPatientVO;
import com.naiterui.ehp.bp.domain.activity.request.PatientAutoEnterGroupReq;
import com.naiterui.ehp.bp.domain.activity.request.SingleJoinGroupRequest;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bo.RecordHospitalBO;
import com.naiterui.ehp.bs.recommend.vo.PatientNameVO;
import com.naiterui.ehp.bs.recommend.vo.dto.DoctorRecordDTO;
import com.naiterui.ehp.bs.recommend.vo.dto.RecordHospitalDTO;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author guoyongxiang
 * @date 2019-07-23 19:52
 * @since 1.0.0
 */
//@FeignClient(name = "health-doctor", url = "${ehp.domain.ad}", configuration = FeignConfiguration.class)
@FeignClient(name = ServiceNameConstants.DOCTOR, configuration = FeignConfiguration.class)
public interface IDoctorFeignClient {
    /**
     * 获取医生互联网医院信息
     * @param doctorId
     * @return
     * @throws BusinessException
     */
    @GetMapping("/inner/recordHospital/info/byDoctor")
    RecordHospitalDTO newGetRecordHospitalByDoctor(@RequestParam("doctorId") Long doctorId) throws BusinessException;


	@RequestMapping("inner/userinfo/recom")
	RecomUserInfoBO getDoctorAndPatientInfo(@RequestParam("doctorId") Long doctorId,
			@RequestParam("patientId") Long patientId, @RequestParam("fetchNickname") Integer fetchNickname);

    /**
     * 获取医生备案实名信息
     *
     * @param doctorId
     *
     * @return
     */

    @RequestMapping("inner/userinfo/doctorRecordInfo")
    DoctorRecordDTO getDoctorRecordInfo(@RequestParam("doctorId") Long doctorId);

    /**
     * 获取医生备案医院
     *
     * @param doctorId
     *
     * @return
     */

    @RequestMapping("inner/recordHospital/info/byDoctor")
    RecordHospitalBO getRecordHospitalByDoctor(@RequestParam("doctorId") Long doctorId);

    /**
     * 是否中医
     * @param doctorId
     * @return
     */
    @RequestMapping("inner/chinese/doctor/ifChinese")
    Boolean ifChinese(@RequestParam("doctorId") Long doctorId);

    /**
     * 医生姓名批量查询
     * @param doctorIds
     * @return
     */
    @RequestMapping("inner/chinese/doctor/names")
    Map<Long,String> doctorNames(@RequestParam("doctorIds") Set<Long> doctorIds);

    /**
     * 获取签名授权 ture:已授权 false:未授权
     * @param doctorId
     * @return
     */
    @RequestMapping("inner/doctor/ifAuthorizeSign")
    Boolean ifAuthorizeSign(@RequestParam("doctorId") Long doctorId);

    /**
     * 获取医生的互联网医院
     *
     * @param doctorId
     * @return
     */
    @GetMapping("inner/doctor/agencyId")
    Integer getDoctorAgencyId(@RequestParam("doctorId") Long doctorId);


    @GetMapping("inner/doctor/agencyId/byUcDoctorId")
    Integer getDoctorAgencyIdByUcDoctorId(@RequestParam("ucDoctorId") Long ucDoctorId);

    @RequestMapping("/inner/token/check")
    Boolean checkToken(@RequestParam Long doctorId, @RequestParam String token) throws BusinessException;

    @RequestMapping("/inner/recordHospital/info/byId")
    RecordHospitalDTO getRecordHospitalById(@RequestParam Integer hospitalId) throws BusinessException;

    @RequestMapping("/rePurchase/updateSendCycle")
    void updateSendCycle(@RequestParam Long patientId) throws BusinessException;

    /**
     * 获取医生对应患者名称信息
     * @param doctorId
     * @param namekey
     * @return
     * @throws BusinessException
     */
    @RequestMapping("/inner/userinfo/patientNames")
    Map<Long, PatientNameVO> getPaientNames(@RequestParam Long doctorId, @RequestParam String namekey) throws BusinessException;

    @RequestMapping("inner/notify/recom/buy")
    void sendBuyNotify(@RequestBody RecomBuyNotifyParamBO paramBO) throws BusinessException;

    @RequestMapping("inner/consult/checkNeedCharge")
    Integer checkIfNeedCharge(@RequestParam Long doctorId, @RequestParam Long patientId);

    @GetMapping("inner/doctor/switch/pharmacy-remark/status")
    Integer getPharmacyRemarkSwitchStatus(@RequestParam Long ucDoctorId);
    @GetMapping(value = "/inner/surveyRemote/getSurveyCount")
    Integer getSurveyCount(@RequestParam("recomId") Long recomId, @RequestParam("onLine") Integer onLine);

    @ApiModelProperty("图片量表新增或更新")
    @PostMapping("/inner/survey/saveOrUpdate/picture/survey")
    PictureSurveySendDTO saveOrUpdatePictureSurvey(@RequestBody PictureSurveySendDTO pictureSurveySendDto);

    @ApiOperation("删除图片量表")
    @GetMapping("/inner/survey/delete/picture/survey")
    Void deletePictureSurvey(@RequestParam("surveySendId") Long surveySendId);

    /**
     * 4.2上线后可删除
     * @param request
     */
    @PostMapping("/inner/activity/group/singleJoinGroup")
    void singleJoinGroup(@RequestBody SingleJoinGroupRequest request);

    @PostMapping("/inner/activity/group/maintainGroupSerialNumber")
    void maintainGroupSerialNumber(@RequestBody SingleJoinGroupRequest request);

    @PostMapping( "/inner/activity/group/queryBySerialNumber")
    ActivityGroupPatientDetailVO queryBySerialNumber(@RequestParam("serialNumber") String serialNumber);

    @PostMapping( "/inner/activity/group/queryGroupListByActivityIdAndDoctorId")
    List<GroupPatientVO> queryGroupListByActivityIdAndDoctorId(@RequestParam("activityId") Long activityId, @RequestParam("doctorId") Long doctorId);

    @PostMapping( "/inner/activity/group/queryGroupIdListByDoctorId")
    List<Long> queryGroupIdListByDoctorId(@RequestParam("doctorId") Long doctorId);

    @PostMapping( "/inner/activity/group/checkPatientRepeatJoinActivityGroup")
    Boolean checkPatientRepeatJoinActivityGroup(@RequestParam("ucPatientId") Long ucPatientId);

    @GetMapping("/inner/team/getTeamIdByDoctorId")
    Long getTeamIdByDoctorId(@RequestParam("doctorId") Long doctorId);

    @ApiOperation(value = "更新医生合作信息",tags = SwaggerTag.FEAT_RECOMMEND_OF_DATA_ANALYSE)
    @PostMapping("/inner/doctor/updateByDoctorCooperationStatusDTO")
    String updateByDoctorCooperationStatusDTO(@RequestBody DoctorCooperationStatusDTO dto);

    @GetMapping("/inner/doctor/city/query")
    ResponseVO<DoctorCityInfo> queryDoctorCityInfoById(@RequestParam("doctorId") Long doctorId, @RequestParam("ucDoctorId") Long ucDoctorId);

    /**
     * 批量发送医生系统通知
     *
     * @param noticePushMqRequest
     * @return
     */
    @PostMapping("/inner/notify/doctor/system/batchSend")
    Result<Void> batchSendDoctorNotice(@RequestBody List<NoticePushMqRequest> noticePushMqRequest);

    @ApiModelProperty("患者自动入组")
    @PostMapping("/inner/user/patientGroup/autoEnterGroup")
    ResponseVO<Void> patientAutoEnterGroup(@RequestBody PatientAutoEnterGroupReq patientAutoEnterGroupReq);

    @PostMapping("/inner/doctor/city/list")
    List<DoctorCityInfo> listDoctorCityInfoById(@RequestBody Set<Long> ucDoctorIds);

    @PostMapping("user/getDoctorInfoByIds")
    @ApiOperation("根据医生ID获取医生信息")
    ResponseVO<DoctorInfoVO> getDoctorInfoByIds(@RequestBody DoctorQueryRequest doctorQueryRequest);

    @PostMapping("/inner/doctor/getMedicationAddedBoolNewByDoctor")
    @ApiOperation("获取医生协定方是否添加常用药品")
    ResponseVO<Map<String, Boolean>> getMedicationAddedBoolNewByDoctor(@RequestParam("doctorId") Long doctorId);

    @PostMapping("/patientCaseInfo/whetherShareCase")
    @ApiOperation("判断是否分享过病例")
    Result<Void> whetherShareCase(@RequestBody PatientCaseInfoRequest request);

    @GetMapping("/inner/service/setting/queryAuthXufang")
    @ApiOperation("查询授权处方")
    ResponseVO<Boolean> queryAuthXufang(@RequestParam("ucDoctorId") Long ucDoctorId);
}
