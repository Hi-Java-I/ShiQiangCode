package com.drstrong.health.assistant.feign.pro;

import brave.internal.collect.Lists;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.eventtrace.enums.ErrorCodeEnum;
import com.drstrong.health.message.model.request.TcccTimeRequest;
import com.drstrong.health.message.remote.api.tccc.TcccRecordApi;
import com.drstrong.health.message.tccc.response.CdrVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2024/11/25 11:40
 * @ClassName: PhoneCallFeignPlus
 * @Description : 虚拟电话Feign
 */
@Component
@Slf4j
public class PhoneCallFeignPlus {

    @Resource
    private TcccRecordApi tcccRecordApi;

    @Resource
    private UserFeignPlus userFeignPlus;

    public List<CdrVO> getPhoneCallRecord(Long doctorUserId, Long patientUserId, Long bdUserId, Boolean bdFlag, Long callUser, Integer callUserRole, LocalDateTime beginTime, LocalDateTime endTime) {
        try{
            Long newBdUserId;
            log.info("查询虚拟电话，ucDoctorId:{},ucPatientId:{},bdUserId:{},sendUser:{},beginTimeStamp:{},endTimeStamp:{}", doctorUserId, patientUserId, bdUserId, callUser, beginTime, endTime);
            TcccTimeRequest tcccTimeRequest = TcccTimeRequest.builder().ucUserFirst(callUser).timeFrom(beginTime).timeTo(endTime).build();
            //呼出记录
            List<CdrVO> callerPhoneRecord = tcccRecordApi.findListByUcCallerIdAndUcCalleeIdOneWay(tcccTimeRequest);
            //呼入记录
            tcccTimeRequest = TcccTimeRequest.builder().ucUserSecond(callUser).timeFrom(beginTime).timeTo(endTime).build();
            List<CdrVO> calledPhoneRecord = tcccRecordApi.findListByUcCallerIdAndUcCalleeIdOneWay(tcccTimeRequest);
            List<CdrVO> phoneRecord = Lists.concat(callerPhoneRecord, calledPhoneRecord).stream().distinct().collect(Collectors.toList());
            //过滤出有效的通话记录
            if (bdFlag) {
                newBdUserId = userFeignPlus.getBdUcUserIdByDoctorId(doctorUserId);
            } else {
                newBdUserId = bdUserId;
            }
            phoneRecord = phoneRecord.stream()
                    .filter(cdrVO -> cdrVO.getCalleeUcUserId().equals(doctorUserId)
                            || cdrVO.getCalleeUcUserId().equals(patientUserId)
                            || cdrVO.getCalleeUcUserId().equals(newBdUserId))
                    .filter(cdrVO -> Objects.equals(0, cdrVO.getServiceFlag())) // 被动服务
                    .filter(cdrVO -> Objects.equals(callUserRole, cdrVO.getCallerType()))  // 当前操作人Role
                    .collect(Collectors.toList());
            log.info("查询虚拟电话记录成功, phoneRecord:{}", JSON.toJSONString(phoneRecord));
            return phoneRecord;
        }catch (Exception e){
            log.error("查询虚假电话记录失败,error:{}", e.getMessage() );
            throw new BusinessException(ErrorCodeEnum.REMOTE_API_ERROR.getCode(), ErrorCodeEnum.REMOTE_API_ERROR.getName());
        }
    }
}
