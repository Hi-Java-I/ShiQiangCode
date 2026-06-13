package com.drstrong.health.message.tccc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.response.patient.PrePatientResponse;
import com.drstrong.health.common.vo.tccc.CallDetailRecordVO;
import com.drstrong.health.message.model.request.LatestCallersRequest;
import com.drstrong.health.message.model.request.TcccInspectionRequest;
import com.drstrong.health.message.model.request.TcccTimeRequest;
import com.drstrong.health.message.model.request.UserInfoRequest;
import com.drstrong.health.message.remote.DoctorAssistantFeignPlus;
import com.drstrong.health.message.remote.PrePatientFeignPlus;
import com.drstrong.health.message.remote.UserRemotePlus;
import com.drstrong.health.message.tccc.config.TencentCloudProperties;
import com.drstrong.health.message.tccc.entity.CallDetailRecord;
import com.drstrong.health.message.tccc.entity.CallDetailRecordAudio;
import com.drstrong.health.message.tccc.entity.TcccSeat;
import com.drstrong.health.message.tccc.enums.*;
import com.drstrong.health.message.tccc.mapper.CallDetailRecordMapper;
import com.drstrong.health.message.tccc.request.TcccCallBackRequest;
import com.drstrong.health.message.tccc.response.CallerInfoVO;
import com.drstrong.health.message.tccc.response.CdrVO;
import com.drstrong.health.message.tccc.service.ICallDetailRecordAudioService;
import com.drstrong.health.message.tccc.service.ICallDetailRecordService;
import com.drstrong.health.message.tccc.service.ITcccSeatService;
import com.drstrong.health.message.tccc.util.SkillGroupUtil;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientIdCardVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.drstrong.health.common.model.Result;
import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author lx
 * @date 2023/1/31 17:59
 */
@RestController
@RequestMapping("/inner/tccc")
@Slf4j
public class InnerTcccCallBackController {
    @Resource
    private ICallDetailRecordService callDetailRecordService;

    @Resource
    private ICallDetailRecordAudioService callDetailRecordAudioService;

    @Autowired
    private TencentCloudProperties tencentCloudProperties;

    @Autowired
    private CallDetailRecordMapper callDetailRecordMapper;

    @Resource
    private SkillGroupUtil skillGroupUtil;

    @Resource
    private UserRemotePlus userRemotePlus;

    @Resource
    private DoctorAssistantFeignPlus doctorAssistantFeignPlus;
    
    @Resource
    private ITcccSeatService tcccSeatService;

    @Resource
    private PrePatientFeignPlus prePatientFeignPlus;

    /**
     * 腾讯云呼叫中心数据推送回调，通话结束时触发此回调，会推送两种数据：一是cdr通话记录，二是录音数据文件，且这两种数据不保证推送时顺序。
     * 参考文档：https://cloud.tencent.com/document/product/679/67257
     * 参考文档：https://cloud.tencent.com/document/product/679/67258
     *
     * @param routeCallbackRequest 数据类型：cdr通话记录；record录音数据；
     * @return {@link String}
     */
    @PostMapping("/data-push/callback")
    public CallBackResponse callback(@RequestBody RouteCallbackRequest routeCallbackRequest){
        log.info("tccc三方服务回调:{}", JSONObject.toJSONString(routeCallbackRequest));
        TcccCallBackRequest request = new ObjectMapper().convertValue(routeCallbackRequest.getRequest(), TcccCallBackRequest.class);
        String action = request.getAction();
        Map<String, Object> params = request.getParams();

        // 鉴权
        if (!auth(params)){
            log.error("tccc callback auth, 非法请求, action={}, params={}", action, params);
            return CallBackResponse.fail("You don't have permissions");
        }

        // cdr数据：保存通话记录，如果是呼入（患者回拨）为新增操作，如果是呼出（bd主动拨打患者）为更新操作。
        if (Objects.equals(action, TcccActionEnum.CDR.getCode())) {
            Boolean update = callDetailRecordService.saveOrUpdateCallDetailRecord(getCallDetailRecordFromParams(params));
            if (Boolean.FALSE.equals(update)){
                log.error("保存cdr失败, params={}", params);
            }
            return CallBackResponse.ok();
        }

        // 录音数据：保存录音数据
        if (Objects.equals(action, TcccActionEnum.RECORD.getCode())) {
            callDetailRecordAudioService.save(getCallDetailRecordAudioFromParams(params));
            return CallBackResponse.ok();
        }

        log.error("错误的数据推送类型，action={}", action);
        return CallBackResponse.fail("wrong action");
    }

    /**
     * 根据 tccc_session_id 查询通话记录
     *
     * @param sessionId 腾讯云呼叫中心会话id
     * @return 通话记录详情
     */
    @ApiOperation("根据 tccc_session_id 查询通话记录")
    @GetMapping("/queryBySessionId")
    public Result<CallDetailRecordVO> getBySessionId(@RequestParam("sessionId") String sessionId) {
        return callDetailRecordService.getBySessionId(sessionId);
    }

    @PostMapping("/findListByUcCallerIdAndUcCalleeId")
    public List<CdrVO> findListByUcCallerIdAndUcCalleeId(@RequestBody  TcccTimeRequest request) {
        log.info("根据时间段查询 通话记录 ucUserFirst:{} ucUserSecond:{} timeFrom:{} timeTO:{}",request.getUcUserFirst(),request.getUcUserSecond(),request.getTimeFrom(),request.getTimeTo());
        List<CdrVO>  cdrVOList = callDetailRecordService.findListByUcCallerIdAndUcCalleeId(request.getUcUserFirst(),request.getUcUserSecond(),request.getTimeFrom(),request.getTimeTo(),request.getChatTime() );
        log.info("根据时间段查询 通话记录 成功 ucUserFirst:{} ucUserSecond:{} timeFrom:{} timeTO:{} cdrVOList:{}",request.getUcUserFirst(),request.getUcUserSecond(),request.getTimeFrom(),request.getTimeTo(),cdrVOList);
        return cdrVOList;
    }


    @PostMapping("/findListByUcCallerIdAndUcCalleeIdOneWay")
    public List<CdrVO> findListByUcCallerIdAndUcCalleeIdOneWay(@RequestBody  TcccTimeRequest request) {
        log.info("根据时间段查询 通话记录 单向版本 TcccTimeRequest:{}",JSONObject.toJSONString(request));
        List<CdrVO>  cdrVOList = callDetailRecordService.findListByUcCallerIdAndUcCalleeIdOneWay(request);
        log.info("根据时间段查询 通话记录 单向版本 成功 TcccTimeRequest:{}",JSONObject.toJSONString(request));
        return cdrVOList;
    }

    @PostMapping("/findTcccEndTimeByUcCallerIdAndUcCalleeIdOneWay")
    public CdrVO findTcccEndTimeByUcCallerIdAndUcCalleeIdOneWay(@RequestBody TcccTimeRequest request) {
        log.info("通过呼入/呼出用户id查询最后一次通话时间 单向版本 ucUserFirst：{}，ucUserSecond：{}", request.getUcUserFirst(), request.getUcUserSecond());
        CdrVO vo = callDetailRecordService.findTcccEndTimeByUcCallerIdAndUcCalleeIdOneWay(request.getUcUserFirst(), request.getUcUserSecond(), request.getChatTime());
        log.info("通过呼入/呼出用户id查询最后一次通话时间 单向版本 成功 ucUserFirst：{}，ucUserSecond：{}，tcccEndTime：{}",request.getUcUserFirst(), request.getUcUserSecond(), vo);
        return vo;
    }

    /**
     * 根据工单ID，对应的BD/DA -> Doctor/patient 通话
     */
    @PostMapping("/findListByBusinessInfoAndUcUserId")
    public List<CallDetailRecordVO> findListByBusinessInfoAndUcUserId(@RequestBody TcccInspectionRequest request) {
        log.info("根据工单ID，以及对应的用户中心ID和身份类型查询通话记录, TcccInspectionRequest:{}",JSONObject.toJSONString(request));
        List<CallDetailRecordVO> cdrVOList = callDetailRecordService.findListByBusinessInfoAndUcUserId(request);
        log.info("根据工单ID，以及对应的用户中心ID和身份类型查询通话记录 成功，result:{}",JSONObject.toJSONString(cdrVOList));
        return cdrVOList;
    }

    private boolean auth(Map<String, Object> params){
        String sdkAppId = params.getOrDefault("SdkAppId", 0L).toString();
        if (!Objects.equals(sdkAppId, tencentCloudProperties.getSdkAppId().toString())) {
            log.error("tccc callback auth, 错误的SdkAppId, sdkAppId={}", params.get("SdkAppId"));
            return false;
        }
        // todo 鉴权
        return true;
    }

    private CallDetailRecord getCallDetailRecordFromParams(Map<String, Object> params){
        // 获取回调中传入的业务信息，也就是cdr的主键id
        String cdrId = params.getOrDefault("Uui", "").toString();
        // 获取呼入和呼出信息
        Integer direction = (Integer)params.getOrDefault("Direction", 0);
        boolean isCallOut = Objects.equals(direction, TcccDirectionEnum.CALL_OUT.getValue());

        /**
         * 呼出时，也就是bd打患者电话，uui中有cdrId信息，根据此cdrId去更新cdr
         * 呼入时，也就是患者回拨bd，uui中无cdrId，此时做insert操作，这种cdr数据没有业务信息（医生id、bd姓名等），目前只做保存，暂时也不对外展示
         */
        CallDetailRecord result = new CallDetailRecord();
        if (isCallOut && StringUtils.isNotEmpty(cdrId)) {
            result.setId(Long.valueOf(cdrId));
        }else if(isCallOut && StringUtils.isEmpty(cdrId)){
            //医生电话app无法传递uui，通过sessionId再查询
            log.warn("更新cdr时，uui业务主键为空， params={}", params);
            String sessionId = params.getOrDefault("SessionId", "-1").toString();
            Result<CallDetailRecordVO> callDetailRecordResult = this.getBySessionId(sessionId);
            CallDetailRecordVO callDetailRecordVO = callDetailRecordResult.getData();
            if (Objects.isNull(callDetailRecordVO)) {
                throw new BusinessException("更新cdr时，uui业务主键为null,且session无法查询到记录");
            }
            result.setId(callDetailRecordVO.getId());
        }
        result.setCdrStatus(CdrStatusEnum.HAD_CALLBACK.getValue());
        result.setTcccSessionId(params.getOrDefault("SessionId","").toString());
        result.setTcccRecordId(params.getOrDefault("RecordId","").toString());
        result.setTcccEndStatus(params.getOrDefault("EndStatusString","").toString());
        result.setTcccDirection(direction);
        result.setTcccStartTime(getTcccTime(Long.parseLong(params.getOrDefault("StartTimestamp","0").toString())));
        result.setTcccRingTime(getTcccTime(Long.parseLong(params.getOrDefault("RingTimestamp","0").toString())));
        result.setTcccAcceptTime(getTcccTime(Long.parseLong(params.getOrDefault("AcceptTimestamp","0").toString())));
        result.setTcccEndTime(getTcccTime(Long.parseLong(params.getOrDefault("EndedTimestamp","0").toString())));
        result.setTcccDuration((Integer) params.getOrDefault("Duration", 0));
        result.setTcccCaller(params.getOrDefault("Caller","").toString());
        result.setTcccCallee(params.getOrDefault("Callee","").toString());
        result.setTcccHungUpside(params.getOrDefault("HungUpSide","").toString());
        result.setChangedBy(1L);

        try {
            // 呼入时更新业务信息
            if (!isCallOut) {
                Map<String, Object> seatUser = (Map<String, Object>) params.get("SeatUser");
                String email = seatUser.getOrDefault("Mail", "").toString();
                //如果为空，直接存个接听人手机号，姓名
                String calleePhone = params.getOrDefault("Callee", "").toString();
                if (StringUtils.isBlank(email)) {
                    result.setCalleeName("未知用户 — " + calleePhone.substring(4));
                } else {
                    //如果不为空，查角色，获取接听人信息
                    //接听人，查询坐席
                    TcccSeat callerSeat = tcccSeatService.getInfoByEmail(email);
                    log.info("根据email获取接听人信息callerSeat:{} email:{}",callerSeat,email);
                    if (Objects.nonNull(callerSeat)) {
                        Integer calleeType = UserEmailFormatEnum.getUserRoleByEmail(email);
                        result.setCalleeType(callerSeat.getSeatType());
                        result.setCalleeUcUserId(callerSeat.getSeatUcUserId());
                        result.setCalleeId(callerSeat.getId());
                        result.setCalleeErpId(Objects.equals(calleeType, UserEmailFormatEnum.DOCTOR_ASSISTANT.getUserRole()) ? callerSeat.getSeatErpId() : "");
                        result.setCalleeName(callerSeat.getSeatName());
                    } else {
                        result.setCalleeName("未知用户 — " + calleePhone.substring(4));
                    }
                }

                //拨打人：根据手机号，按患者-医生-bd-健管
                String callerPhone = params.getOrDefault("Caller", "").toString();
                //如果为空，直接存未知患者
                if (StringUtils.isBlank(callerPhone)) {
                    result.setCallerName("未知用户 — " + callerPhone.substring(4));
                } else {
                    UserInfoRequest userByPhone = getUserByPhone(callerPhone.substring(4));
                    if (Objects.nonNull(userByPhone)) {
                        result.setCallerType(userByPhone.getUserType());
                        result.setCallerUcUserId(userByPhone.getUcUserId());
                        result.setCallerId(userByPhone.getUserId());
                        result.setCallerErpId(StringUtils.isNotBlank(userByPhone.getErpId()) ? userByPhone.getErpId() : "");
                        result.setCallerName(userByPhone.getName());
                    } else {
                        result.setCallerName("未知用户 — " + callerPhone.substring(4));
                    }
                }

                //查询最近的绑定医生
                LambdaQueryWrapper<CallDetailRecord> callerQuery = new LambdaQueryWrapper<CallDetailRecord>()
                        .eq(CallDetailRecord::getTcccCallee, callerPhone)
                        .eq(CallDetailRecord::getDeleteFlag, YesNoEnum.NO.getValue())
                        .orderByDesc(CallDetailRecord::getId)
                        .last("limit 1");

                CallDetailRecord cdr = callDetailRecordMapper.selectOne(callerQuery);
                //不为空，存储是否有医生
                if (Objects.nonNull(cdr) && Objects.nonNull(cdr.getUcDoctorId())) {
                    result.setUcDoctorId(cdr.getUcDoctorId());
                    result.setDoctorId(cdr.getDoctorId());
                    result.setDoctorName(cdr.getDoctorName());
                }
            }
        } catch (Exception e) {
            log.error("呼入时更新业务信息失败", e);
        }
        return result;
    }

    private UserInfoRequest getUserByPhone(String phone) {
        UserInfoRequest userInfoRequest = new UserInfoRequest();
        //按患者-医生-bd-健管-预患者
        PatientVO patientVO = userRemotePlus.getPatientInfoByPhone(phone);
        if (Objects.nonNull(patientVO) &&  patientVO.getId() != null){
            userInfoRequest.setUcUserId(patientVO.getUcUserId());
            userInfoRequest.setUserId(patientVO.getId());
            userInfoRequest.setUserType(AccountTypeEnum.PATIENT.getValue());
            userInfoRequest.setName(StringUtils.isNotEmpty(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
            return userInfoRequest;
        }

        DoctorVO doctorVO = userRemotePlus.queryDoctorInfoByPhone(phone);
        if (Objects.nonNull(doctorVO) && doctorVO.getId() != null){
            userInfoRequest.setUcUserId(doctorVO.getUcUserId());
            userInfoRequest.setUserId(doctorVO.getId());
            userInfoRequest.setUserType(AccountTypeEnum.DOCTOR.getValue());
            userInfoRequest.setName(doctorVO.getName());
            return userInfoRequest;
        }

        BsUserInfoVO bdVO = userRemotePlus.selectByPhone(phone);
        if (Objects.nonNull(bdVO) && bdVO.getId() != null){
            userInfoRequest.setUcUserId(bdVO.getUcUserId());
            userInfoRequest.setUserId(bdVO.getId());
            userInfoRequest.setErpId(bdVO.getErpId());
            userInfoRequest.setUserType(AccountTypeEnum.ASSISTANT.getValue());
            userInfoRequest.setName(bdVO.getUserName());
            return userInfoRequest;
        }

        PrePatientResponse prePatient = prePatientFeignPlus.getPrePatientByPhone(phone);
        if (Objects.nonNull(prePatient) &&  prePatient.getId() != null) {
            userInfoRequest.setUcUserId(0L);
            userInfoRequest.setUserId(prePatient.getId());
            userInfoRequest.setErpId("");
            userInfoRequest.setUserType(AccountTypeEnum.PRE_PATIENT.getValue());
            userInfoRequest.setName(prePatient.getName());
            return userInfoRequest;
        }


        return null;
    }

    private void buildRrePatientForCall(CallDetailRecord result){
        log.info("电话呼入，无呼入人信息，查询：{}", result);
        if (Objects.isNull(result)){
            return;
        }
        if (Objects.isNull(result.getCallerType()) || Objects.equals(result.getCallerType(), 0)) {
            String tcccCaller = result.getTcccCaller();
            if (StringUtils.isBlank(tcccCaller)) {
                return;
            }
            if (tcccCaller.length() >= 11) {
                tcccCaller = tcccCaller.substring(tcccCaller.length() - 11);
            }

            //根据手机号查询预患者
            CallerInfoVO calleeInfo = doctorAssistantFeignPlus.getCalleeInfo(tcccCaller);
            if (Objects.isNull(calleeInfo)) {
                return;
            }
            result.setCallerName(calleeInfo.getCallerName());
            result.setCallerType(AccountTypeEnum.PATIENT.getValue());
            result.setCallerUcUserId(calleeInfo.getCallerUcUserId());
            result.setCallerId(calleeInfo.getCallerId());
        }
    }

    private void buildCrd(CallDetailRecord result, CallDetailRecord cdr) {
        result.setCalleeType(cdr.getCallerType());
        result.setCalleeUcUserId(cdr.getCallerUcUserId());
        result.setCalleeId(cdr.getCallerId());
        result.setCalleeErpId(cdr.getCallerErpId());
        result.setCalleeName(cdr.getCallerName());

        result.setCallerType(cdr.getCalleeType());
        result.setCallerUcUserId(cdr.getCalleeUcUserId());
        result.setCallerId(cdr.getCalleeId());
        result.setCallerErpId(cdr.getCalleeErpId());
        result.setCallerName(cdr.getCalleeName());

        result.setUcDoctorId(cdr.getUcDoctorId());
        result.setDoctorId(cdr.getDoctorId());
        result.setDoctorName(cdr.getDoctorName());

        result.setBusinessInfo(cdr.getBusinessInfo());
    }

    /**
     *
     * @param second Unix 秒级时间戳
     * @return
     */
    private Date getTcccTime(Long second){
        return new Date(second * 1000);
    }

    private CallDetailRecordAudio getCallDetailRecordAudioFromParams(Map<String, Object> params){
        CallDetailRecordAudio result = new CallDetailRecordAudio();
        result.setTcccSessionId(params.getOrDefault("SessionId","").toString());
        result.setTcccRecordId(params.getOrDefault("RecordId","").toString());
        // 录音转存COS URL(开启录音转存功能才有这个字段CustomRecordURL）
        result.setAudioUrl(params.getOrDefault("CustomRecordURL","").toString());
//        result.setAudioUrl(params.getOrDefault("RecordURL","").toString());
        result.setEndPointUser(params.getOrDefault("EndpointUser","").toString());
        result.setAudioCreateTime(getTcccTime(Long.parseLong(params.getOrDefault("Timestamp","0").toString())));
        return result;
    }

    /**
     * 关于回调接口返回值
     * 返回格式需为 json 类型，格式参考接口文档。如果成功，ErrCode 字段需要置为0。否则 TCCC 会尝试重推数据，最大重试次数为3次。
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    static class CallBackResponse{

        private String ErrMsg;

        private Integer ErrCode;

        public static CallBackResponse ok(){
            return new CallBackResponse(null, 0);
        }

        public static CallBackResponse fail(String errMsg){
            return new CallBackResponse(errMsg, -1);
        }
    }

    /**
     * 批量查询某段时间到当前时间的通话记录
     * @param request
     * @return
     */
    @PostMapping("/batchGetLatestCallerCdr")
    public Map<Long, List<CdrVO>> batchGetLatestCallerCdr(@RequestBody @Valid LatestCallersRequest request) {
        log.info("批量查询某段时间到当前时间的通话记录 LatestCallersRequest:{}",JSONObject.toJSONString(request));
        Map<Long, List<CdrVO>> cdrVOListMap = callDetailRecordService.batchGetLatestCallerCdr(request);
        log.info("批量查询某段时间到当前时间的通话记录 成功 LatestCallersResultKeys:{}", CollectionUtil.isEmpty(cdrVOListMap) ? "[]" : cdrVOListMap.keySet());
        return cdrVOListMap;
    }

    /**
     * 根据工单ID，对应的BD/DA -> Doctor/patient 通话
     */
    @PostMapping("/findConsultCallRecords")
    public List<CallDetailRecordVO> findConsultCallRecords(@RequestBody TcccInspectionRequest request) {
        log.info("根据问诊ID，以及对应的用户中心ID和身份类型查询通话记录, TcccInspectionRequest:{}",JSONObject.toJSONString(request));
        List<CallDetailRecordVO> cdrVOList = callDetailRecordService.findConsultCallRecords(request);
        log.info("根据问诊ID，以及对应的用户中心ID和身份类型查询通话记录 成功，result:{}",JSONObject.toJSONString(cdrVOList));
        return cdrVOList;
    }

    @PostMapping("/findConsultCallRecordListByBusinessIdList")
    public List<CallDetailRecordVO> findConsultCallRecordListByBusinessIdList(@RequestBody TcccInspectionRequest request) {
        log.info("根据业务ID列表，以及对应的用户中心ID和身份类型查询通话记录, TcccInspectionRequest:{}",JSONObject.toJSONString(request));
        List<CallDetailRecordVO> cdrVOList = callDetailRecordService.findConsultCallRecordListByBusinessIdList(request);
        log.info("根据业务ID列表，以及对应的用户中心ID和身份类型查询通话记录 成功，result:{}",JSONObject.toJSONString(cdrVOList));
        return cdrVOList;
    }

    @PostMapping("/findUserCallRecordList")
    public List<CallDetailRecordVO> findUserCallRecordList(@RequestBody TcccInspectionRequest request) {
        log.info("查询用户通话记录, TcccInspectionRequest:{}", JSONObject.toJSONString(request));
        List<CallDetailRecordVO> cdrVOList = callDetailRecordService.findUserCallRecordList(request);
        log.info("查询用户通话记录 成功，result:{}", JSONObject.toJSONString(cdrVOList));
        return cdrVOList;
    }
}
