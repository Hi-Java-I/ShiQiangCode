package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.strong.common.utils.CollectionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.cure.HospitalBranchInfoDTO;
import com.drstrong.health.common.enums.HospitalAmPmTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.request.cure.HospitalClinicScheduleRequest;
import com.drstrong.health.common.request.cure.HospitalHandlerRequest;
import com.drstrong.health.common.response.cure.HospitalBranchInfoResponse;
import com.drstrong.health.common.response.cure.HospitalClinicScheduleResponse;
import com.drstrong.health.common.response.cure.HospitalClinicScheduleResult;
import com.drstrong.health.common.utils.AssertUtils;
import com.naiterui.ehp.bp.bo.hospital.HospitalVO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.domain.HospitalDoctorMapping;
import com.naiterui.ehp.bs.doctor.dto.HospitalDoctorDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.ICmsFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.plus.CureFeignPlus;
import com.naiterui.ehp.bs.doctor.mapper.HospitalDoctorMappingMapper;
import com.naiterui.ehp.bs.doctor.request.HospitalMappingRequest;
import com.naiterui.ehp.bs.doctor.service.HospitalDoctorMappingService;
import com.naiterui.ehp.bs.doctor.service.IDoctorMybatisService;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.utils.DateTimeFormatUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

/**
 * @Author: zsy
 * @Date: 2024/12/9 9:54
 */
@Service
@Slf4j
public class HospitalDoctorMappingServiceImpl extends ServiceImpl<HospitalDoctorMappingMapper, HospitalDoctorMapping> implements HospitalDoctorMappingService {
    @Resource
    private CureFeignPlus cureFeignPlus;
    @Resource
    private IDoctorMybatisService doctorMybatisService;
    @Resource
    private ICmsFeignClient cmsFeignClient;
    @Resource
    private IDoctorService iDoctorService;

    // 启用
    public static final int ENABLED = 0;
    @Value("${cure.sync.doctors.with.hospital.query.days.span:14}")
    private Integer queryDaysSpan;
    @Value("${cure.sync.doctors.with.jin.hua.request.header:{\"version\": \"1.0\",\"requester\": \"SQSZJK\",\"branchId\": \"1001\",\"ipAddress\": \"115.236.48.202\",\"loginName\": \"HZSQ\"}}")
    private String jinHuaRequestHeader;

    @Override
    public void syncDoctorsWithHospital() {
        HospitalBranchInfoDTO dto = new HospitalBranchInfoDTO();
        dto.setWhetherEnable(ENABLED);
        List<HospitalBranchInfoResponse> list = cureFeignPlus.listHospitalBranchInfo(dto);
        if (CollectionUtil.isEmpty(list)) {
            log.info("未查询到医院分院信息,定时任务执行结束");
            return;
        }
        // 查询系统中的医生
        Set<Long> hospitalIds = list.stream().map(HospitalBranchInfoResponse::getHospitalId).collect(Collectors.toSet());
        Map<Long, List<Doctor>> doctorMap = doctorMybatisService.groupDoctorListByHospitalIds(hospitalIds);
        // 查询医院信息
        Map<Long, HospitalVO> hospitalIdVoMap = cmsFeignClient.listByIds(hospitalIds).stream()
                .collect(toMap(HospitalVO::getId, i -> i, (v1, v2) -> v1));
        for (HospitalBranchInfoResponse response : list) {
            HospitalVO hospital = hospitalIdVoMap.get(response.getHospitalId());
            // 查询排班信息
            List<HospitalClinicScheduleResponse> clinicSchedule = this.getClinicSchedule(response);
            if (CollectionUtil.isEmpty(clinicSchedule) || Objects.isNull(hospital)) {
                continue;
            }
            List<Doctor> doctorList = Optional.ofNullable(doctorMap.get(response.getHospitalId())).orElse(Collections.emptyList());
            Map<String, List<Doctor>> doctorNameMap = doctorList.stream().collect(Collectors.groupingBy(Doctor::getName, Collectors.toList()));
            // 查询已有映射的医生
            Map<String, HospitalDoctorMapping> map = this.getHospitalDoctorMappingList(clinicSchedule, response);
            // 保存医生映射关系
            syncDoctorsWithHospital(clinicSchedule, doctorNameMap, map, hospital, response);
        }
    }

    private List<HospitalClinicScheduleResponse> getClinicSchedule(HospitalBranchInfoResponse response) {
        HospitalClinicScheduleRequest request = this.buildHospitalClinicScheduleRequest(response);
        // 查询医院排班
        List<HospitalClinicScheduleResponse> clinicSchedule = this.queryClinicSchedule(response.getDoctorInfoSyncUrl(), request);
        if (CollectionUtils.isEmpty(clinicSchedule)) {
            return Collections.emptyList();
        }
        return clinicSchedule;
    }

    public List<HospitalClinicScheduleResponse> queryClinicSchedule(String url, HospitalClinicScheduleRequest request) {
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(30000);
        RestTemplate restTemplate = new RestTemplate(factory);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String requestBody = JSONObject.toJSONString(request);
        HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<HospitalClinicScheduleResult> responseEntity = restTemplate.exchange(url, HttpMethod.POST, entity, HospitalClinicScheduleResult.class);
        if (responseEntity.getStatusCode() != HttpStatus.OK) {
            log.error("HospitalDoctorMappingServiceImpl.queryClinicSchedule请求失败,request:{}", JSONObject.toJSONString(request));
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
        if (responseEntity.getBody() == null || responseEntity.getBody().getResult().getCode() != 0) {
            log.error("HospitalDoctorMappingServiceImpl.queryClinicSchedule为查询到排版信息,request:{}", JSONObject.toJSONString(request));
            return Collections.emptyList();
        }
        return responseEntity.getBody().getDate();
    }

    @Deprecated
    @Override
    public String queryHospitalDoctorId(Long ucDoctorId, Long doctorId) {
        log.error("已废弃接口 需要及时处理 queryHospitalDoctorId ucDoctorId={}, doctorId={}", ucDoctorId, doctorId);
        AssertUtils.notTrue(Objects.isNull(ucDoctorId) && Objects.isNull(doctorId), "医生入参信息不能为空");
        DoctorInfoVO doctorInfoVO = iDoctorService.getDoctorByIdOrUcId(ucDoctorId, doctorId);
        if (Objects.isNull(doctorInfoVO) || Objects.isNull(doctorInfoVO.getHospitalId())) {
            return null;
        }
        List<HospitalDoctorMapping> list = this.list(Wrappers.<HospitalDoctorMapping>lambdaQuery()
                .eq(Objects.nonNull(doctorId), HospitalDoctorMapping::getDoctorId, doctorId)
                .eq(Objects.nonNull(ucDoctorId), HospitalDoctorMapping::getUcDoctorId, ucDoctorId)
                .eq(Objects.nonNull(doctorInfoVO.getHospitalId()), HospitalDoctorMapping::getHospitalId, doctorInfoVO.getHospitalId().longValue())
                .eq(HospitalDoctorMapping::getDeleteFlag, YesNoEnum.NO.getValue()));
        return CollectionUtil.isNotEmpty(list) ? list.get(0).getHospitalDoctorId() : null;
    }

    @Override
    public String queryHospitalDoctorIdByHospitalId(Long ucDoctorId, Long doctorId, Long hospitalId) {
        log.info("queryHospitalDoctorIdByHospitalId, ucDoctorId:{},doctorId:{},hospitalId:{}", ucDoctorId, doctorId, hospitalId);
        AssertUtils.notTrue(Objects.isNull(ucDoctorId) && Objects.isNull(doctorId), "医生入参信息不能为空");
        DoctorInfoVO doctorInfoVO = iDoctorService.getDoctorByIdOrUcId(ucDoctorId, doctorId);
        if (Objects.isNull(doctorInfoVO) || Objects.isNull(doctorInfoVO.getHospitalId())) {
            return null;
        }
        if (hospitalId == null || hospitalId <= 0) {
            if (doctorInfoVO.getHospitalId() != null) {
                hospitalId = doctorInfoVO.getHospitalId().longValue();
            }
        }
        List<HospitalDoctorMapping> list = this.list(Wrappers.<HospitalDoctorMapping>lambdaQuery()
                .eq(Objects.nonNull(doctorId), HospitalDoctorMapping::getDoctorId, doctorId)
                .eq(Objects.nonNull(ucDoctorId), HospitalDoctorMapping::getUcDoctorId, ucDoctorId)
                .eq(Objects.nonNull(hospitalId), HospitalDoctorMapping::getHospitalId, hospitalId)
                .eq(HospitalDoctorMapping::getDeleteFlag, YesNoEnum.NO.getValue()));
        return CollectionUtil.isNotEmpty(list) ? list.get(0).getHospitalDoctorId() : null;
    }

    @Override
    public List<HospitalDoctorMapping> queryHospitalMapping(HospitalMappingRequest hospitalMappingRequest) {
        AssertUtils.notTrue(Objects.isNull(hospitalMappingRequest), "入参不能为空");
        LambdaQueryWrapper<HospitalDoctorMapping> queryWrapper = Wrappers.<HospitalDoctorMapping>lambdaQuery().eq(StringUtils.isNotBlank(hospitalMappingRequest.getDoctorId()), HospitalDoctorMapping::getDoctorId, hospitalMappingRequest.getDoctorId())
                .eq(StringUtils.isNotBlank(hospitalMappingRequest.getUcDoctorId()), HospitalDoctorMapping::getUcDoctorId, hospitalMappingRequest.getUcDoctorId())
                .eq(StringUtils.isNotBlank(hospitalMappingRequest.getSubBranchId()), HospitalDoctorMapping::getSubBranchId, hospitalMappingRequest.getSubBranchId())
                .eq(Objects.nonNull(hospitalMappingRequest.getHospitalId()), HospitalDoctorMapping::getHospitalId, hospitalMappingRequest.getHospitalId())
                .eq(HospitalDoctorMapping::getDeleteFlag, YesNoEnum.NO.getValue());
        return this.list(queryWrapper);
    }

    private void syncDoctorsWithHospital(List<HospitalClinicScheduleResponse> clinicSchedule, Map<String, List<Doctor>> doctorMap,
                                         Map<String, HospitalDoctorMapping> map, HospitalVO hospital, HospitalBranchInfoResponse response) {

        List<HospitalDoctorMapping> hospitalDoctorMappings = new ArrayList<>();

        // 将排班信息按医生姓名和医生ID进行分组
        Map<String, Map<String, HospitalClinicScheduleResponse>> clinicScheduleMap = clinicSchedule.stream()
                .collect(Collectors.groupingBy(HospitalClinicScheduleResponse::getDoctorName, Collectors.toMap(
                        HospitalClinicScheduleResponse::getDoctorId,
                        schedule -> schedule,
                        (existing, replacement) -> existing)));
        // 遍历每个医生的排班信息
        clinicScheduleMap.forEach((doctorName, doctorScheduleMap) -> {
            // 如果医生姓名重名，进行特殊处理
            if (doctorScheduleMap.size() > 1) {
                log.info("医院排班信息中，{}医生重名", doctorName);
                handleDuplicateDoctorNames(doctorScheduleMap, map, hospitalDoctorMappings, hospital, response);
            } else {
                handleSingleDoctorName(doctorScheduleMap, doctorMap, map, hospitalDoctorMappings, hospital, response);
            }
        });
        if (CollectionUtils.isNotEmpty(hospitalDoctorMappings)) {
            this.saveBatch(hospitalDoctorMappings);
        }
    }

    /**
     * 处理排班重名的医生
     *
     * @param doctorScheduleMap
     * @param map
     * @param hospitalDoctorMappings
     * @param hospital
     * @param response
     */
    private void handleDuplicateDoctorNames(Map<String, HospitalClinicScheduleResponse> doctorScheduleMap, Map<String, HospitalDoctorMapping> map,
                                            List<HospitalDoctorMapping> hospitalDoctorMappings, HospitalVO hospital, HospitalBranchInfoResponse response) {
        doctorScheduleMap.forEach((doctorId, scheduleResponse) -> {
            // 获取医生映射，若为空则创建新的映射
            HospitalDoctorMapping doctorMapping = map.get(getHospitalDoctorKey(scheduleResponse.getDoctorId(), scheduleResponse.getDepartmentId()));
            if (doctorMapping == null) {
                doctorMapping = buildHospitalDoctorMapping(scheduleResponse, hospital, response);
                hospitalDoctorMappings.add(doctorMapping);
            }
        });
    }

    /**
     * 处理不重名的医生
     *
     * @param doctorScheduleMap
     * @param doctorMap
     * @param map
     * @param hospitalDoctorMappings
     * @param hospital
     * @param response
     */
    private void handleSingleDoctorName(Map<String, HospitalClinicScheduleResponse> doctorScheduleMap, Map<String, List<Doctor>> doctorMap,
                                        Map<String, HospitalDoctorMapping> map, List<HospitalDoctorMapping> hospitalDoctorMappings, HospitalVO hospital, HospitalBranchInfoResponse response) {
        for (String doctorId : doctorScheduleMap.keySet()) {
            HospitalClinicScheduleResponse scheduleResponse = doctorScheduleMap.get(doctorId);
            // 获取医生映射，若已映射则跳过
            HospitalDoctorMapping doctorMapping = map.get(getHospitalDoctorKey(scheduleResponse.getDoctorId(), scheduleResponse.getDepartmentId()));
            if (doctorMapping != null) {
                updateHospitalDoctorMapping(scheduleResponse, doctorMap, doctorMapping);
                continue;
            }
            List<Doctor> doctorVos = doctorMap.get(scheduleResponse.getDoctorName());
            // 如果没有找到医生或医生姓名重名，则创建新的映射
            if (CollectionUtils.isEmpty(doctorVos) || doctorVos.size() > 1) {
                doctorMapping = buildHospitalDoctorMapping(scheduleResponse, hospital, response);
                hospitalDoctorMappings.add(doctorMapping);
            } else {
                Doctor doctorVo = doctorVos.get(0);
                doctorMapping = buildHospitalDoctorMapping(scheduleResponse, hospital, doctorVo.getUcUserId(), doctorVo.getId(), response);
                hospitalDoctorMappings.add(doctorMapping);
            }
        }
    }

    private void updateHospitalDoctorMapping(HospitalClinicScheduleResponse scheduleResponse, Map<String, List<Doctor>> doctorMap, HospitalDoctorMapping doctorMapping) {
        // 已有映射，判断医生ID和UC医生ID是否为空，如果为空则需要重新匹配医生
        if (Objects.nonNull(doctorMapping.getDoctorId()) && Objects.nonNull(doctorMapping.getUcDoctorId())) {
            return;
        }
        List<Doctor> doctorVos = doctorMap.get(scheduleResponse.getDoctorName());
        if (CollectionUtils.isNotEmpty(doctorVos) && doctorVos.size() == 1) {
            Doctor doctorVo = doctorVos.get(0);
            doctorMapping.setDoctorId(doctorVo.getId());
            doctorMapping.setUcDoctorId(doctorVo.getUcUserId());
            doctorMapping.setChangedAt(new Date());
            this.updateById(doctorMapping);
        }
    }

    public HospitalDoctorMapping buildHospitalDoctorMapping(HospitalClinicScheduleResponse response, HospitalVO hospital, HospitalBranchInfoResponse hospitalBranchInfoResponse) {
        return buildHospitalDoctorMapping(response, hospital, null, null, hospitalBranchInfoResponse);
    }

    public HospitalDoctorMapping buildHospitalDoctorMapping(HospitalClinicScheduleResponse response, HospitalVO hospital,
                                                            Long ucDoctorId, Long doctorId, HospitalBranchInfoResponse hospitalBranchInfoResponse) {
        HospitalDoctorMapping po = new HospitalDoctorMapping();
        po.setHospitalDoctorId(response.getDoctorId());
        po.setDoctorName(response.getDoctorName());
        po.setHospitalId(hospital.getId());
        po.setHospitalDeptId(response.getDepartmentId());
        po.setHospitalName(hospital.getName());
        po.setHospitalDeptName(response.getDepartmentName());
        po.setSubBranchId(hospitalBranchInfoResponse.getSubBranchId());
        po.setDoctorId(doctorId);
        po.setUcDoctorId(ucDoctorId);
        po.setSubBranchName(hospitalBranchInfoResponse.getSubBranchName());
        return po;
    }

    public HospitalClinicScheduleRequest buildHospitalClinicScheduleRequest(HospitalBranchInfoResponse response) {
        HospitalClinicScheduleRequest request = new HospitalClinicScheduleRequest();
        request.setSourceStartTime(DateTimeFormatUtil.getLocalDateString(LocalDate.now(), DateTimeFormatUtil.YYYY_MM_DD));
        request.setSourceEndTime(DateTimeFormatUtil.getLocalDateString(LocalDate.now().plusDays(queryDaysSpan), DateTimeFormatUtil.YYYY_MM_DD));
        request.setAmPmId(String.valueOf(HospitalAmPmTypeEnum.FULL_DAY.getCode()));
        HospitalHandlerRequest handler = JSON.parseObject(jinHuaRequestHeader, HospitalHandlerRequest.class);
        handler.setBranchId(response.getSubBranchId());
        request.setHead(handler);
        return request;
    }

    public Map<String, HospitalDoctorMapping> getHospitalDoctorMappingList(List<HospitalClinicScheduleResponse> clinicSchedule, HospitalBranchInfoResponse response) {
        if (CollectionUtils.isEmpty(clinicSchedule)) {
            return Collections.emptyMap();
        }
        HospitalDoctorDTO hospitalDoctorDTO = new HospitalDoctorDTO();
        hospitalDoctorDTO.setHospitalId(response.getHospitalId());
        hospitalDoctorDTO.setSubBranchId(response.getSubBranchId());
        List<HospitalDoctorDTO.DetailDTO> detailDTOS = clinicSchedule.stream().map(i -> {
            HospitalDoctorDTO.DetailDTO detailDTO = new HospitalDoctorDTO.DetailDTO();
            detailDTO.setHospitalDeptId(i.getDepartmentId());
            detailDTO.setHospitalDoctorId(i.getDoctorId());
            return detailDTO;
        }).collect(Collectors.toList());
        hospitalDoctorDTO.setDoctorDetails(new ArrayList<>(detailDTOS));
        // 更具排班查询已有映射的医生
        List<HospitalDoctorMapping> hospitalDoctorMappingList = baseMapper.listByDepIdAndDocId(hospitalDoctorDTO);
        if (CollectionUtils.isEmpty(hospitalDoctorMappingList)) {
            return Collections.emptyMap();
        }
        return hospitalDoctorMappingList.stream().collect(Collectors.toMap(i -> getHospitalDoctorKey(i.getHospitalDoctorId(), i.getHospitalDeptId()), i -> i, (existing, replacement) -> existing));
    }

    private String getHospitalDoctorKey(String hospitalDoctorId, String hospitalDeptId) {
        return String.format("%s_%s", hospitalDoctorId, hospitalDeptId);
    }

}
