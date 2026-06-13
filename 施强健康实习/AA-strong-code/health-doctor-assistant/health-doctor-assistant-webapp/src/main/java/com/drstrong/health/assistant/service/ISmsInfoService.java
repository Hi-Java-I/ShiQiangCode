package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.SmsInfo;
import com.drstrong.health.assistant.model.request.*;
import com.drstrong.health.assistant.model.response.SmsInfoResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.sms.SmsInfoVO;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 短信信息service
 *
 * @Author ：leonis wu
 * @Date ： Created in 10:39 2024/10/10
 * @Description：短信信息service
 * @Modified By：
 */
public interface ISmsInfoService extends IService<SmsInfo> {
    PageResult<SmsInfoResponse> getSmsInfoPage(SmsInfoPageRequest request);

    void callBackSmsInfo(SmsInfoCallBackRequest request);

    List<SmsInfoResponse> getSmsInfo(SmsInfoRequest request);

    List<SmsInfoResponse> getSmsInfoApi(Long sendPersonId, Integer sendPersonRole, Long ucDoctorId, Long ucPatientId, LocalDateTime startTime, LocalDateTime endTime);

    void smsReach(String uniqueCode);

    List<SmsInfoResponse> listByIds(SmsInfoSimpleRequest request);

    List<SmsInfoResponse>  getSmsInfoByDp(Long sendPersonId, Long doctorId, Long patientId, Date startTime, Date endTime, String templateId);

    List<SmsInfoResponse> getBySendAndReceive(Long sendPersonId,Long receiveId);

    List<SmsInfoVO> getSmsByWorkOrderAndUcUserId(SmsInspectionRequest request);
}
