package com.naiterui.ehp.bs.patient.controller.usercenter;

import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.vo.PrivateGroupVO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.patient.dto.bind.MyDoctorDTO;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.feign.DoctorFeignClient;
import com.naiterui.ehp.bs.patient.service.IDrTeamPatientPoolService;
import com.naiterui.ehp.bs.patient.service.IPatientDoctorService;
import com.naiterui.ehp.bs.patient.service.IPatientService;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.vo.consult.TeamDoctorConsultVO;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorVO;
import com.naiterui.ehp.bs.patient.vo.parameters.BindDoctorVO;
import com.naiterui.ehp.bs.patient.vo.requestparam.DoctorTeamParam;
import com.naiterui.ehp.bs.patient.vo.team.DrTeamInfoVO;
import com.naiterui.ehp.bs.patient.vo.team.DrTeamVO;
import com.naiterui.ehp.bs.patient.vo.team.PatientTeamVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.*;

/**
 * @author: zkp
 * @date: 2021/9/2
 */
@Slf4j
@Api(tags = "接入用户中心患者服务 controller")
@RequestMapping("user")
@RestController
public class UserCenterPatientController {


    @Value("${bind.hello.message}")
    private String sayHelloMessage;

    @Autowired
    private IPatientDoctorService patientDoctorService;

    @Autowired
    private IPatientService patientService;

    @Autowired
    private DoctorFeignClient doctorFeignClient;

    @Autowired
    private IDrTeamPatientPoolService patientPoolService;

    @PostMapping("/doctor/my")
    @ApiOperation(value = "我的医生列表", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<PageVO<DoctorVO>> myDoctor(MyDoctorDTO pageParamVO) throws BusinessException {
        Long ucUserId = UserUtil.getUserId();
        log.info("我的医生列表 请求参数 patientId={},pageParamVO={}", ucUserId, pageParamVO);
        // 参数校验
        if (ucUserId == null || ucUserId < 0) {
            log.error("我的医生列表 请求参数错误 patientId={} pageParamVO={}", ucUserId, pageParamVO);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        PageVO<DoctorVO> page = this.patientDoctorService.getMyDoctorsByUserCenter(ucUserId, pageParamVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, page);
    }

    @PostMapping("/doctor/my/drop-down")
    @ApiOperation(value = "我的医生列表-下拉", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<PageVO<DoctorVO>> myDoctorDropDown(MyDoctorDTO pageParamVO) throws BusinessException {
        Long ucUserId = UserUtil.getUserId();
        log.info("我的医生列表 请求参数 patientId={},pageParamVO={}", ucUserId, pageParamVO);
        // 参数校验
        if (ucUserId == null || ucUserId < 0) {
            log.error("我的医生列表 请求参数错误 patientId={} pageParamVO={}", ucUserId, pageParamVO);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        PageVO<DoctorVO> page = this.patientDoctorService.getMyDoctorDropDown(ucUserId, pageParamVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, page);
    }


    @PostMapping("/doctor/detail")
    @ApiOperation(value = "医生详情", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<DoctorVO> detail(@RequestParam Long userId, @RequestParam Long doctorUserId) throws Exception {
        log.info("医生详细信息 请求参数：doctorUserId={}, patientUserId={}", doctorUserId, userId);
        // 参数校验
        if (doctorUserId == null || userId == null) {
            log.error(" patient doctor detail ERROR ; illegal param : doctorUserId={}, patientUserId={}", doctorUserId, userId);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        DoctorVO doctorVo = this.patientDoctorService.getDoctorDetailByUserCenter(doctorUserId, userId);
        return PublicService.returnResponseVO(doctorVo);
    }

    @PostMapping("/doctor/share-detail")
    @ApiOperation(value = "医生详情", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<DoctorVO> shareDetail(@RequestParam Long doctorUserId) throws Exception {
        log.info("医生详细信息 请求参数：doctorUserId={}", doctorUserId);
        // 参数校验
        if (doctorUserId == null ) {
            log.error(" patient doctor detail ERROR ; illegal param : doctorUserId={}", doctorUserId);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        DoctorVO doctorVo = this.patientDoctorService.getDoctorDetailByUserCenterShare(doctorUserId);
        return PublicService.returnResponseVO(doctorVo);
    }


    @PostMapping("/doctor/code")
    @ApiOperation(value = "获取医生二维码", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<String> code(Long doctorId, Integer agencyId) {
        String qrCode = patientDoctorService.getQRCode(doctorId, agencyId);
        return PublicService.returnResponseVO(qrCode);
    }


    /**
     * 三方合作 免费直接绑定 付费不绑定return 0
     * @return
     */
    @GetMapping("/patient/doctor/bind")
    @ApiOperation(value = "三方合作 免费直接绑定 付费不绑定", httpMethod = "GET", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result createPatientBindDoctor(@NotNull(message = "医生 id 不能为空") Long ucDoctorId, Integer source, String remarks,@RequestParam(value = "priceFree", required = false, defaultValue = "false") Boolean priceFree,@RequestParam(value = "consultType", required = false) Integer consultType) {
        log.info("【三方合作/patient/doctor/bind】三方合作 免费直接绑定 付费不绑定return 0 ucDoctorId：{}， source：{}, remarks:{} priceFree:{}", ucDoctorId, source, remarks,priceFree);
        String groupId = patientService.bindPatientDoctor(BindDoctorVO.builder().ucUserId(UserUtil.getUserId()).ucDoctorId(ucDoctorId).bindSource(source).isCallbackBind(Boolean.FALSE).remarks(remarks).isScanCallbackFlag(Boolean.FALSE).priceFree(priceFree).consultType(consultType).build());
        return Result.success().data(groupId);
    }


    @GetMapping("/patient/doctor/check")
    @ApiOperation(value = "校验医患绑定", httpMethod = "GET", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result checkPatientBindDoctor(@NotNull(message = "医生 id 不能为空") Long ucDoctorId) {
        log.info("【校验医患绑定】ucDoctorId：{}， source：{}", ucDoctorId);
        return Result.success().data(patientService.checkPatientBindDoctor(ucDoctorId) ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());
    }


    @Autowired
    private ImServiceApi imServiceApi;


    /**
     * 测试接口,发送患者私聊群消息
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    @GetMapping("/bound/TestGroup")
    @ApiOperation(value = "获取医患群组id", httpMethod = "GET", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<String> getGroupId(Long ucDoctorId, Long ucPatientId) {
        //医患群
        CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
        if (response.isSuccess()) {
            //私聊群
            CommonResponse<PrivateGroupVO> privateGroup = imServiceApi.getPrivateGroup(ucPatientId, ucDoctorId);
            PrivateGroupVO data = privateGroup.getData();
            Map<String, Object> map = new HashMap<>();
            String msg = String.format(sayHelloMessage, ucDoctorId, ucDoctorId);
            map.put("toPatient", msg);
            map.put("toDoctor", msg);
            map.put("toBd", msg);
            map.put("toDa", msg);
            String groupId = data.getGroupId();
            //发送系统消息
            imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(String.valueOf(MsgTypeEnum.PATIENT_SCAN_DOCTOR_QR_CODE.getBusinessType())), map);
            Map<String, Object> msgContentMap = new HashMap<>();
            msgContentMap.put("ucPatientId", ucPatientId);
            msgContentMap.put("ucDoctorId", ucDoctorId);
            msgContentMap.put("caseMessage", YesNoEnum.YES.getValue());
            //发送健康信息消息
            imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(MsgTypeEnum.FILL_HEALTH_INFO.getBusinessType()), msgContentMap);

            //发送线下病历消息
            imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(MsgTypeEnum.OFFLINE_CASE.getBusinessType()), msgContentMap);

        }
        return Result.success(response.getData());
    }

    /**
     * 是否存在医生团队
     * @return
     */
    @GetMapping("/exist/doctor-team")
    @ApiOperation(value = "是否存在医生团队", httpMethod = "GET", produces = MediaType.APPLICATION_JSON_VALUE)
    public CommonResponse<PatientTeamVO> patientExistDoctorTeam() {
        Long ucUserId = UserUtil.getUserId();
        PatientTeamVO patientTeamVO = PatientTeamVO.builder().existDoctorTeam(doctorFeignClient.existDoctorTeam(ucUserId)).build();
        return CommonResponse.success(patientTeamVO);
    }

    /**
     * 患者加入的团队列表
     * @return
     */
    @GetMapping("/patientJoinDoctorTeam/list")
    @ApiOperation(value = "患者加入的团队列表", httpMethod = "GET", produces = MediaType.APPLICATION_JSON_VALUE)
    public CommonResponse<PageVO<DrTeamVO>> patientJoinDoctorTeamList(PageParamVO param) {
        Long ucUserId = UserUtil.getUserId();
        return CommonResponse.success(patientPoolService.patientJoinDoctorTeamList(ucUserId, param));
    }


    /**
     * 团队成员信息
     * @return
     */
    @PostMapping("/doctorTeamMemberInfo/list")
    @ApiOperation(value = "团队成员信息", httpMethod = "GET", produces = MediaType.APPLICATION_JSON_VALUE)
    public CommonResponse<DrTeamInfoVO> doctorTeamMemberInfo(@RequestBody @Validated DoctorTeamParam param) {
        Long ucUserId = UserUtil.getUserId();
        log.info("医生列表 请求参数 patientId={},DoctorTeamParam={}", ucUserId, param);
        // 参数校验
        if (ucUserId == null || ucUserId < 0) {
            log.error("我的医生列表 请求参数错误 patientId={} DoctorTeamParam={}", ucUserId, param);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        return CommonResponse.success(patientDoctorService.doctorTeamMemberInfo(ucUserId, param.getTeamId(), param.getPage(), param.getNum()));
    }

    /**
     * 是否绑定团队其他医生
     * @return
     */
    @GetMapping("/team/bindOtherDoctor")
    @ApiOperation(value = "团队内是否关注其他医生", httpMethod = "GET", produces = MediaType.APPLICATION_JSON_VALUE)
    public CommonResponse<PatientTeamVO> bindTeamOtherDoctor(@RequestParam("teamId") Long teamId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        Long ucUserId = UserUtil.getUserId();
        return CommonResponse.success(patientDoctorService.bindTeamOtherDoctor(teamId, ucUserId, ucDoctorId));
    }


    /**
     * 团队医生问诊校验
     * @return
     */
    @GetMapping("/team/doctorConsultationCheck")
    @ApiOperation(value = "团队医生问诊校验", httpMethod = "GET", produces = MediaType.APPLICATION_JSON_VALUE)
    public CommonResponse<TeamDoctorConsultVO> teamDoctorConsultationCheck(@RequestParam("ucDoctorId") Long ucDoctorId) {
        Long ucUserId = UserUtil.getUserId();
        return CommonResponse.success(patientDoctorService.teamDoctorConsultCheck(ucUserId, ucDoctorId));
    }

}
