package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.cure.HospitalBranchInfoDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.request.DoctorHospitalMappingRequest;
import com.drstrong.health.common.request.cure.*;
import com.drstrong.health.common.response.cure.HospitalBranchInfoResponse;
import com.drstrong.health.common.response.cure.HospitalMedicalRecordResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.vo.doctor.DoctorHospitalMappingVO;
import com.drstrong.health.cure.constants.HealthLogConstant;
import com.drstrong.health.cure.constants.ReserveCommonConstant;
import com.drstrong.health.cure.dto.ApointRegisterReqDTO;
import com.drstrong.health.cure.dto.CancelApointRegisterReqDTO;
import com.drstrong.health.cure.dto.appoint.DoctorApmSchedulReqDTO;
import com.drstrong.health.cure.dto.appoint.DoctorDepartmentSchedulReqDTO;
import com.drstrong.health.cure.dto.appoint.DoctorNumberSourceReqDTO;
import com.drstrong.health.cure.dto.appoint.DoctorSchedulReqDTO;
import com.drstrong.health.cure.entity.CureReserveDetail;
import com.drstrong.health.cure.entity.DrHospitalEntity;
import com.drstrong.health.cure.entity.mongo.HealthLog;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.ReserveStateEnum;
import com.drstrong.health.cure.feign.pro.UserFeignPro;
import com.drstrong.health.cure.mapper.CureReserveDetailMapper;
import com.drstrong.health.cure.mapper.CureReserveOrderMapper;
import com.drstrong.health.cure.mapper.DrHospitalMapper;
import com.drstrong.health.cure.plus.*;
import com.drstrong.health.cure.service.HospitalBranchInfoService;
import com.drstrong.health.cure.service.ICureReserveDetailOrderService;
import com.drstrong.health.cure.service.appoint.AbApponitRegister;
import com.drstrong.health.cure.service.handler.MqMessageHandler;
import com.drstrong.health.cure.util.DateStrUtil;
import com.drstrong.health.cure.vo.HospitalBrachVO;
import com.drstrong.health.cure.vo.doctor.*;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author: wuheng
 * @decription: 预约挂号
 * @date: 2024/12/6 9:49
 */
@Service
@Slf4j
public class CureReserveDetailOrderServiceImpl extends ServiceImpl<CureReserveDetailMapper, CureReserveDetail> implements ICureReserveDetailOrderService {

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private CureReserveOrderMapper cureReserveOrderMapper;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private Map<String,AbApponitRegister> abApponitRegisterMap;

    @Resource
    private DrHospitalMapper drHospitalMapper;

    @Resource
    private UserFeignPro userFeignPro;

    @Resource
    private HospitalBranchInfoService hospitalBranchInfoService;

    @Value("${health.cure.rocketmq.topic.health-log}")
    private String logTopic;

    @Value("${health.cure.rocketmq.tag.health-log}")
    private String logTag;

    //版本号
    @Value("${jh.version:1.0}")
    private String version;
    //调用方
    @Value("${jh.requester:SQSZJK}")
    private String requester;
    //用户名
    @Value("${jh.loginName:HZSQ}")
    private String loginName;
    //ip
    @Value("${jh.ipAddress:115.236.48.202}")
    private String ipAddress;
    @Value("${source.interval.day:13}")
    private Integer sourceIntervalDay;

    @Override
    public List<DoctorScheduleVO> queryDoctorScheduling(Long ucDoctorId, Long doctorId, Long hospitalId) {
        //参数校验
        AssertUtils.notTrue(Objects.isNull(ucDoctorId) && Objects.isNull(doctorId),"医生ID不能为空");
        //查医院策略业务code
        String strategyTypeCode = getBranchHospitalServiceCode(ucDoctorId, doctorId, null, hospitalId);
        //获取具体实现
        AbApponitRegister abApponitRegister = abApponitRegisterMap.get(strategyTypeCode);
        if (Objects.isNull(abApponitRegister)) {
            //返回14天日期
            return getEmptyList();
        }
        //调用具体实现
        List<DoctorScheduleVO> doctorScheduleVOS = abApponitRegister.queryDoctorScheduling(new DoctorSchedulReqDTO(ucDoctorId, doctorId), hospitalId);
        if (CollectionUtil.isEmpty(doctorScheduleVOS)) {
            //返回14天日期
            return getEmptyList();
        }
        return doctorScheduleVOS;
    }

    @Override
    public List<DoctorScheduleDetailVO> queryDoctorAmScheduling(Long ucDoctorId, Long doctorId, String type, String date, Long hospitalId) {
        //参数校验
        AssertUtils.notTrue(Objects.isNull(ucDoctorId) && Objects.isNull(doctorId),"医生ID不能为空");
        //查医院策略业务code
        String strategyTypeCode = getBranchHospitalServiceCode(ucDoctorId, doctorId, null, hospitalId);
        //调用具体实现
        AbApponitRegister abApponitRegister = abApponitRegisterMap.get(strategyTypeCode);
        return Objects.nonNull(abApponitRegister) ? abApponitRegister.queryDoctorAmScheduling(new DoctorApmSchedulReqDTO(ucDoctorId, doctorId, type, date), hospitalId) : null;
    }

    @Override
    public List<DoctorDepartmentScheduleVO> queryDoctorDepartmentScheduling(Long branchHospitalId, Integer departmentId, Long doctorId, Long hospitalId) {
        //查询医院配置信息
        String strategTypeCode = getStrategTypeCode(hospitalId, null);
        //调用具体实现
        AbApponitRegister abApponitRegister = abApponitRegisterMap.get(strategTypeCode);
        return Objects.nonNull(abApponitRegister) ? abApponitRegister.queryDoctorDepartmentScheduling(new DoctorDepartmentSchedulReqDTO(branchHospitalId, departmentId, doctorId), hospitalId) : null;
    }

    @Override
    public List<DoctorNumberSourceVO> queryDoctorNumberSource(Long ucDoctorId, Long doctorId, String schedulId, Long hospitalId) {
        //参数校验
        AssertUtils.notTrue(Objects.isNull(ucDoctorId) && Objects.isNull(doctorId),"医生ID不能为空");
        //查医院策略业务code
        String strategyTypeCode = getBranchHospitalServiceCode(ucDoctorId, doctorId, null, hospitalId);
        //调用具体实现
        AbApponitRegister abApponitRegister = abApponitRegisterMap.get(strategyTypeCode);
        return Objects.nonNull(abApponitRegister) ? abApponitRegister.queryDoctorNumberSource(new DoctorNumberSourceReqDTO(ucDoctorId, doctorId, schedulId), hospitalId) : null;
    }

    @Override
    public AppointRegisterResultVO appointRegister(ApointRegisterReqDTO apointRegisterReqDTO) {
        //参数校验
        AssertUtils.notTrue(Objects.isNull(apointRegisterReqDTO.getUcDoctorId()) && Objects.isNull(apointRegisterReqDTO.getDoctorId()),"预约挂号医生信息不能为空");
        //查医院策略业务code
        String strategyTypeCode = getBranchHospitalServiceCode(apointRegisterReqDTO.getUcDoctorId(), apointRegisterReqDTO.getDoctorId(), null, apointRegisterReqDTO.getHospitalId());
        //获取具体实现
        AbApponitRegister abApponitRegister = abApponitRegisterMap.get(strategyTypeCode);
        return Objects.nonNull(abApponitRegister) ? abApponitRegister.appointRegister(apointRegisterReqDTO) : null;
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



    @Override
    public AppointRegisterResultVO cancelAppointRegister(CancelApointRegisterReqDTO cancelApointRegisterReqDTO) {
        //查询预约单
        CureReserveOrder cureReserveOrder = getCureReserveOrder(cancelApointRegisterReqDTO);
        //查医院策略业务code
        String strategyTypeCode = getBranchHospitalServiceCode(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getDoctorId(), null, cancelApointRegisterReqDTO.getHospitalId());
        //调用具体实现
        AbApponitRegister abApponitRegister = abApponitRegisterMap.get(strategyTypeCode);
        return Objects.nonNull(abApponitRegister) ? abApponitRegister.cancelAppointRegister(cancelApointRegisterReqDTO, cureReserveOrder) : null;
    }

    @Override
    public String getBranchHospitalServiceCode(Long ucDoctorId, Long doctorId, String subBranchId, Long hospitalId) {
        if (Objects.nonNull(hospitalId) && hospitalId > 0) {
            return getStrategTypeCode(hospitalId, subBranchId);
        }
        //获取医生信息
        DoctorVO doctorVO = userFeignPro.queryDoctorByIdOrUcUserId(doctorId, ucDoctorId);
        AssertUtils.notTrue(Objects.isNull(doctorVO) || Objects.isNull(doctorVO.getHospitalId()), "医生信息不存在");
        return getStrategTypeCode(doctorVO.getHospitalId().longValue(), subBranchId);
    }

    @Override
    public HospitalHandlerRequest getHeadByHospitalBranchId(String hospitalBranchId) {
        HospitalHandlerRequest hospitalHandlerRequest = new HospitalHandlerRequest();
        hospitalHandlerRequest.setRequester(requester);
        hospitalHandlerRequest.setBranchId(hospitalBranchId);
        hospitalHandlerRequest.setIpAddress(ipAddress);
        hospitalHandlerRequest.setVersion(version);
        hospitalHandlerRequest.setLoginName(loginName);
        return hospitalHandlerRequest;
    }

    @Override
    public List<HospitalMedicalRecordResponse> getHospitalOfficeMedicalRecord(HospitalPatientMedicalRequest req) {
        if (checkMedicalParam(req)) {
            return Lists.newArrayList();
        }
        // 获取医院分院配置信息
        List<HospitalBranchInfoResponse> list = getHospitalSubBrachInfo(req.getHospitalId());
        if (CollectionUtil.isEmpty(list) || Objects.isNull(list.get(0).getSubBranchId()) || StringUtils.isEmpty(list.get(0).getStrategyTypeCode())) {
            return Lists.newArrayList();
        }
        // 设置分院id
        req.setSubBranchId(list.get(0).getSubBranchId());
        // 获取具体实现
        AbApponitRegister abApponitRegister = abApponitRegisterMap.get(list.get(0).getStrategyTypeCode());
        if (Objects.isNull(abApponitRegister)) {
            return Lists.newArrayList();
        }
        // 获取病历
        return abApponitRegister.queryPatientDisease(req);
    }

    private boolean checkMedicalParam(HospitalPatientMedicalRequest req) {
        return Objects.isNull(req.getHospitalId())
                || StringUtils.isEmpty(req.getCardType())
                || StringUtils.isEmpty(req.getCardNumber())
                || StringUtils.isEmpty(req.getConsultStartDate())
                || StringUtils.isEmpty(req.getConsultEndDate());
    }

    @Override
    public List<HospitalBranchInfoResponse> getHospitalSubBrachInfo(Long hospitalId) {
        HospitalBranchInfoDTO hospitalBranchInfoDTO = new HospitalBranchInfoDTO();
        hospitalBranchInfoDTO.setHospitalId(hospitalId);
        hospitalBranchInfoDTO.setSubBranchId(null);
        hospitalBranchInfoDTO.setWhetherEnable(ReserveCommonConstant.ZERO_INTEGER);
        return hospitalBranchInfoService.list(hospitalBranchInfoDTO);
    }

    private String getStrategTypeCode(Long hospitalId,String subBranchId) {
        HospitalBranchInfoDTO hospitalBranchInfoDTO = new HospitalBranchInfoDTO();
        hospitalBranchInfoDTO.setHospitalId(hospitalId);
        hospitalBranchInfoDTO.setSubBranchId(subBranchId);
        hospitalBranchInfoDTO.setWhetherEnable(ReserveCommonConstant.ZERO_INTEGER);
        //获取医院分院配置信息
        List<HospitalBranchInfoResponse> list = hospitalBranchInfoService.list(hospitalBranchInfoDTO);
        if (CollectionUtil.isEmpty(list) || Objects.isNull(list.get(0))) {
            return null;
        }
        AssertUtils.notTrue(StringUtils.isEmpty(list.get(0).getStrategyTypeCode()),"医院分院配置信息不存在");
        return list.get(0).getStrategyTypeCode();
    }

    public List<DoctorScheduleVO> getEmptyList() {
        //初始化未来sourceIntervalDay天数的日期
        List<String> rangeDateStr = DateStrUtil.getRangeDateStr(LocalDate.now().plusDays(ReserveCommonConstant.ONE_INEGER), sourceIntervalDay);
        List<DoctorScheduleVO> doctorScheduleVOS = new ArrayList<>();
        for (String dateStr : rangeDateStr) {
            DoctorScheduleVO doctorScheduleVO = new DoctorScheduleVO();
            doctorScheduleVO.setShiftScheduleDate(dateStr);
            doctorScheduleVO.setWeek(DateStrUtil.getWeek(dateStr));
            doctorScheduleVOS.add(doctorScheduleVO);
        }
        return doctorScheduleVOS;
    }


    private CureReserveOrder getCureReserveOrder(CancelApointRegisterReqDTO cancelApointRegisterReqDTO) {
        CureReserveOrder cureReserveOrder = cureReserveOrderMapper.selectById(cancelApointRegisterReqDTO.getReserveId());
        AssertUtils.notTrue(Objects.isNull(cureReserveOrder),"预约单不存在");
        AssertUtils.notTrue(ReserveStateEnum.APPOINTMENT_SUCCESSFUL.getValue() != cureReserveOrder.getReserveState(), "预约单状态已变更");
        cancelApointRegisterReqDTO.setPatientProfileId(cureReserveOrder.getPatientProfileId());
        return cureReserveOrder;
    }

    @Override
    public void generateApponitLog(Integer role, Long userId, String reserveSn, String operation) {
        String name = ucUserFacade.getUserNameByAccountTypeAndUcUserId(role, userId).getData();
        if (StringUtils.isEmpty(name)) {
            name = ReserveCommonConstant.SYSTEM;
        }
        Map<String,String> contentMaps = new HashMap<>();
        contentMaps.put("ucUserId",String.valueOf(userId));
        contentMaps.put("accountType",String.valueOf(role));
        contentMaps.put("operation", operation);
        BaseMessage msg = getLogBaseMqMsgInstance(logTag, reserveSn, name, userId.toString(), DateUtil.date(), contentMaps);
        log.info("{}提交预约单，日志存储，发送mq内容:{}", AccountTypeEnum.getByValue(role).getDescription(), JSON.toJSONString(msg));
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    @Override
    public List<HospitalDetailVO> queryHospitalInfo(Long id,Integer sourceType) {
        List<DrHospitalEntity> drHospitalEntities = drHospitalMapper.selectList(Wrappers.<DrHospitalEntity>lambdaQuery().eq(Objects.nonNull(id), DrHospitalEntity::getId, id)
                .eq(Objects.nonNull(sourceType),DrHospitalEntity::getSourceType,sourceType)
                .eq(DrHospitalEntity::getHide,ReserveCommonConstant.ZERO_INTEGER));
        if (CollectionUtil.isEmpty(drHospitalEntities)) {
            return Collections.emptyList();
        }
        return drHospitalEntities.stream().map(hospital -> {
            HospitalDetailVO hospitalDetailVO = new HospitalDetailVO();
            hospitalDetailVO.setHospitalName(hospital.getName());
            hospitalDetailVO.setId(Long.valueOf(hospital.getId()));
            return hospitalDetailVO;
        }).collect(Collectors.toList());
    }

    @Override
    public List<HospitalBrachVO> queryBranchHospital(Integer hospitalId) {
        HospitalBranchInfoDTO dto = new HospitalBranchInfoDTO();
        dto.setWhetherEnable(ReserveCommonConstant.ZERO_INTEGER);
        if (Objects.nonNull(hospitalId)) {
            dto.setHospitalId(hospitalId.longValue());
        }
        List<HospitalBranchInfoResponse> list = hospitalBranchInfoService.list(dto);
        return CollectionUtil.isEmpty(list) ? null : list.stream().map(hospitalBranchInfoResponse ->  {
            return new HospitalBrachVO(hospitalBranchInfoResponse.getSubBranchId(), hospitalBranchInfoResponse.getSubBranchName());
        }).collect(Collectors.toList());
    }

    @Override
    public HospitalHandlerRequest getHead(Long ucDoctorId, Long doctorId, Long hospitalId) {
        HospitalHandlerRequest hospitalHandlerRequest = new HospitalHandlerRequest();
        hospitalHandlerRequest.setRequester(requester);
        String hospitalBranchId = getHospitalHandlerRequest(ucDoctorId, doctorId, hospitalId);
        AssertUtils.notTrue(StringUtils.isEmpty(hospitalBranchId), "分院信息不存在");
        hospitalHandlerRequest.setBranchId(hospitalBranchId);
        hospitalHandlerRequest.setIpAddress(ipAddress);
        hospitalHandlerRequest.setVersion(version);
        hospitalHandlerRequest.setLoginName(loginName);
        return hospitalHandlerRequest;
    }

    @Override
    public CureReserveDetail getCureDetailByReserveId(Long reserveId) {
        if (Objects.isNull(reserveId)) {
            return null;
        }
        return this.getOne(Wrappers.<CureReserveDetail>lambdaQuery()
                .eq(CureReserveDetail::getReserveId, reserveId)
                .eq(CureReserveDetail::getDeleteFlag, YesNoEnum.NO.getValue()));
    }

    private String getHospitalHandlerRequest(Long ucDoctorId, Long doctorId, Long hospitalId) {
        //获取医生信息
        DoctorVO doctorVO = userFeignPro.queryDoctorByIdOrUcUserId(doctorId, ucDoctorId);
        AssertUtils.notTrue(Objects.isNull(doctorVO) || Objects.isNull(doctorVO.getHospitalId()),"医生信息不存在");
        DoctorHospitalMappingRequest doctorRequest = new DoctorHospitalMappingRequest();
        doctorRequest.setDoctorId(String.valueOf(doctorVO.getId()));
        if (hospitalId != null && hospitalId > 0) {
            doctorRequest.setHospitalId(hospitalId);
        } else {
            doctorRequest.setHospitalId(doctorVO.getHospitalId().longValue());
        }
        List<DoctorHospitalMappingVO> list = doctorFeignPlus.queryDoctorHospitalMapping(doctorRequest);
        if (CollectionUtil.isEmpty(list) || Objects.isNull(list.get(0)) || StringUtils.isEmpty(list.get(0).getSubBranchId())) {
            return null;
        }
        return list.get(0).getSubBranchId();
    }
}
