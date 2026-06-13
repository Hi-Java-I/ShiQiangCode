package com.drstrong.health.cure.feign;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryPatientBacklogReq;
import com.drstrong.health.common.response.doctorassistant.PatientBacklogVO;
import com.drstrong.health.common.vo.TemplateMessageVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.cure.dto.LatestPrescriptionDoctorDTO;
import com.drstrong.health.cure.vo.old.ResponseVO;
import com.naiterui.ehp.bp.bo.patient.RequireReplyTemplateMsgBO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


/**
 * @author xialiang
 * @Description
 * @date Created in 19:51 2021/9/17
 */
@FeignClient(name = ServiceNameConstants.PATIENT)
public interface PatientFeign {
    /**
     * 公众号推送消息 使用patient服务
     * @param platformId
     * @param templateId
     * @param paramDate
     * @return
     */
    @Async
    @GetMapping(value = "/inner/push")
    ResponseVO<Boolean> messagePublishToWX(@RequestParam("platformId") Integer platformId,
                                  @RequestParam("templateId") Integer templateId,
                                  @RequestParam("paramData") String paramDate);


    @Async
    @PostMapping(value = "/inner/pushNew")
    ResponseVO<Boolean> sendMessageNew(@RequestBody TemplateMessageVO messageVo);

    @GetMapping("inner/patient/headUrl")
    ResponseVO<String> getHeadUrl(@RequestParam("patientId") Long headUrl);


    /**
     * 获取最近绑定的医生
     * @param ucPatientId
     * @return
     */
    @GetMapping("inner/patient/doctor/latest")
    LatestPrescriptionDoctorDTO getLatestDoctor(@RequestParam("ucPatientId") Long ucPatientId);


    @GetMapping("inner/patient/bindDoctorByUcId")
    String bindDoctor(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    /**
     * 团队医生问诊校验
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    @GetMapping("inner/patient/team/doctor/whetherConsult")
    Boolean teamDoctorWhetherConsult(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    /**
     * 团队医生问诊次数维护
     * @param ucPatientId
     * @param ucDoctorId
     */
    @GetMapping("inner/patient/team/doctor/teamDoctorConsultCount")
    void teamDoctorConsultCount(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @PostMapping("inner/wechat/reserve/send")
    Result<Void> sendReserve(@RequestBody RequireReplyTemplateMsgBO param);

    /**
     * @Description 患者确认复诊日期，发送公众号消息
     * @Date 2024/5/12
     * @param ucDoctorId
     * @param ucPatientId
     * @return com.drstrong.health.common.model.Result<java.lang.Void>
     **/
    @PostMapping("patient/sendPatientCureMessage")
    Result<Void> sendPatientCureMessage(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId, @RequestParam("createdAccountType") Integer createdAccountType);


    /**
     * @Description 患者修改复诊日期，发送公众号消息
     * @param ucDoctorId
     * @param ucPatientId
     **/
    @GetMapping("patient/sendPatientofficialAccountMessage")
    Result<Void> sendPatientofficialAccountMessage(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId, @RequestParam("reserveDate") String reserveDate,@RequestParam("reserveId") Long reserveId);

    /**
     * 查询患者待办列表
     *
     * @param queryPatientBacklogReq
     * @return
     */
    @PostMapping("/inner/patient/backlog/queryPatientBacklogList")
    Result<List<PatientBacklogVO>> queryPatientBacklogList(@RequestBody QueryPatientBacklogReq queryPatientBacklogReq);

    @GetMapping({"inner/config/mobile/get"})
    @ApiOperation("获取客服电话号码")
    Result<String> getMobile();

    @PostMapping("/inner/patient/getBusinessPatientProfileInfo")
    @ApiOperation(value = "后端查询业务关联就诊人", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<PatientProfileCommonVO> getBusinessPatientProfileInfo(@RequestBody PatientProfileBusinessDTO dto);

//    @PostMapping("/inner/patient/listPatientProfileEffect")
//    @ApiOperation(value = "根据ucPatientId查询有效就诊人列表", httpMethod = "POST")
//    Result<List<PatientProfileCommonVO>> listPatientProfileEffect(@RequestBody @Valid PatientProfileListDTO dto);

//    @PostMapping("/inner/patient/listPatientProfileInfoByUcPatientIds")
//    @ApiOperation(value = "批量查询关系为本人的就诊人信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
//    Result<List<PatientProfileCommonVO>> listPatientProfileInfoByUcPatientIds(@RequestBody List<Long> ucPatientIds);

    @PostMapping("/inner/patient/listPatientProfileCommon/batch")
    @ApiOperation(value = "批量查询就诊人列表公共方法", httpMethod = "POST")
    Result<List<PatientProfileCommonVO>> listPatientProfileCommonBatch(PatientProfileListCommonDTO dto);

    @PostMapping("/inner/patient/searchPatientProfileIds")
    @ApiOperation(value = "搜索就诊人：不区分禁用状态", httpMethod = "POST")
    Result<List<Long>> searchPatientProfileIds(@RequestBody PatientProfileSearchDTO dto);

    @PostMapping("/inner/patient/listPatientProfileInfo")
    @ApiOperation(value = "批量查询关联就诊人接口(不过滤删除禁用状态)", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<List<PatientProfileCommonVO>> listPatientProfileInfo(List<Long> patientProfileIds);

}
