package com.naiterui.ehp.bs.doctor.controller.inner;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.naiterui.ehp.bp.bo.recommend.param.RecomBuyNotifyParamBO;
import com.naiterui.ehp.bp.bo.serve.NoticeBO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IDoctorCertificateVoucherService;
import com.naiterui.ehp.bs.doctor.service.notify.INoticeNewService;
import com.naiterui.ehp.bs.doctor.service.notify.INotifyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 内部服务触发医生通知（push、系统通知（原账户动态）、短信）
 *
 * @author Amber
 * @since 1.0.0
 */
@RestController
@RequestMapping("/inner/notify")
@Api(value = "内部服务触发医生通知", description = "内部服务触发医生通知")
public class InnerNotifyController {
    private static final Logger LOGGER = LoggerFactory.getLogger(InnerNotifyController.class);
    @Autowired
    private INotifyService notifyService;
    @Autowired
    private IDoctorCertificateVoucherService doctorCertificateVoucherService;
    @Autowired
    private INoticeNewService noticeNewService;

    /**
     * 医生认证状态变更通知</p>
     * 以push、系统通知形式通知用户
     * InnerNotifyController.sendAuthNotify()
     *
     * @param doctorId
     * @param authStatus
     * @param failReason
     *
     * @return
     *
     * @throws BusinessException
     * @Author Amber
     * @Date 2017年8月10日
     * @since 1.0.0
     */
    @RequestMapping("/auth")
    public ResponseVO<Void> sendAuthNotify(Long doctorId, Integer authStatus, String failReason) throws BusinessException {
        LOGGER.info("医生认证状态变更通知，医生id {},最新状态:{},失败原因{}", doctorId, authStatus, failReason);
        if (null == doctorId || null == authStatus || Doctor.AUTH_STATUS_REJECTED == authStatus && StringUtils.isBlank(failReason)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        if (Doctor.AUTH_STATUS_REJECTED == authStatus || Doctor.AUTH_STATUS_SUCCESS == authStatus) {
            // 认证通过、不通过之外的状态变更不支持
            notifyService.notifyAuthStatusChange(doctorId, authStatus, failReason);
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    /**
     * 发送购药通知 全购、取消没有有push消息，少购既有push消息也有系统通知
     *
     * @param paramBO
     *
     * @Author heichou
     * @Date 2018年10月18日
     * @since 3.4.0
     * InnerNotifyController.sendBuyNotify()
     */
    @ApiOperation(value = "发送患者购药通知", notes = "发送患者购药通知", httpMethod = "POST")
    @RequestMapping("/recom/buy")
    public ResponseVO<Void> sendBuyNotify(@RequestBody RecomBuyNotifyParamBO paramBO) throws BusinessException {
        try {
            LOGGER.info("患者购药通知，paramBO：{}", JacksonMapper.toJson(paramBO));
        } catch (JsonProcessingException e) {
            LOGGER.info("患者购药通知，不支持的消息类型");
        }
        if (null == paramBO || null == paramBO.getRecomInfoList()) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        notifyService.notifyRecomBuy(paramBO.getRecomInfoList());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    /**
     * 9点给医生发用药通知
     * InnerNotifyController.sendMedicationRemindNotify()
     *
     * @return
     *
     * @throws BusinessException
     * @Author YongYang
     * @Date 2018年3月27日
     * @since 1.0.0
     */
    @RequestMapping("/send/medication/remind")
    public ResponseVO<Void> sendMedicationRemindNotify(Long startTime, Long endTime) throws BusinessException {
        String currentDateStr = DateUtil.getCurrentFormatDateTime();
        String beginTimeStr = DateUtil.parseDateToString(DateUtil.parseStrToDate(currentDateStr), DateUtil.DATE_TIME_FORMAT);
        Date currentDate = DateUtil.parseStrToDateTime(beginTimeStr);
        if (startTime == null) {
            startTime = currentDate.getTime();
        }
        if (endTime == null) {
            endTime = DateUtil.addSeconds(DateUtil.addDays(currentDate, 1), -1).getTime();
        }
        if (startTime > endTime) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        LOGGER.info("InnerNotifyController sendMedicationRemindNotify startTime:{} endTime：{}", startTime, endTime);
        notifyService.sendMedicationRemindNotify(startTime, endTime);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 发送复诊提醒 应用内通知
     *
     * @param doctorId
     * @param doctorName
     * @param patientName
     *
     * @return
     */
    @RequestMapping("referralNotice/send")
    public ResponseVO<Void> sendReferralNotice(Long doctorId, Long patientId, String doctorName, String patientName) {
        LOGGER.info("发送复诊提醒 应用内通知,doctorId:{},doctorName:{},patientName:{}", doctorId, doctorName, patientName);
        try {
            notifyService.sendReferralNotice(doctorId, patientId, doctorName, patientName);
        } catch (BusinessException e) {
            return PublicService.returnResponseVO(ExceptionCodes.SEND_REFFERALNOTICE_ERROR);
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    @ApiOperation(value = "发送系统通知", notes = "发送系统通知", httpMethod = "POST")
    @ApiImplicitParam(name = "noticeBO", value = "发送消息BO", required = true, dataType = "NoticeBO")
    @PostMapping(value = "/send")
    public ResponseVO<Void> send(@RequestBody NoticeBO noticeBO) throws BusinessException {
        LOGGER.info("InnerNoticeController send NoticeBO:", noticeBO);
        notifyService.send(noticeBO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ApiOperation(value = "发送医生系统通知", notes = "发送系统通知", httpMethod = "POST")
    @PostMapping(value = "/doctor/system/send")
    public Result<Void> sendDoctorNotice(@RequestBody NoticePushMqRequest noticePushMqRequest) {
        LOGGER.info("InnerNoticeController send noticePushMqRequest:", noticePushMqRequest);
        noticeNewService.sendDoctorNotice(noticePushMqRequest);
        return Result.success();
    }

    @ApiOperation(value = "批量发送医生系统通知", notes = "发送系统通知", httpMethod = "POST")
    @PostMapping(value = "/doctor/system/batchSend")
    public Result<Void> batchSendDoctorNotice(@RequestBody List<NoticePushMqRequest> noticePushMqRequest) {
        if (CollUtil.isNotEmpty(noticePushMqRequest)) {
            noticePushMqRequest.forEach(x -> noticeNewService.sendDoctorNotice(x));
        }
        return Result.success();
    }

    @ApiOperation(value = "发送医生系统通知(对接中台)", notes = "发送系统通知", httpMethod = "POST")
    @PostMapping(value = "/doctor/system/send/to/middleGround")
    public Result<Long> sendDoctorNoticeToMiddleGround(@RequestBody NoticePushMqRequest noticePushMqRequest) {
        LOGGER.info("InnerNoticeController middleGround send noticePushMqRequest:", noticePushMqRequest);
        return Result.success(noticeNewService.sendDoctorNoticeToMiddleGround(noticePushMqRequest));
    }
}
