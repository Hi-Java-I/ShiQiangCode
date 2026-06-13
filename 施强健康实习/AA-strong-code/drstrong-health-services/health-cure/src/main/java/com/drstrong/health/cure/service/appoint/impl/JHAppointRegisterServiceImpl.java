package com.drstrong.health.cure.service.appoint.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.dto.cure.HospitalPatientInfoDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.HospitalCardTypeEnum;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.request.DoctorHospitalMappingRequest;
import com.drstrong.health.common.request.cure.*;
import com.drstrong.health.common.response.cure.*;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.doctor.DoctorHospitalMappingVO;
import com.drstrong.health.common.vo.doctor.DoctorHospitalNumberSourceVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.cure.constants.HealthLogConstant;
import com.drstrong.health.cure.constants.ReserveCommonConstant;
import com.drstrong.health.cure.dto.*;
import com.drstrong.health.cure.dto.appoint.DoctorApmSchedulReqDTO;
import com.drstrong.health.cure.dto.appoint.DoctorDepartmentSchedulReqDTO;
import com.drstrong.health.cure.dto.appoint.DoctorNumberSourceReqDTO;
import com.drstrong.health.cure.dto.appoint.DoctorSchedulReqDTO;
import com.drstrong.health.cure.entity.CureReserveDetail;
import com.drstrong.health.cure.entity.DrHospitalEntity;
import com.drstrong.health.cure.entity.mongo.HealthLog;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.AppointRegisterLogTypeEnum;
import com.drstrong.health.cure.enums.IsOpenFlagEnum;
import com.drstrong.health.cure.enums.ReserveStateEnum;
import com.drstrong.health.cure.feign.pro.UserFeignPro;
import com.drstrong.health.cure.mapper.DrHospitalMapper;
import com.drstrong.health.cure.plus.DoctorFeignPlus;
import com.drstrong.health.cure.plus.LeTaoMessageFeignPlus;
import com.drstrong.health.cure.plus.OpenPlatforFeignPlus;
import com.drstrong.health.cure.plus.PatientFeignPlus;
import com.drstrong.health.cure.service.ICureReserveDetailOrderService;
import com.drstrong.health.cure.service.appoint.AbApponitRegister;
import com.drstrong.health.cure.service.handler.PatientProfileHandler;
import com.drstrong.health.cure.util.DateStrUtil;
import com.drstrong.health.cure.vo.doctor.*;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.utils.biz.IdcardUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author: wuheng
 * @decription:
 * @date: 2024/12/7 11:08
 */

@Slf4j
@Service(value = "JH")
public class JHAppointRegisterServiceImpl extends AbApponitRegister {

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Autowired
    RedisTemplate<String, String> redisTemplate;

    @Resource
    private OpenPlatforFeignPlus openPlatforFeignPlus;

    @Resource
    private ICureReserveDetailOrderService iCureReserveDetailOrderService;

    @Resource
    private LeTaoMessageFeignPlus leTaoMessageFeignPlus;

    @Autowired
    private DrHospitalMapper drHospitalMapper;

    @Resource
    private UserFeignPro userFeignPro;

    @Value("${source.interval.day:13}")
    private Integer sourceIntervalDay;

    @Value("${image.height:300}")
    private Integer imageHeight;

    @Value("${image.width:300}")
    private Integer imageWidth;

    @Value("${appoint.register.group:2}")
    private Integer groupType;
    @Autowired
    private PatientProfileHandler patientProfileHandler;

    @Override
    public List<DoctorScheduleVO> queryDoctorScheduling(DoctorSchedulReqDTO doctorSchedulReqDTO, Long hospitalId) {
        //查询未来13天排班信息，从明天开始
        String tomorrow = LocalDate.now().plusDays(ReserveCommonConstant.ONE_INEGER).format(DateTimeFormatter.ofPattern(DatePattern.NORM_DATE_PATTERN));
        String thirdTenDay = LocalDate.now().plusDays(ReserveCommonConstant.ONE_INEGER + sourceIntervalDay).format(DateTimeFormatter.ofPattern(DatePattern.NORM_DATE_PATTERN));
        List<HospitalClinicScheduleResponse> hospitalClinicScheduleResults = getHospitalClinicScheduleResults(doctorSchedulReqDTO.getUcDoctorId(), doctorSchedulReqDTO.getDoctorId(), tomorrow, thirdTenDay, ReserveCommonConstant.TWO_INEGER.toString(), hospitalId);
        //数据转换
        return dealData(hospitalClinicScheduleResults);
    }

    @Override
    public List<DoctorScheduleDetailVO> queryDoctorAmScheduling(DoctorApmSchedulReqDTO doctorApmSchedulReqDTO, Long hospitalId) {
        //查询排班信息
        List<HospitalClinicScheduleResponse> hospitalClinicScheduleResults = getHospitalClinicScheduleResults(doctorApmSchedulReqDTO.getUcDoctorId(), doctorApmSchedulReqDTO.getDoctorId(),
                doctorApmSchedulReqDTO.getDate(), doctorApmSchedulReqDTO.getDate(), doctorApmSchedulReqDTO.getType(), hospitalId);
        if (CollectionUtil.isEmpty(hospitalClinicScheduleResults)) {
            return null;
        }
        List<DoctorScheduleDetailVO> doctorScheduleDetailVOS = BeanUtil.copyToList(hospitalClinicScheduleResults, DoctorScheduleDetailVO.class);
        return doctorScheduleDetailVOS.stream()
                .filter(schedule -> IsOpenFlagEnum.OPEN.getValue().equals(schedule.getIsOpen()))
                .filter(schedule ->  Integer.parseInt(schedule.getScheduleCount()) - Integer.parseInt(schedule.getRegisteredCount()) > 0)
                .collect(Collectors.toList());
    }

    @Override
    public List<DoctorDepartmentScheduleVO> queryDoctorDepartmentScheduling(DoctorDepartmentSchedulReqDTO doctorDepartmentSchedulReqDTO, Long hospitalId) {
        //院区科室医生过滤
        Long doctorId = getDoctorId(doctorDepartmentSchedulReqDTO.getBranchHospitalId(), doctorDepartmentSchedulReqDTO.getDepartmentId(), doctorDepartmentSchedulReqDTO.getDoctorId());
        if (Objects.isNull(doctorId)) {
            return new ArrayList<>();
        }
        //查询未来13天排班信息，从明天开始
        String tomorrow = LocalDate.now().plusDays(ReserveCommonConstant.ONE_INEGER).format(DateTimeFormatter.ofPattern(DatePattern.NORM_DATE_PATTERN));
        String thirdTenDay = LocalDate.now().plusDays(ReserveCommonConstant.ONE_INEGER + sourceIntervalDay).format(DateTimeFormatter.ofPattern(DatePattern.NORM_DATE_PATTERN));
        List<HospitalClinicScheduleResponse> hospitalClinicScheduleResults = getHospitalClinicScheduleResults(null,doctorId, tomorrow, thirdTenDay, ReserveCommonConstant.TWO_INEGER.toString(), hospitalId);
        return dealScheduleData(hospitalClinicScheduleResults);
    }

    @Override
    public List<DoctorNumberSourceVO> queryDoctorNumberSource(DoctorNumberSourceReqDTO doctorNumberSourceReqDTO, Long hospitalId) {
        //查询号源信息
        List<HospitalNumberSourceResponse> hospitalNumberSourceResults = getHospitalNumberSourceResults(doctorNumberSourceReqDTO, hospitalId);
        return BeanUtil.copyToList(hospitalNumberSourceResults,DoctorNumberSourceVO.class);
    }

    @Override
    public AppointRegisterResultVO appointRegister(ApointRegisterReqDTO apointRegisterReqDTO) {
        //查询患者信息
        PatientVO patientVO = getPatientVO(apointRegisterReqDTO);
        //获取医生信息
        DoctorVO doctorInfo = userFeignPro.queryDoctorByIdOrUcUserId(apointRegisterReqDTO.getDoctorId(), apointRegisterReqDTO.getUcDoctorId());
        AssertUtils.notTrue(Objects.isNull(doctorInfo),"医生不存在");
        //处理预约挂号
        return dealAppointRegisterResult(apointRegisterReqDTO, patientVO, doctorInfo);
    }

    @Override
    public AppointRegisterResultVO cancelAppointRegister(CancelApointRegisterReqDTO cancelApointRegisterReqDTO, CureReserveOrder cureReserveOrder) {
        //获取预约挂号明细
        CureReserveDetail cureDetail = iCureReserveDetailOrderService.getCureDetailByReserveId(cureReserveOrder.getId());
        AssertUtils.notTrue(Objects.isNull(cureDetail) || StringUtils.isEmpty(cureDetail.getAccessCipher()),"预约挂号信息不存在");
        //查询患者信息
        PatientVO patientVO = getPatientVO(cureReserveOrder, cancelApointRegisterReqDTO);
        //处理取消预约挂号
        return dealCancelApponitRegister(cureReserveOrder, cureDetail, patientVO, cancelApointRegisterReqDTO);
    }

    @Override
    public AppointRegisterStatusVO getAppointmentState(ApointRegisterStatusReqDTO apointRegisterStatusReqDTO) {
        //取开放平台查询his,预约单的终态
        HospitalAppointmentInfoResult appointmentState = openPlatforFeignPlus.getAppointmentState(getHospitalAppointmentInfoRequest(apointRegisterStatusReqDTO));
        //返回结果为空、result为空、code不为0、状态为空的都结束
        if (Objects.isNull(appointmentState)
                || Objects.isNull(appointmentState.getResult())
                || !ReserveCommonConstant.ZERO_INTEGER.equals(appointmentState.getResult().getCode())
                || StringUtils.isEmpty(appointmentState.getAppointmentState())) {
            //更新预约单修改时间
            return null;
        }
        AppointRegisterStatusVO appointRegisterStatusVO = new AppointRegisterStatusVO();
        BeanUtils.copyProperties(appointmentState, appointRegisterStatusVO);
        return appointRegisterStatusVO;
    }

    @Override
    public List<HospitalMedicalRecordResponse> queryPatientDisease(HospitalPatientMedicalRequest hospitalPatientMedicalRequest) {
        if (checkParam(hospitalPatientMedicalRequest)) {
            return Lists.newArrayList();
        }
        // 获取head
        HospitalHandlerRequest head = iCureReserveDetailOrderService.getHeadByHospitalBranchId(hospitalPatientMedicalRequest.getSubBranchId());
        // 查患者pid
        HospitalPatientInfoDTO patientInfo = getHospitalPatientInfoDTO(hospitalPatientMedicalRequest, head);
        if (Objects.isNull(patientInfo) || StringUtils.isEmpty(patientInfo.getPid())) {
            return Lists.newArrayList();
        }
        // 查患者门诊病历
        return getHospitalMedicalRecordResponses(hospitalPatientMedicalRequest, head, patientInfo.getPid());
    }

    private boolean checkParam(HospitalPatientMedicalRequest hospitalPatientMedicalRequest) {
        return Objects.isNull(hospitalPatientMedicalRequest.getHospitalId())
                || StringUtils.isEmpty(hospitalPatientMedicalRequest.getCardType())
                || StringUtils.isEmpty(hospitalPatientMedicalRequest.getCardNumber())
                || StringUtils.isEmpty(hospitalPatientMedicalRequest.getConsultStartDate())
                || StringUtils.isEmpty(hospitalPatientMedicalRequest.getConsultEndDate())
                || StringUtils.isEmpty(hospitalPatientMedicalRequest.getSubBranchId());
    }

    private List<HospitalMedicalRecordResponse> getHospitalMedicalRecordResponses(HospitalPatientMedicalRequest hospitalPatientMedicalRequest, HospitalHandlerRequest head, String pid) {
        HospitalMedicalRecordRequest hospitalMedicalRecordRequest = new HospitalMedicalRecordRequest();
        hospitalMedicalRecordRequest.setHead(head);
        hospitalMedicalRecordRequest.setPid(pid);
        hospitalMedicalRecordRequest.setConsultStartDate(hospitalPatientMedicalRequest.getConsultStartDate());
        hospitalMedicalRecordRequest.setConsultEndDate(hospitalPatientMedicalRequest.getConsultEndDate());
        return openPlatforFeignPlus.getOfficeMedicalRecord(hospitalMedicalRecordRequest);
    }

    private HospitalPatientInfoDTO getHospitalPatientInfoDTO(HospitalPatientMedicalRequest hospitalPatientMedicalRequest, HospitalHandlerRequest head) {
        // 患者在his中不存在时，返回null
        try {
            HospitalPatientInfoRequest hospitalPatientInfoRequest = new HospitalPatientInfoRequest();
            hospitalPatientInfoRequest.setHead(head);
            hospitalPatientInfoRequest.setCardNumber(hospitalPatientMedicalRequest.getCardNumber());
            hospitalPatientInfoRequest.setCardType(hospitalPatientMedicalRequest.getCardType());
            return openPlatforFeignPlus.getPatientInfo(hospitalPatientInfoRequest);
        } catch (Exception e) {
            log.error("查询患者信息错误", e);
        }
        return null;
    }

    private HospitalAppointmentInfoRequest getHospitalAppointmentInfoRequest(ApointRegisterStatusReqDTO apointRegisterStatusReqDTO) {
        HospitalAppointmentInfoRequest hospitalAppointmentInfoRequest = new HospitalAppointmentInfoRequest();
        hospitalAppointmentInfoRequest.setPatientIdCard(apointRegisterStatusReqDTO.getPatientIdCard());
        hospitalAppointmentInfoRequest.setRegistrationNumber(apointRegisterStatusReqDTO.getRegistrationNumber());
        hospitalAppointmentInfoRequest.setShiftScheduleId(apointRegisterStatusReqDTO.getShiftScheduleId());
        hospitalAppointmentInfoRequest.setHead(getHead(apointRegisterStatusReqDTO.getUcDoctorId(), apointRegisterStatusReqDTO.getDoctorId(), null));
        return hospitalAppointmentInfoRequest;
    }

    private List<DoctorDepartmentScheduleVO> dealScheduleData(List<HospitalClinicScheduleResponse> hospitalClinicScheduleResults) {
        if (CollectionUtil.isEmpty(hospitalClinicScheduleResults)) {
            return null;
        }
        //根据部门分组
        Map<String, List<HospitalClinicScheduleResponse>> resposeMap = hospitalClinicScheduleResults.stream().collect(Collectors.groupingBy(x -> x.getDepartmentId() + StrUtil.DASHED + x.getDepartmentName()));
        List<DoctorDepartmentScheduleVO>  doctorDepartmentScheduleVOS = new ArrayList<>();
        for (String departmentStr : resposeMap.keySet() ) {
            DoctorDepartmentScheduleVO doctorDepartmentScheduleVO = new DoctorDepartmentScheduleVO();
            doctorDepartmentScheduleVO.setDepartmentId(departmentStr.split(StrUtil.DASHED)[0]);
            doctorDepartmentScheduleVO.setDepartmentName(departmentStr.split(StrUtil.DASHED)[1]);
            //在部门分组基础上-根据排班日期分组
            List<HospitalClinicScheduleResponse> hospitalClinicScheduleResponses = resposeMap.get(departmentStr);
            doctorDepartmentScheduleVO.setAmRegistrationFee(Objects.nonNull(hospitalClinicScheduleResponses.get(0)) ? hospitalClinicScheduleResponses.get(0).getRegistrationFee() : "");
            Map<String, List<HospitalClinicScheduleResponse>> dateMap = hospitalClinicScheduleResponses.stream().collect(Collectors.groupingBy(HospitalClinicScheduleResponse::getShiftScheduleDate));
            //初始化日期
            List<String> rangeDateStr = DateStrUtil.getRangeDateStr(LocalDate.now().plusDays(ReserveCommonConstant.ONE_INEGER), sourceIntervalDay);
            //组装排班明细
            doctorDepartmentScheduleVO.setDoctorScheduleVOList(getDoctorScheduleVOS(dateMap, rangeDateStr));
            doctorDepartmentScheduleVOS.add(doctorDepartmentScheduleVO);
        }
        return doctorDepartmentScheduleVOS;
    }

    private List<DoctorScheduleWeekVO> getDoctorScheduleVOS(Map<String, List<HospitalClinicScheduleResponse>> dateMap, List<String> rangeDateStr) {
        List<DoctorScheduleWeekVO> doctorScheduleVOList = new ArrayList<>();
        for (String dateStr : rangeDateStr) {
            DoctorScheduleWeekVO doctorScheduleWeekVO = new DoctorScheduleWeekVO();
            //设置日期
            doctorScheduleWeekVO.setShiftScheduleDate(dateStr);
            doctorScheduleWeekVO.setWeek(DateStrUtil.getWeek(dateStr));
            //组装日期排班明细
            List<HospitalClinicScheduleResponse> hospitalClinicScheduleResponseList = dateMap.get(dateStr);
            doctorScheduleWeekVO.setDoctorScheduleDayVO(getDoctorScheduleDayVO(hospitalClinicScheduleResponseList));
            doctorScheduleVOList.add(doctorScheduleWeekVO);
        }
        return doctorScheduleVOList;
    }

    private DoctorScheduleDayVO getDoctorScheduleDayVO(List<HospitalClinicScheduleResponse> hospitalClinicScheduleResponseList) {
        if (CollectionUtil.isEmpty(hospitalClinicScheduleResponseList)) {
            return null;
        }
        DoctorScheduleDayVO doctorScheduleDayVO = new DoctorScheduleDayVO();
        hospitalClinicScheduleResponseList.forEach(response -> {
            if (ReserveCommonConstant.ZERO_INTEGER.toString().equals(response.getAmPmId())) {
                doctorScheduleDayVO.setAmShiftScheduleId(response.getShiftScheduleId());
                doctorScheduleDayVO.setAmIsOpen(response.getIsOpen());
                doctorScheduleDayVO.setAmRegistrationFee(response.getRegistrationFee());
                doctorScheduleDayVO.setAmAmPmId(response.getAmPmId());
                doctorScheduleDayVO.setAmSurplusCount(getAmSurplusCount(response));
            }
            if (ReserveCommonConstant.ONE_INEGER.toString().equals(response.getAmPmId())) {
                doctorScheduleDayVO.setPmShiftScheduleId(response.getShiftScheduleId());
                doctorScheduleDayVO.setPmIsOpen(response.getIsOpen());
                doctorScheduleDayVO.setPmRegistrationFee(response.getRegistrationFee());
                doctorScheduleDayVO.setPmAmPmId(response.getAmPmId());
                doctorScheduleDayVO.setPmSurplusCount(getAmSurplusCount(response));
            }
        });
        return doctorScheduleDayVO;
    }

    private String getAmSurplusCount(HospitalClinicScheduleResponse response) {
        return String.valueOf(Integer.parseInt(response.getScheduleCount()) - Integer.parseInt(response.getRegisteredCount()));
    }

    private Long getDoctorId(Long branchHospitalId, Integer departmentId, Long doctorId) {
        //根据分院查医生ID
        List<DoctorHospitalMappingVO> doctorHospitalMappingVOS = getDoctorHospitalMappingVOS(branchHospitalId, doctorId);
        if (CollectionUtil.isEmpty(doctorHospitalMappingVOS)) {
            return null;
        }
        Set<Long> doctorIdSet  = doctorHospitalMappingVOS.stream().map(DoctorHospitalMappingVO::getDoctorId).collect(Collectors.toSet());
        return doctorIdSet.contains(doctorId) ? doctorId : null;
    }

    private List<DoctorHospitalMappingVO> getDoctorHospitalMappingVOS(Long branchHospitalId, Long doctorId) {
        DoctorHospitalMappingRequest doctorHospitalMappingRequest = new DoctorHospitalMappingRequest();
        doctorHospitalMappingRequest.setDoctorId(String.valueOf(doctorId));
        doctorHospitalMappingRequest.setSubBranchId(String.valueOf(branchHospitalId));
        List<DoctorHospitalMappingVO> doctorHospitalMappingVOS = doctorFeignPlus.queryDoctorHospitalMapping(doctorHospitalMappingRequest);
        return doctorHospitalMappingVOS;
    }

    private AppointRegisterResultVO dealCancelApponitRegister(CureReserveOrder cureReserveOrder,  CureReserveDetail cureDetail, PatientVO patientVO, CancelApointRegisterReqDTO cancelApointRegisterReqDTO) {
        AppointRegisterResultVO appointRegisterResultVO = new AppointRegisterResultVO();
        //取消预约挂号-his接口
        HospitalCancelAppointmentResult hospitalCancelAppointmentResult = openPlatforFeignPlus.cancelAppointment(getHospitalCancelAppointmentRequest(cureDetail,cureReserveOrder, cancelApointRegisterReqDTO));
        if (Objects.isNull(hospitalCancelAppointmentResult) || Objects.isNull(hospitalCancelAppointmentResult.getResult())) {
            return getAppointRegisterResultVO(Boolean.FALSE, "取消预约返回为空");
        }
        //组装返回参数
        buildResult(appointRegisterResultVO, cureReserveOrder, cureDetail);
        appointRegisterResultVO.setAppointMessage(hospitalCancelAppointmentResult.getResult().getMsg());
        if (!ReserveCommonConstant.ZERO_INTEGER.equals(hospitalCancelAppointmentResult.getResult().getCode())) {
            appointRegisterResultVO.setAppointResult(Boolean.FALSE);
            return appointRegisterResultVO;
        }
        appointRegisterResultVO.setAppointResult(Boolean.TRUE);
        //修改预约单
        cureReserveOrder.setReserveState(ReserveStateEnum.CANCEL_APPOINTMENT.getValue());
        changeCureState(cureReserveOrder);
        //添加日志
        generateApponitLogComm(UserUtil.getRole(), UserUtil.getUserId(), cureReserveOrder.getReserveSn(),AppointRegisterLogTypeEnum.CANCEL_APPOINT_REGISTER.getDesc());
        return appointRegisterResultVO;
    }

    private void buildResult(AppointRegisterResultVO appointRegisterResult, CureReserveOrder cureReserveOrder, CureReserveDetail cureReserveDetail) {
        appointRegisterResult.setPatientName(cureReserveOrder.getPatientName());
        appointRegisterResult.setDoctorName(cureReserveOrder.getDoctorName());
        appointRegisterResult.setHospitalId(cureReserveOrder.getHospitalId());
        appointRegisterResult.setHospitalName(cureReserveOrder.getHospitalName());
        appointRegisterResult.setDepartmentName(cureReserveOrder.getDepartment());
        String str = ReserveCommonConstant.ONE_INEGER.equals(cureReserveOrder.getReserveDateDetail()) ? "上午" : "下午";
        String desc = DateUtil.format(cureReserveOrder.getReserveDate(),"yyyy.MM.dd") + " "+ DateStrUtil.getWeek(DateUtil.format(cureReserveOrder.getReserveDate(),DatePattern.NORM_DATE_PATTERN)) + " " + str;
        appointRegisterResult.setVisitTime(desc);
        appointRegisterResult.setReserveNum(cureReserveDetail.getReserveNum()+ "号 " +DateStrUtil.getDatePosition(cureReserveOrder.getReserveDate(),"HH:mm"));
        appointRegisterResult.setVisitLocation(cureReserveDetail.getReserveAdress());
        appointRegisterResult.setAppointmentTicketNumber(cureReserveDetail.getAccessCipher());
        appointRegisterResult.setReserveId(cureReserveOrder.getId());
        // 设置黑名单就诊预知
        DoctorHospitalNumberSourceVO doctorHospitalNumberSourceVO = doctorFeignPlus.queryHospitalNumberSourceSetting(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getDoctorId(), cureReserveOrder.getHospitalId());
        if (Objects.nonNull(doctorHospitalNumberSourceVO)) {
            appointRegisterResult.setBlacklistContent(doctorHospitalNumberSourceVO.getBlacklistContent());
            appointRegisterResult.setMedicalNotice(doctorHospitalNumberSourceVO.getMedicalNotice());
        }
    }

    private HospitalCancelAppointmentRequest getHospitalCancelAppointmentRequest(CureReserveDetail cureDetail, CureReserveOrder cureReserveOrder, CancelApointRegisterReqDTO cancelApointRegisterReqDTO) {
        HospitalCancelAppointmentRequest hospitalCancelAppointmentRequest = new HospitalCancelAppointmentRequest();
        hospitalCancelAppointmentRequest.setAppointmentTicketNumber(cureDetail.getAccessCipher());
        hospitalCancelAppointmentRequest.setPatientIdCard(cancelApointRegisterReqDTO.getPatientProfileCommonVO().getIdCard());
        hospitalCancelAppointmentRequest.setHead(getHead(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getDoctorId(), cancelApointRegisterReqDTO.getHospitalId()));
        return hospitalCancelAppointmentRequest;
    }

    private AppointRegisterResultVO dealAppointRegisterResult(ApointRegisterReqDTO apointRegisterReqDTO, PatientVO patientVO, DoctorVO doctorInfo) {
        //获取医院医生信息
        String hospitalDoctorId = doctorFeignPlus.queryHospitalDoctorId(apointRegisterReqDTO.getUcDoctorId(), apointRegisterReqDTO.getDoctorId(), apointRegisterReqDTO.getHospitalId());
        if (StringUtils.isEmpty(hospitalDoctorId)) {
            return getAppointRegisterResultVO(Boolean.FALSE,"医院医生不存在");
        }

        //预约挂号及处理返回信息
        AppointRegisterResultVO appointRegisterResult = appointRegisterResult(apointRegisterReqDTO, patientVO, doctorInfo);
        if (!appointRegisterResult.getAppointResult()) {
            return appointRegisterResult;
        }
        return dealCureReserverOrder(apointRegisterReqDTO, patientVO, doctorInfo, hospitalDoctorId, appointRegisterResult);
    }

    /**
     * 处理预约挂号及处理返回信息
     * @param apointRegisterReqDTO 预约登记信息
     * @param patientVO 患者信息
     * @param doctorInfo 医生信息
     * @param hospitalDoctorId 医院医生id
     * @param appointRegisterResult 预约登记结果
     * @return AppointRegisterResultVO 预约登记对象
     */
    private AppointRegisterResultVO dealCureReserverOrder(ApointRegisterReqDTO apointRegisterReqDTO, PatientVO patientVO, DoctorVO doctorInfo, String hospitalDoctorId, AppointRegisterResultVO appointRegisterResult) {
        Integer userRole = UserUtil.getRole();
        Long loginUserId = UserUtil.getUserId();

        PatientProfileCommonVO commonVO = apointRegisterReqDTO.getPatientProfileCommonVO();

        //生成预约单
        ApointSaveReqDTO apointSaveReqDTO = new ApointSaveReqDTO(apointRegisterReqDTO.getReserveDate(), apointRegisterReqDTO.getDepartmentName(), apointRegisterReqDTO.getAmPmId());
        CureReserveOrder cureReserveOrder = generateCureReserveOrderComm(apointSaveReqDTO, patientVO, doctorInfo, appointRegisterResult.getHospitalId(), appointRegisterResult.getHospitalName(), commonVO);
        //生成预约单子表
        ApointDetailReqDTO apointDetailReqDTO = buildAppointDeatilReqDto(apointRegisterReqDTO, patientVO, hospitalDoctorId, appointRegisterResult, cureReserveOrder);
        CureReserveDetail cureReserveDetail = generateCureDetailComm(apointDetailReqDTO, cureReserveOrder);
        //组装生成日志
        generateApponitLogComm(userRole,loginUserId,cureReserveOrder.getReserveSn(), AppointRegisterLogTypeEnum.APPOINT_REGISTER.getDesc());
        //IM消息推送-患者不发送
        if (!AccountTypeEnum.PATIENT.getValue().equals(userRole)) {
            AppointImMsgReqDTO appointImMsgReqDTO = new AppointImMsgReqDTO(doctorInfo.getUcUserId(), patientVO.getUcUserId(), groupType);
            sendImCardComm(appointImMsgReqDTO, cureReserveOrder);
        }
        appointRegisterResult.setReserveId(cureReserveOrder.getId());

        //异步发送乐桃信息
        CompletableFuture.runAsync(() -> sendLeTaoNoticeMessage(cureReserveOrder, cureReserveDetail));
        return appointRegisterResult;
    }


    private ApointDetailReqDTO buildAppointDeatilReqDto(ApointRegisterReqDTO apointRegisterReqDTO, PatientVO patientVO, String hospitalDoctorId, AppointRegisterResultVO appointRegisterResult, CureReserveOrder cureReserveOrder) {
        ApointDetailReqDTO apointDetailReqDTO = new ApointDetailReqDTO();
        apointDetailReqDTO.setRegistrationNumber(apointRegisterReqDTO.getRegistrationNumber());
        apointDetailReqDTO.setShiftScheduleId(apointRegisterReqDTO.getShiftScheduleId());
        apointDetailReqDTO.setVisitTimeSlot(apointRegisterReqDTO.getVisitTimeSlot());
        apointDetailReqDTO.setVisitLocation(appointRegisterResult.getVisitLocation());
        apointDetailReqDTO.setAppointmentTicketNumber(appointRegisterResult.getAppointmentTicketNumber());
        apointDetailReqDTO.setHospitalDoctorId(hospitalDoctorId);
        apointDetailReqDTO.setPatientPid(getPatientPid(patientVO, cureReserveOrder));
        apointDetailReqDTO.setImageWidth(imageWidth);
        apointDetailReqDTO.setImageHeight(imageHeight);
        return apointDetailReqDTO;
    }

    private String getPatientPid(PatientVO patientVO, CureReserveOrder cureReserveOrder) {
        HospitalPatientInfoRequest hospitalPatientInfoRequest = new HospitalPatientInfoRequest();
        hospitalPatientInfoRequest.setCardType(String.valueOf(HospitalCardTypeEnum.IDENTIFICATION_NUMBER.getCode()));
        hospitalPatientInfoRequest.setCardNumber(patientVO.getCard());
        hospitalPatientInfoRequest.setHead(getHead(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getDoctorId(), null));
        try {
            HospitalPatientInfoDTO patientInfo = openPlatforFeignPlus.getPatientInfo(hospitalPatientInfoRequest);
            if (Objects.nonNull(patientInfo)) {
                return patientInfo.getPid();
            }
        } catch (Exception e) {
            log.error("获取PID接口异常");
        }
        return null;
    }

    private PatientVO getPatientVO(CureReserveOrder cureReserveOrder, CancelApointRegisterReqDTO cancelApointRegisterReqDTO) {
        PatientVO patientVO = patientFeignPlus.selectById(cureReserveOrder.getPatientId());
        AssertUtils.notTrue(Objects.isNull(patientVO),"患者不存在");
//        AssertUtils.notTrue(StringUtils.isEmpty(patientVO.getCard()),"患者身份证不存在");

        PatientProfileCommonVO vo = patientProfileHandler.selectAndGetPatientProfileCommonVO(patientVO.getUcUserId(), cancelApointRegisterReqDTO.getPatientProfileId(), null);
        AssertUtils.notTrue(Objects.isNull(vo),"未查询到就诊人");
        AssertUtils.notTrue(StrUtil.isEmpty(vo.getIdCard()),"就诊人没有认证");

        cancelApointRegisterReqDTO.setPatientProfileCommonVO(vo);
        return patientVO;
    }

    private AppointRegisterResultVO getAppointRegisterResultVO(Boolean bool, String message) {
        AppointRegisterResultVO appointRegisterResultVO = new AppointRegisterResultVO();
        appointRegisterResultVO.setAppointResult(Boolean.FALSE);
        appointRegisterResultVO.setAppointMessage(message);
        return appointRegisterResultVO;
    }

    private AppointRegisterResultVO appointRegisterResult(ApointRegisterReqDTO apointRegisterReqDTO, PatientVO patientVO, DoctorVO doctorInfo) {
        HospitalAppointmentBookingResult hospitalAppointmentBookingResult = openPlatforFeignPlus.scheduleAppointment(getHospitalAppointmentRequest(apointRegisterReqDTO, patientVO));
        //处理返回信息
        if (Objects.isNull(hospitalAppointmentBookingResult) || Objects.isNull(hospitalAppointmentBookingResult.getResult())) {
            return getAppointRegisterResultVO(Boolean.FALSE,"预约挂号返回为空");
        }

        AppointRegisterResultVO appointRegisterResultVO = new AppointRegisterResultVO();
        HospitalResult result = hospitalAppointmentBookingResult.getResult();
        BeanUtils.copyProperties(hospitalAppointmentBookingResult, appointRegisterResultVO);
        appointRegisterResultVO.setAppointMessage(result.getMsg());
        //组装返回参数
        buildResultVo(apointRegisterReqDTO, patientVO, doctorInfo, appointRegisterResultVO);
        if (!ReserveCommonConstant.ZERO_INTEGER.equals(result.getCode())) {
            appointRegisterResultVO.setAppointResult(Boolean.FALSE);
            return appointRegisterResultVO;
        }
        appointRegisterResultVO.setAppointResult(Boolean.TRUE);
        return appointRegisterResultVO;
    }

    private void buildResultVo(ApointRegisterReqDTO apointRegisterReqDTO, PatientVO patientVO, DoctorVO doctorInfo, AppointRegisterResultVO appointRegisterResultVO) {
        appointRegisterResultVO.setPatientName(patientVO.getName());
        appointRegisterResultVO.setDoctorName(doctorInfo.getName());
        if (apointRegisterReqDTO.getHospitalId() != null && apointRegisterReqDTO.getHospitalId() > 0) {
            DrHospitalEntity drHospitalEntity = drHospitalMapper.selectById(apointRegisterReqDTO.getHospitalId());
            appointRegisterResultVO.setHospitalName(drHospitalEntity.getName());
            appointRegisterResultVO.setHospitalId(apointRegisterReqDTO.getHospitalId());
        } else {
            appointRegisterResultVO.setHospitalName(queryHospitalName(doctorInfo));
            if (doctorInfo.getHospitalId() != null) {
                appointRegisterResultVO.setHospitalId(doctorInfo.getHospitalId().longValue());
            }
        }
        appointRegisterResultVO.setDepartmentName(apointRegisterReqDTO.getDepartmentName());
        String str = ReserveCommonConstant.ONE_INEGER.toString().equals(apointRegisterReqDTO.getAmPmId()) ? "下午" : "上午";
        String desc = DateUtil.format(apointRegisterReqDTO.getReserveDate(),"yyyy.MM.dd") + " "+ DateStrUtil.getWeek(DateUtil.format(apointRegisterReqDTO.getReserveDate(), DatePattern.NORM_DATE_PATTERN)) + " " + str;
        appointRegisterResultVO.setVisitTime(desc);
        appointRegisterResultVO.setReserveNum(apointRegisterReqDTO.getRegistrationNumber() + "号 " +DateStrUtil.getDatePosition(apointRegisterReqDTO.getReserveDate(),"HH:mm"));
        // 设置黑名单就诊预知
        DoctorHospitalNumberSourceVO doctorHospitalNumberSourceVO = doctorFeignPlus.queryHospitalNumberSourceSetting(doctorInfo.getUcUserId(), doctorInfo.getId(), appointRegisterResultVO.getHospitalId());
        if (Objects.nonNull(doctorHospitalNumberSourceVO)) {
            appointRegisterResultVO.setBlacklistContent(doctorHospitalNumberSourceVO.getBlacklistContent());
            appointRegisterResultVO.setMedicalNotice(doctorHospitalNumberSourceVO.getMedicalNotice());
        }
    }

    private String queryHospitalName(DoctorVO doctorInfo) {
        if (StringUtils.isNotBlank(doctorInfo.getHospitalName())) {
            return doctorInfo.getHospitalName();
        }
        return doctorFeignPlus.getHospitalNameById(Long.valueOf(doctorInfo.getHospitalId()));
    }

    private HospitalAppointmentRequest getHospitalAppointmentRequest(ApointRegisterReqDTO apointRegisterReqDTO, PatientVO patientVO) {
        //预约挂号
        HospitalAppointmentRequest hospitalAppointmentRequest = new HospitalAppointmentRequest();
        //排班ID
        hospitalAppointmentRequest.setShiftScheduleId(apointRegisterReqDTO.getShiftScheduleId());
        //号源
        hospitalAppointmentRequest.setRegistrationNumber(apointRegisterReqDTO.getRegistrationNumber());
        //患者身份证
        hospitalAppointmentRequest.setPatientIdCard(apointRegisterReqDTO.getPatientProfileCommonVO().getIdCard());
        //患者姓名
        hospitalAppointmentRequest.setPatientName(apointRegisterReqDTO.getPatientProfileCommonVO().getPatientProfileName());
        SimpleDateFormat formatter = new SimpleDateFormat(DatePattern.NORM_DATETIME_PATTERN);
        //患者生日
        String birthStr = IdcardUtils.getBirthByIdCard(apointRegisterReqDTO.getPatientProfileCommonVO().getIdCard());
        Date birthday = com.naiterui.ehp.bp.utils.date.DateUtil.parseStrToCustomPatternDate(birthStr, com.naiterui.ehp.bp.utils.date.DateUtil.DAY_TIME_FORMAT);
        hospitalAppointmentRequest.setBirthDate(formatter.format(birthday));
//        hospitalAppointmentRequest.setBirthDate(Objects.nonNull(patientVO.getBirthday()) ? formatter.format(patientVO.getBirthday()) : ReserveCommonConstant.DEFAULT_DATE);
        //患者性别
//        hospitalAppointmentRequest.setSex(String.valueOf(Objects.isNull(patientVO.getGender())  || ReserveCommonConstant.ZERO_INTEGER.equals(patientVO.getGender()) ? ReserveCommonConstant.TWO_INEGER : patientVO.getGender()));
        hospitalAppointmentRequest.setSex(apointRegisterReqDTO.getPatientProfileCommonVO().getGender().toString());
        //患者电话
        hospitalAppointmentRequest.setPhone(patientVO.getPhone());
        hospitalAppointmentRequest.setHead(getHead(apointRegisterReqDTO.getUcDoctorId(), apointRegisterReqDTO.getDoctorId(), apointRegisterReqDTO.getHospitalId()));
        return hospitalAppointmentRequest;
    }


    /**
     * 获取mq消息实体
     */
    public BaseMessage getLogBaseMqMsgInstance(String logTag, String reserveSn, String createdBy, String createdById, Date createdAt, Map<String, String> contentMaps) {
        BaseMessage baseMessage = new BaseMessage();
        HealthLog healthLog = HealthLog.builder()
                .source(HealthLogConstant.APPOINTMENT_REGISTER_OPERATION)
                .tag(logTag)
                .businessId(reserveSn)
                .createdBy(createdBy)
                .createdById(createdById)
                .createdAt(createdAt)
                .contentMaps(contentMaps)
                .build();
        String content = JSONUtil.toJsonStr(healthLog);
        baseMessage.setContent(content);
        baseMessage.setMessageId(IdWorker.get32UUID());
        return baseMessage;
    }


    private PatientVO getPatientVO(ApointRegisterReqDTO apointRegisterReqDTO) {
        PatientVO patientVO = patientFeignPlus.selectById(apointRegisterReqDTO.getPatientId());
        AssertUtils.notTrue(Objects.isNull(patientVO),"患者不存在");
        PatientProfileCommonVO vo = patientProfileHandler.selectAndGetPatientProfileCommonVO(patientVO.getUcUserId(), apointRegisterReqDTO.getPatientProfileId(), null);
        AssertUtils.notTrue(Objects.isNull(vo),"未查询到就诊人");
        AssertUtils.notTrue(StrUtil.isEmpty(vo.getIdCard()),"就诊人没有认证");
        apointRegisterReqDTO.setPatientProfileCommonVO(vo);
        return patientVO;
    }

    private List<HospitalNumberSourceResponse> getHospitalNumberSourceResults(DoctorNumberSourceReqDTO doctorNumberSourceReqDTO, Long hospitalId) {
        HospitalNumberSourceRequest hospitalNumberSourceRequest = new HospitalNumberSourceRequest();
        hospitalNumberSourceRequest.setShiftScheduleId(doctorNumberSourceReqDTO.getSchedulId());
        hospitalNumberSourceRequest.setHead(getHead(doctorNumberSourceReqDTO.getUcDoctorId(), doctorNumberSourceReqDTO.getDoctorId(), hospitalId));
        return openPlatforFeignPlus.getNumberSource(hospitalNumberSourceRequest);
    }

    private List<HospitalClinicScheduleResponse> getHospitalClinicScheduleResults(Long ucDoctorId, Long doctorId, String startTime, String endTime, String amPm, Long hospitalId) {
        //获取医院医生信息
        String hospitalDoctorId = doctorFeignPlus.queryHospitalDoctorId(ucDoctorId, doctorId, hospitalId);
        if (StringUtils.isEmpty(hospitalDoctorId)) {
            return null;
        }
        //获取排班
        return openPlatforFeignPlus.getClinicSchedule(getHospitalClinicScheduleRequest(hospitalDoctorId, startTime, endTime, amPm, ucDoctorId, doctorId, hospitalId));
    }

    private HospitalClinicScheduleRequest getHospitalClinicScheduleRequest(String hospitalDoctorId, String startTime, String endTime, String amPm, Long ucDoctorId, Long doctorId, Long hospitalId) {
        HospitalClinicScheduleRequest hospitalClinicScheduleRequest = new HospitalClinicScheduleRequest();
        //上午下午ID 0-上午,1-下午,2-全天
        hospitalClinicScheduleRequest.setAmPmId(amPm);
        //号源开始时间
        hospitalClinicScheduleRequest.setSourceStartTime(startTime);
        //号源结束时间
        hospitalClinicScheduleRequest.setSourceEndTime(endTime);
        //医生ID
        hospitalClinicScheduleRequest.setDoctorId(hospitalDoctorId);
        hospitalClinicScheduleRequest.setHead(getHead(ucDoctorId, doctorId, hospitalId));
        return hospitalClinicScheduleRequest;
    }

    private List<DoctorScheduleVO> dealData(List<HospitalClinicScheduleResponse> hospitalClinicScheduleResults) {
        if (CollectionUtil.isEmpty(hospitalClinicScheduleResults)) {
            return null;
        }
        //初始化未来sourceIntervalDay天数的日期
        List<String> rangeDateStr = DateStrUtil.getRangeDateStr(LocalDate.now().plusDays(ReserveCommonConstant.ONE_INEGER), sourceIntervalDay);
        //根据日期分组
        Map<String, List<HospitalClinicScheduleResponse>> hospitalMap = hospitalClinicScheduleResults.stream().collect(Collectors.groupingBy(HospitalClinicScheduleResponse::getShiftScheduleDate));
        List<DoctorScheduleVO> doctorScheduleVOS = new ArrayList<>();
        for (String dateStr : rangeDateStr) {
            DoctorScheduleVO doctorScheduleVO = new DoctorScheduleVO();
            doctorScheduleVO.setShiftScheduleDate(dateStr);
            doctorScheduleVO.setWeek(DateStrUtil.getWeek(dateStr));
            //根据日期key获取value
            List<HospitalClinicScheduleResponse> hospitalClinicScheduleResponses = hospitalMap.get(dateStr);
            //设置上下午余号数据
            doctorScheduleVO.setDoctorScheduleSurplusCountVOS(getDoctorScheduleSurplusCountVOS(hospitalClinicScheduleResponses));
            doctorScheduleVOS.add(doctorScheduleVO);
        }
        return doctorScheduleVOS;
    }

    private List<DoctorScheduleSurplusCountVO> getDoctorScheduleSurplusCountVOS(List<HospitalClinicScheduleResponse> hospitalClinicScheduleResponses) {
        if (CollectionUtil.isEmpty(hospitalClinicScheduleResponses)) {
            return null;
        }
        List<DoctorScheduleSurplusCountVO> doctorScheduleSurplusCountVOS = new ArrayList<>();
        //处理上午数据
        doctorScheduleSurplusCountVOS.add(getSurplusCount(hospitalClinicScheduleResponses, ReserveCommonConstant.ZERO_INTEGER));
        //处理下午数据
        doctorScheduleSurplusCountVOS.add(getSurplusCount(hospitalClinicScheduleResponses, ReserveCommonConstant.ONE_INEGER));
        return doctorScheduleSurplusCountVOS;
    }

    private HospitalHandlerRequest getHead(Long ucDoctorId, Long doctorId, Long hospitalId) {
        return iCureReserveDetailOrderService.getHead(ucDoctorId, doctorId, hospitalId);
    }

    private DoctorScheduleSurplusCountVO getSurplusCount(List<HospitalClinicScheduleResponse> hospitalClinicScheduleResponses,Integer type) {
        //根据type过滤
        List<HospitalClinicScheduleResponse> collect = hospitalClinicScheduleResponses.stream().filter(hospital -> type.toString().equals(hospital.getAmPmId()) &&
                ReserveCommonConstant.ONE_INEGER.toString().equals(hospital.getIsOpen())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(collect)) {
            return null;
        }
        DoctorScheduleSurplusCountVO doctorScheduleSurplusCountVO = new DoctorScheduleSurplusCountVO();
        //开放状态余号求和
        Integer count = (Integer) hospitalClinicScheduleResponses.stream().filter(hospital -> type.toString().equals(hospital.getAmPmId()) &&
                ReserveCommonConstant.ONE_INEGER.toString().equals(hospital.getIsOpen())).mapToInt(response -> Integer.parseInt(response.getScheduleCount()) - Integer.parseInt(response.getRegisteredCount())
        ).sum();
        doctorScheduleSurplusCountVO.setAmPmId(String.valueOf(type));
        doctorScheduleSurplusCountVO.setSurplusCount(Objects.nonNull(count) ? String.valueOf(count) : "0");
        doctorScheduleSurplusCountVO.setIsOpen(Objects.isNull(count) ? ReserveCommonConstant.ZERO_INTEGER.toString() : ReserveCommonConstant.ONE_INEGER.toString());
        return doctorScheduleSurplusCountVO;
    }

}
