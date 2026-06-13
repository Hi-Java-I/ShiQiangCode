package com.drstrong.health.cure.service.appoint;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.im.AppointmentRegisterMessage;
import com.drstrong.health.common.request.DoctorHospitalMappingRequest;
import com.drstrong.health.common.request.cure.HospitalPatientMedicalRequest;
import com.drstrong.health.common.response.cure.HospitalMedicalRecordResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.doctor.CooperationHospitalVO;
import com.drstrong.health.common.vo.doctor.DoctorHospitalMappingVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.cure.constants.RedisConstant;
import com.drstrong.health.cure.constants.ReserveCommonConstant;
import com.drstrong.health.cure.dto.*;
import com.drstrong.health.cure.dto.appoint.DoctorApmSchedulReqDTO;
import com.drstrong.health.cure.dto.appoint.DoctorDepartmentSchedulReqDTO;
import com.drstrong.health.cure.dto.appoint.DoctorNumberSourceReqDTO;
import com.drstrong.health.cure.dto.appoint.DoctorSchedulReqDTO;
import com.drstrong.health.cure.entity.CureReserveDetail;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.CureServiceEnum;
import com.drstrong.health.cure.enums.LeTaoMessageLinkTypeEnum;
import com.drstrong.health.cure.enums.LetaoMessageTypeEnum;
import com.drstrong.health.cure.enums.ReserveStateEnum;
import com.drstrong.health.cure.plus.*;
import com.drstrong.health.cure.service.ICureReserveDetailOrderService;
import com.drstrong.health.cure.service.ICureReserveOrderService;
import com.drstrong.health.cure.service.handler.ImMessageHandler;
import com.drstrong.health.cure.util.BeanHelper;
import com.drstrong.health.cure.util.DateStrUtil;
import com.drstrong.health.cure.util.QrCodeImagUtil;
import com.drstrong.health.cure.vo.doctor.*;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.third.party.model.letao.request.MessageSendBatchRequest;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

/**
 * @author: wuheng
 * @decription:
 * @date: 2024/12/7 11:07
 */
@Slf4j
public abstract class AbApponitRegister {


    /**
     * 获取医生排班列表
     * @return
     */
    public abstract List<DoctorScheduleVO> queryDoctorScheduling(DoctorSchedulReqDTO doctorSchedulReqDTO, Long hospitalId);


    /**
     * 查询科室信息
     *
     * @param doctorApmSchedulReqDTO
     * @param hospitalId
     * @return
     */
    public abstract List<DoctorScheduleDetailVO> queryDoctorAmScheduling(DoctorApmSchedulReqDTO doctorApmSchedulReqDTO, Long hospitalId);

    /**
     * 获取医生门诊排班列表
     *
     * @param doctorDepartmentSchedulReqDTO
     * @param hospitalId
     * @return
     */
    public abstract List<DoctorDepartmentScheduleVO> queryDoctorDepartmentScheduling(DoctorDepartmentSchedulReqDTO doctorDepartmentSchedulReqDTO, Long hospitalId);

    /**
     * 查询号源
     *
     * @param doctorNumberSourceReqDTO
     * @param hospitalId
     * @return
     */
    public abstract List<DoctorNumberSourceVO> queryDoctorNumberSource(DoctorNumberSourceReqDTO doctorNumberSourceReqDTO, Long hospitalId);

    /**
     * 预约挂号
     * @param apointRegisterReqDTO
     * @return
     */
    public abstract AppointRegisterResultVO appointRegister(ApointRegisterReqDTO apointRegisterReqDTO);

    /**
     * 取消预约挂号
     * @param cancelApointRegisterReqDTO
     * @return
     */
    public abstract AppointRegisterResultVO cancelAppointRegister(CancelApointRegisterReqDTO cancelApointRegisterReqDTO, CureReserveOrder cureReserveOrder);

    /**
     * 查询预约状态
     * @param apointRegisterStatusReqDTO
     * @return
     */
    public abstract AppointRegisterStatusVO getAppointmentState(ApointRegisterStatusReqDTO apointRegisterStatusReqDTO);


    /**
     * 获取患者门诊病历
     * @param hospitalMedicalRecordRequest  患者入参
     * @return  者门诊病历
     */
    public abstract List<HospitalMedicalRecordResponse> queryPatientDisease(HospitalPatientMedicalRequest hospitalMedicalRecordRequest);

    /**
     * 公共方法-生成日志
     * @param role
     * @param userId
     * @param reserveSn
     * @param operation
     */
    public void generateApponitLogComm(Integer role, Long userId, String reserveSn,String operation) {
        ICureReserveDetailOrderService iCureReserveDetailOrderService = BeanHelper.getBean(ICureReserveDetailOrderService.class);
        iCureReserveDetailOrderService.generateApponitLog(role, userId, reserveSn, operation);
    }

    /**
     * 修改预约单状态
     * @param cureReserveOrder
     */
    public void changeCureState(CureReserveOrder cureReserveOrder) {
        cureReserveOrder.setUpdateBy(UserUtil.getUserId());
        cureReserveOrder.setUpdateAt(new Date());
        ICureReserveOrderService iCureReserveOrderService = BeanHelper.getBean(ICureReserveOrderService.class);
        iCureReserveOrderService.updateById(cureReserveOrder);
    }

    /**
     * 公共方法-发送IM卡片消息
     * @param apointRegisterReqDTO
     * @param cureReserveOrder
     */
    public void sendImCardComm(AppointImMsgReqDTO apointRegisterReqDTO, CureReserveOrder cureReserveOrder) {
        Integer role = UserUtil.getRole();
        UserTypeEnum userType = AccountTypeEnum.getUserTypeByAccountType(UserUtil.getRole());
        //构造卡片参数-发送消息
        ImMessageHandler imMessageHandler = BeanHelper.getBean(ImMessageHandler.class);
        imMessageHandler.sendMessageWithGroupId(userType, UserUtil.getUserId().toString(), getGroupId(apointRegisterReqDTO.getPatientUserId(), apointRegisterReqDTO.getUcDoctorId(), apointRegisterReqDTO.getGroupType()), MsgTypeEnum.APPOINT_REGISTER_CARD.getBusinessType(), getAppointmentRegisterMessage(cureReserveOrder));
    }

    /**
     * 公共方法-发送乐桃消息
     * @param cureReserveOrder 预约单主表信息
     * @param cureReserveDetail 预约单详情表信息
     */
    public void sendLeTaoNoticeMessage(CureReserveOrder cureReserveOrder, CureReserveDetail cureReserveDetail) {
        LeTaoMessageFeignPlus leTaoMessageFeignPlus = BeanHelper.getBean(LeTaoMessageFeignPlus.class);
        leTaoMessageFeignPlus.sendBatchLeTaoNotice(getLeTaoMessageRequest(cureReserveOrder, cureReserveDetail));
    }

    /**
     * 获取发送乐桃信息请求对象
     * @param cureReserveOrder 预约单主表信息
     * @param cureReserveDetail 预约单子表信息
     * @return LeTaoNoticeMessageRequest 发送乐桃消息请求对象
     */
    public MessageSendBatchRequest getLeTaoMessageRequest(CureReserveOrder cureReserveOrder, CureReserveDetail cureReserveDetail){
        MessageSendBatchRequest messageSendBatchRequest = new MessageSendBatchRequest();
        messageSendBatchRequest.setMsgBizCode(LetaoMessageTypeEnum.COMMON_MESSAGE.getValue());
        messageSendBatchRequest.setTitle("预约挂号");
        //发送的消息内容
        String messageContent = getMessageContent(cureReserveOrder, cureReserveDetail);
        messageSendBatchRequest.setContent(messageContent);
        //原生跳转地址
        messageSendBatchRequest.setLink(LeTaoMessageLinkTypeEnum.DEFAULT.getCode());
        //由于乐桃消息不能跨端跳转，此处和前端约定跳转地址不赋值。
        //messageSendBatchRequest.setLinkUrl(strLinkUrl);

        //获取绑定医生对应的Bd信息
        UserFeignPlus userFeignPlus = BeanHelper.getBean(UserFeignPlus.class);
        List<BsUserInfoVO> bsUserInfoVOList = userFeignPlus.getBdUserInfoByDoctorUcIds(Collections.singletonList(cureReserveOrder.getUcDoctorId()));
        AssertUtils.notTrue(CollectionUtil.isEmpty(bsUserInfoVOList),"医生绑定的Bd信息不存在");

        //对应BD用户在中台的用户信息
        Long centerUcUserId = getCenterUcUserId(bsUserInfoVOList.get(0));
        AssertUtils.notTrue(Objects.isNull(centerUcUserId),"调用远程接口获取不到中台用户");

        messageSendBatchRequest.setReceiverUserIds(Collections.singletonList(centerUcUserId));
        messageSendBatchRequest.setOperatorId(centerUcUserId);
        return messageSendBatchRequest;
    }

    /**
     * 获取中台对应的用户id
     * @param bsUserInfoVO 绑定的bd用户信息
     * @return Long 返回对应的中台用户id
     */
    private Long getCenterUcUserId(BsUserInfoVO bsUserInfoVO){
        LeTaoOrgCenterFeignPlus leTaoOrgCenterFeignPlus = BeanHelper.getBean(LeTaoOrgCenterFeignPlus.class);
        Map<String, Long> centerUserMap = leTaoOrgCenterFeignPlus.getCenterUserIdMap(Collections.singletonList(bsUserInfoVO.getErpId()));
        if (CollectionUtil.isEmpty(centerUserMap)){
            return null;
        }
        return centerUserMap.get(bsUserInfoVO.getErpId());
    }

    /**
     * 获取发送的消息内容
     * @param cureReserveOrder 预约单主表信息
     * @param cureReserveDetail 预约单详情信息
     * @return String 返回需要发送的消息内容
     */
    private String getMessageContent(CureReserveOrder cureReserveOrder, CureReserveDetail cureReserveDetail) {
        //发送消息的模板内容 xxx已成功预约xxx医生于[reserveDate][reserveDateType][reserveDateDetail]的[reserveNum]号就诊。请点击查看详情。;
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(cureReserveOrder.getPatientName());
        stringBuilder.append("已成功预约");
        stringBuilder.append(cureReserveOrder.getDoctorName());
        stringBuilder.append("医生于");
        stringBuilder.append(DateStrUtil.dateFormatter(cureReserveOrder.getReserveDate(), DateStrUtil.DAY_FORMAT));
        stringBuilder.append(ReserveCommonConstant.ONE_INEGER.equals(cureReserveOrder.getReserveDateDetail()) ? "上午" : "下午");
        stringBuilder.append(DateStrUtil.dateFormatter(cureReserveOrder.getReserveDate(), DateStrUtil.HOUR_MINUTE_FORMAT));
        stringBuilder.append("的");
        stringBuilder.append(cureReserveDetail.getReserveNum());
        stringBuilder.append("号就诊。请点击查看详情。");
        return stringBuilder.toString();
    }

    private AppointmentRegisterMessage getAppointmentRegisterMessage(CureReserveOrder cureReserveOrder) {
        AppointmentRegisterMessage  appointmentRegisterMessage = new AppointmentRegisterMessage();
        appointmentRegisterMessage.setDepartmentName(cureReserveOrder.getDepartment());
        String str = ReserveCommonConstant.ONE_INEGER.equals(cureReserveOrder.getReserveDateDetail()) ? "上午" : "下午";
        String desc = DateUtil.format(cureReserveOrder.getReserveDate(),"yyyy.MM.dd") + " "+ DateStrUtil.getWeek(DateUtil.format(cureReserveOrder.getReserveDate(), DatePattern.NORM_DATE_PATTERN)) + " " + str;
        appointmentRegisterMessage.setReserveDate(desc);
        appointmentRegisterMessage.setReserveId(cureReserveOrder.getId());
        appointmentRegisterMessage.setDoctorName(cureReserveOrder.getDoctorName());
        appointmentRegisterMessage.setHospitalName(cureReserveOrder.getHospitalName());
        return appointmentRegisterMessage;
    }

    private String getGroupId(Long patientUcUserId, Long doctorUcUserId, Integer groupType) {
        ImServicePlus imServicePlus = BeanHelper.getBean(ImServicePlus.class);
        PatientGroupChatIdDTO response = imServicePlus.getPatientGroupChatIdByGroupType(patientUcUserId, doctorUcUserId, groupType);
        ImGroupTypeEnum imGroupTypeEnum = ImGroupTypeEnum.getByValue(groupType);
        switch (imGroupTypeEnum) {
            case PATIENT_PRIVATE_GROUP:
                return response.getPrivateGroupId();
            case DOCTOR_PATIENT_GROUP:
                return response.getGroupId();
        }
        return null;
    }

    /**
     * 公共方法-生成预约挂号子表
     * @param apointDetailReqDTO
     * @param cureReserveOrder
     * @return
     */
    public CureReserveDetail generateCureDetailComm(ApointDetailReqDTO apointDetailReqDTO, CureReserveOrder cureReserveOrder) {
        CureReserveDetail cureReserveDetail = new CureReserveDetail();
        cureReserveDetail.setReserveId(cureReserveOrder.getId());
        cureReserveDetail.setReserveNum(apointDetailReqDTO.getRegistrationNumber());
        cureReserveDetail.setReserveAdress(apointDetailReqDTO.getVisitLocation());
        cureReserveDetail.setAccessCipher(apointDetailReqDTO.getAppointmentTicketNumber());
        cureReserveDetail.setSchedulingId(apointDetailReqDTO.getShiftScheduleId());
        //生成二维码并上传返回地址 && 设置医院患者PID
        generatePatientPid(cureReserveDetail, apointDetailReqDTO.getPatientPid(), apointDetailReqDTO.getImageWidth(), apointDetailReqDTO.getImageHeight());
        // 获取医院医生ID
        cureReserveDetail.setHospitalDoctorId(apointDetailReqDTO.getHospitalDoctorId());
        cureReserveDetail.setVisitTimeSlot(apointDetailReqDTO.getVisitTimeSlot());
        //获取并设置院区
        DoctorHospitalMappingRequest doctorRequest = new DoctorHospitalMappingRequest();
        doctorRequest.setDoctorId(String.valueOf(cureReserveOrder.getDoctorId()));
        doctorRequest.setHospitalId(cureReserveOrder.getHospitalId());
        DoctorFeignPlus doctorFeignPlus = BeanHelper.getBean(DoctorFeignPlus.class);
        List<DoctorHospitalMappingVO> doctorHospitalMappingVOS = doctorFeignPlus.queryDoctorHospitalMapping(doctorRequest);
        if (CollectionUtil.isNotEmpty(doctorHospitalMappingVOS) && Objects.nonNull(doctorHospitalMappingVOS.get(0))) {
            cureReserveDetail.setBranchHospital(doctorHospitalMappingVOS.get(0).getSubBranchName());
            cureReserveDetail.setBranchHospitalId(doctorHospitalMappingVOS.get(0).getSubBranchId());
        }
        cureReserveDetail.setCreatedAt(new Date());
        cureReserveDetail.setCreatedBy(UserUtil.getUserId());
        cureReserveDetail.setChangedAt(new Date());
        cureReserveDetail.setChangedBy(UserUtil.getUserId());
        cureReserveDetail.setDeleteFlag(YesNoEnum.NO.getValue());
        ICureReserveDetailOrderService iCureReserveDetailOrderService = BeanHelper.getBean(ICureReserveDetailOrderService.class);
        iCureReserveDetailOrderService.save(cureReserveDetail);
        return cureReserveDetail;
    }


    private void generatePatientPid(CureReserveDetail cureReserveDetail, String pid, Integer imageWidth, Integer imageHeight) {
        try {
            cureReserveDetail.setPidQrcodeUrl(generateQrCode(pid, imageWidth, imageHeight));
            cureReserveDetail.setHospitalPatientId(pid);
        } catch (Exception e) {
            log.error("获取PID接口异常");
        }
    }

    private String generateQrCode(String patientId, Integer imageWidth, Integer imageHeight) {
        if (StringUtils.isEmpty(patientId)) {
            return null;
        }
        try {
            MultipartFile multipartFile = QrCodeImagUtil.generateQRCode(patientId, imageWidth, imageHeight, patientId + StrUtil.DASHED +UUID.randomUUID().toString());
            FileFeignPlus fileFeignPlus = BeanHelper.getBean(FileFeignPlus.class);
            List<String> fileUrl = fileFeignPlus.uploadWithFiles("qrCode", 8, new MultipartFile[]{multipartFile});
            return fileUrl.get(0);
        } catch (Exception e) {
            log.error("生成二维码异常：{}", JSON.toJSONString(e));
        }
        return null;
    }

    /**
     * 公共方法-生成预约单
     *
     * @param apointSaveReqDTO
     * @param patientVO
     * @param doctorInfo
     * @param hospitalId
     * @param commonVO
     * @return
     */
    public CureReserveOrder generateCureReserveOrderComm(ApointSaveReqDTO apointSaveReqDTO, PatientVO patientVO, DoctorVO doctorInfo, Long hospitalId, String hospitalName, PatientProfileCommonVO commonVO) {
        CureReserveOrder cureReserveOrder = new CureReserveOrder();
        RedisTemplate redisTemplate = BeanHelper.getBean(StringRedisTemplate.class);
        Long sequence = redisTemplate.opsForValue().increment(RedisConstant.APPOINT_REGISTER_RESERVE_PREFIX, ReserveCommonConstant.ONE_LONG);
        log.info("获取自增数成功：{}", sequence);
        //生成订单号并赋值
        cureReserveOrder.setReserveSn(CureReserveOrder.newReserveSn(sequence, CureServiceEnum.APPOINT_REGISTER_REGISTRATION.getBusinessCode()));
        cureReserveOrder.setPatientId(patientVO.getId());
        cureReserveOrder.setUcPatientId(patientVO.getUcUserId());
        cureReserveOrder.setPatientName(patientVO.getName());
        cureReserveOrder.setIdCard(patientVO.getCard());
        cureReserveOrder.setGender(patientVO.getGender());
        cureReserveOrder.setAge(patientVO.getAge());
        cureReserveOrder.setMobile(patientVO.getPhone());
        cureReserveOrder.setReserveType(CureServiceEnum.APPOINT_REGISTER_REGISTRATION.getBusinessCode());
        cureReserveOrder.setReserveState(ReserveStateEnum.APPOINTMENT_SUCCESSFUL.getValue());
        cureReserveOrder.setRevisitType(CureReserveConstant.REVISIT_TYPE_OFFLINE);
        cureReserveOrder.setReserveDateDetail(Integer.valueOf(apointSaveReqDTO.getAmPmId()).equals(ReserveCommonConstant.ZERO_INTEGER) ? ReserveCommonConstant.ONE_INEGER : Integer.valueOf(apointSaveReqDTO.getAmPmId()).equals(ReserveCommonConstant.ONE_INEGER) ? ReserveCommonConstant.TWO_INEGER : ReserveCommonConstant.ZERO_INTEGER);
        cureReserveOrder.setReserveDate(apointSaveReqDTO.getReserveDate());
//        cureReserveOrder.setHospitalId(Long.valueOf(doctorInfo.getHospitalId()));
        cureReserveOrder.setHospitalId(hospitalId);
        DoctorFeignPlus doctorFeignPlus = BeanHelper.getBean(DoctorFeignPlus.class);
//        cureReserveOrder.setHospitalName(getHospitalName(doctorInfo,doctorFeignPlus));
        cureReserveOrder.setHospitalName(hospitalName);
        cureReserveOrder.setDepartment(apointSaveReqDTO.getDepartmentName());
        cureReserveOrder.setDoctorId(doctorInfo.getId());
        cureReserveOrder.setUcDoctorId(doctorInfo.getUcUserId());
        cureReserveOrder.setDoctorName(doctorInfo.getName());
        cureReserveOrder.setAcademicTitle(doctorInfo.getAcademicTitle());
        cureReserveOrder.setCreatedAt(new Date());
        cureReserveOrder.setUpdateAt(new Date());
        cureReserveOrder.setCreatedBy(UserUtil.getUserId());
        cureReserveOrder.setUpdateBy(UserUtil.getUserId());
        cureReserveOrder.setIsDeleted(YesNoEnum.NO.getValue());
        cureReserveOrder.setCreatedAccountType(UserUtil.getRole());
        //合作医院科室信息
        CooperationHospitalVO cooperationHospitalVO = doctorFeignPlus.queryCooperationHospitalDepartment(cureReserveOrder.getHospitalId(), cureReserveOrder.getDoctorId());
        if (Objects.nonNull(cooperationHospitalVO)) {
            cureReserveOrder.setPartnerHospitalDepartmentId(cooperationHospitalVO.getDepartmentId());
            cureReserveOrder.setPartnerHospitalDepartmentName(cooperationHospitalVO.getDepartmentName());
        }
        ICureReserveOrderService iCureReserveOrderService = BeanHelper.getBean(ICureReserveOrderService.class);
        cureReserveOrder.setPatientProfileId(commonVO.getPatientProfileId());
        iCureReserveOrderService.save(cureReserveOrder);
        return cureReserveOrder;
    }

    private String getHospitalName(DoctorVO doctorInfo, DoctorFeignPlus doctorFeignPlus) {
        if (StringUtils.isNotBlank(doctorInfo.getHospitalName())) {
            return doctorInfo.getHospitalName();
        }
        return doctorFeignPlus.getHospitalNameById(Long.valueOf(doctorInfo.getHospitalId()));
    }
}
