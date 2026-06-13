package com.drstrong.health.message.tccc.controller;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.message.tccc.config.TencentCloudProperties;
import com.drstrong.health.message.tccc.entity.CallDetailRecord;
import com.drstrong.health.message.tccc.entity.CallDetailRecordAudio;
import com.drstrong.health.message.tccc.enums.CdrStatusEnum;
import com.drstrong.health.message.tccc.enums.TcccActionEnum;
import com.drstrong.health.message.tccc.enums.TcccDirectionEnum;
import com.drstrong.health.message.tccc.service.ICallDetailRecordAudioService;
import com.drstrong.health.message.tccc.service.ICallDetailRecordService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * @author lx
 * @date 2023/1/31 17:59
 */
@RestController
@RequestMapping("/tccc")
@Slf4j
@Deprecated
public class TcccCallBackController {
//    @Resource
//    private ICallDetailRecordService callDetailRecordService;
//
//    @Resource
//    private ICallDetailRecordAudioService callDetailRecordAudioService;
//
//    @Autowired
//    private TencentCloudProperties tencentCloudProperties;
//
//    /**
//     * 腾讯云呼叫中心数据推送回调，通话结束时触发此回调，会推送两种数据：一是cdr通话记录，二是录音数据文件，且这两种数据不保证推送时顺序。
//     * 参考文档：https://cloud.tencent.com/document/product/679/67257
//     * 参考文档：https://cloud.tencent.com/document/product/679/67258
//     *
//     * @param action 数据类型：cdr通话记录；record录音数据；
//     * @param params
//     * @return {@link String}
//     */
//    @PostMapping("/data-push/callback")
//    public CallBackResponse callback(@RequestParam("action") String action, @RequestBody Map<String, Object> params){
//        log.info("tccc callback, action={}, params={}", action, params);
//
//        // 鉴权
//        if (!auth(params)){
//            log.error("tccc callback auth, 非法请求, action={}, params={}", action, params);
//            return CallBackResponse.fail("You don't have permissions");
//        }
//
//        // cdr数据：保存通话记录，如果是呼入（患者回拨）为新增操作，如果是呼出（bd主动拨打患者）为更新操作。
//        if (Objects.equals(action, TcccActionEnum.CDR.getCode())) {
//            Boolean update = callDetailRecordService.saveOrUpdateCallDetailRecord(getCallDetailRecordFromParams(params));
//            if (Boolean.FALSE.equals(update)){
//                log.error("保存cdr失败, params={}", params);
//            }
//            return CallBackResponse.ok();
//        }
//
//        // 录音数据：保存录音数据
//        if (Objects.equals(action, TcccActionEnum.RECORD.getCode())) {
//            callDetailRecordAudioService.save(getCallDetailRecordAudioFromParams(params));
//            return CallBackResponse.ok();
//        }
//
//        log.error("错误的数据推送类型，action={}", action);
//        return CallBackResponse.fail("wrong action");
//    }
//
//
//    private boolean auth(Map<String, Object> params){
//        String sdkAppId = params.getOrDefault("SdkAppId", 0L).toString();
//        if (!Objects.equals(sdkAppId, tencentCloudProperties.getSdkAppId().toString())) {
//            log.error("tccc callback auth, 错误的SdkAppId, sdkAppId={}", params.get("SdkAppId"));
//            return false;
//        }
//        // todo 鉴权
//        return true;
//    }
//
//    private CallDetailRecord getCallDetailRecordFromParams(Map<String, Object> params){
//        // 获取回调中传入的业务信息，也就是cdr的主键id
//        String cdrId = params.getOrDefault("Uui", "").toString();
//        // 获取呼入和呼出信息
//        Integer direction = (Integer)params.getOrDefault("Direction", 0);
//        boolean isCallOut = Objects.equals(direction, TcccDirectionEnum.CALL_OUT.getValue());
//
//        /**
//         * 呼出时，也就是bd打患者电话，uui中有cdrId信息，根据此cdrId去更新cdr
//         * 呼入时，也就是患者回拨bd，uui中无cdrId，此时做insert操作，这种cdr数据没有业务信息（医生id、bd姓名等），目前只做保存，暂时也不对外展示
//         */
//        CallDetailRecord result = new CallDetailRecord();
//        if (isCallOut && StringUtils.isNotEmpty(cdrId)) {
//            result.setId(Long.valueOf(cdrId));
//        }else if(isCallOut && StringUtils.isEmpty(cdrId)){
//            log.error("更新cdr时，uui业务主键为空， params={}", params);
//            throw new BusinessException("更新cdr时，uui业务主键为null");
//        }
//        result.setCdrStatus(CdrStatusEnum.HAD_CALLBACK.getValue());
//        result.setTcccSessionId(params.getOrDefault("SessionId","").toString());
//        result.setTcccRecordId(params.getOrDefault("RecordId","").toString());
//        result.setTcccEndStatus(params.getOrDefault("EndStatusString","").toString());
//        result.setTcccDirection(direction);
//        result.setTcccStartTime(getTcccTime(Long.parseLong(params.getOrDefault("StartTimestamp","0").toString())));
//        result.setTcccRingTime(getTcccTime(Long.parseLong(params.getOrDefault("RingTimestamp","0").toString())));
//        result.setTcccAcceptTime(getTcccTime(Long.parseLong(params.getOrDefault("AcceptTimestamp","0").toString())));
//        result.setTcccEndTime(getTcccTime(Long.parseLong(params.getOrDefault("EndedTimestamp","0").toString())));
//        result.setTcccDuration((Integer) params.getOrDefault("Duration", 0));
//        result.setTcccCaller(params.getOrDefault("Caller","").toString());
//        result.setTcccCallee(params.getOrDefault("Callee","").toString());
//        result.setTcccHungUpside(params.getOrDefault("HungUpSide","").toString());
//        result.setChangedBy(1L);
//        return result;
//    }
//
//    /**
//     *
//     * @param second Unix 秒级时间戳
//     * @return
//     */
//    private Date getTcccTime(Long second){
//        return new Date(second * 1000);
//    }
//
//    private CallDetailRecordAudio getCallDetailRecordAudioFromParams(Map<String, Object> params){
//        CallDetailRecordAudio result = new CallDetailRecordAudio();
//        result.setTcccSessionId(params.getOrDefault("SessionId","").toString());
//        result.setTcccRecordId(params.getOrDefault("RecordId","").toString());
//        // 录音转存COS URL(开启录音转存功能才有这个字段CustomRecordURL）
//        result.setAudioUrl(params.getOrDefault("CustomRecordURL","").toString());
////        result.setAudioUrl(params.getOrDefault("RecordURL","").toString());
//        result.setEndPointUser(params.getOrDefault("EndpointUser","").toString());
//        result.setAudioCreateTime(getTcccTime(Long.parseLong(params.getOrDefault("Timestamp","0").toString())));
//        return result;
//    }
//
//    /**
//     * 关于回调接口返回值
//     * 返回格式需为 json 类型，格式参考接口文档。如果成功，ErrCode 字段需要置为0。否则 TCCC 会尝试重推数据，最大重试次数为3次。
//     */
//    @Data
//    @AllArgsConstructor
//    @NoArgsConstructor
//    static class CallBackResponse{
//
//        private String ErrMsg;
//
//        private Integer ErrCode;
//
//        public static CallBackResponse ok(){
//            return new CallBackResponse(null, 0);
//        }
//
//        public static CallBackResponse fail(String errMsg){
//            return new CallBackResponse(errMsg, -1);
//        }
//    }
}
