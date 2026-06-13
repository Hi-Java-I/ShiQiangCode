package com.naiterui.ehp.bs.doctor.handler;

import cn.hutool.json.JSONUtil;
import cn.strong.common.utils.CollectionUtils;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.ConfigHospitalMappingBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDoctorInfoDO;
import com.naiterui.ehp.bs.doctor.enums.ConfigStatusEnum;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalFileFacade;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DoctorInfoVO;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SaveConfigureInfoRequest;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigureService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalDoctorInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 合作医院配置-历史数据处理
 * @author lishixuan
 */
@Slf4j
@Component
public class CooperationHospitalDataDealHandler {

    @Resource
    private CooperationHospitalConfigService cooperationHospitalConfigService;

    @Resource
    private CooperationHospitalDoctorInfoService cooperationHospitalDoctorInfoService;

    @Resource
    private CooperationHospitalConfigureService cooperationHospitalConfigureService;

    @Resource
    private CooperationHospitalFileFacade cooperationHospitalFileFacade;

    @Resource
    private DoctorMapper doctorMapper;

    /**
     * 历史数据的医院ID与真实医院ID的映射
     */
    private static final Map<Long, ConfigHospitalMappingBO>  HOSPITAL_ID_MAPPING = new HashMap<>();

    static {
        HOSPITAL_ID_MAPPING.put(23L,ConfigHospitalMappingBO.builder().realHospitalId(21763L).promotionDepartmentId("342").promotionDepartmentName("兰州第一宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(27L,ConfigHospitalMappingBO.builder().realHospitalId(1877L).promotionDepartmentId("334").promotionDepartmentName("北京第四宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(13L,ConfigHospitalMappingBO.builder().realHospitalId(2554L).promotionDepartmentId("352").promotionDepartmentName("成都第一宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(7L,ConfigHospitalMappingBO.builder().realHospitalId(1746L).promotionDepartmentId("246").promotionDepartmentName("大连第一宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(19L,ConfigHospitalMappingBO.builder().realHospitalId(17891L).promotionDepartmentId("1542").promotionDepartmentName("东阳宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(21L,ConfigHospitalMappingBO.builder().realHospitalId(2127L).promotionDepartmentId("362").promotionDepartmentName("武汉第三宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(11L,ConfigHospitalMappingBO.builder().realHospitalId(30170L).promotionDepartmentId("320").promotionDepartmentName("泰安宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(4L,ConfigHospitalMappingBO.builder().realHospitalId(2312L).promotionDepartmentId("197").promotionDepartmentName("金华第一宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(17L,ConfigHospitalMappingBO.builder().realHospitalId(30359L).promotionDepartmentId("807").promotionDepartmentName("茂名宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(22L,ConfigHospitalMappingBO.builder().realHospitalId(2244L).promotionDepartmentId("258").promotionDepartmentName("苏州第一宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(28L,ConfigHospitalMappingBO.builder().realHospitalId(3648L).promotionDepartmentId("320").promotionDepartmentName("泰安宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(29L,ConfigHospitalMappingBO.builder().realHospitalId(23474L).promotionDepartmentId("361").promotionDepartmentName("武汉第二宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(10L,ConfigHospitalMappingBO.builder().realHospitalId(30261L).promotionDepartmentId("263").promotionDepartmentName("徐州第一宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(24L,ConfigHospitalMappingBO.builder().realHospitalId(2649L).promotionDepartmentId("279").promotionDepartmentName("昆明第一宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(15L,ConfigHospitalMappingBO.builder().realHospitalId(23197L).promotionDepartmentId("1300").promotionDepartmentName("泉州宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(20L,ConfigHospitalMappingBO.builder().realHospitalId(2104L).promotionDepartmentId("208").promotionDepartmentName("常德宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(5L,ConfigHospitalMappingBO.builder().realHospitalId(3009L).promotionDepartmentId("206").promotionDepartmentName("长沙第二宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(33L,ConfigHospitalMappingBO.builder().realHospitalId(22866L).promotionDepartmentId("468").promotionDepartmentName("昆明第二宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(9L,ConfigHospitalMappingBO.builder().realHospitalId(19466L).promotionDepartmentId("810").promotionDepartmentName("宿迁宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(31L,ConfigHospitalMappingBO.builder().realHospitalId(24550L).promotionDepartmentId("280").promotionDepartmentName("曲靖宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(32L,ConfigHospitalMappingBO.builder().realHospitalId(16124L).promotionDepartmentId("1313").promotionDepartmentName("十堰宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(3L,ConfigHospitalMappingBO.builder().realHospitalId(22905L).promotionDepartmentId("817").promotionDepartmentName("三亚宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(26L,ConfigHospitalMappingBO.builder().realHospitalId(17695L).promotionDepartmentId("1996").promotionDepartmentName("桐庐宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(12L,ConfigHospitalMappingBO.builder().realHospitalId(30308L).promotionDepartmentId("320").promotionDepartmentName("泰安宣传推广处").build());
        HOSPITAL_ID_MAPPING.put(25L,ConfigHospitalMappingBO.builder().realHospitalId(20120L).promotionDepartmentId("370").promotionDepartmentName("上饶宣传推广处").build());
    }

    /**
     * 历史数据处理（一次性）
     */
    @Transactional(rollbackFor = Exception.class)
    public void fixData() {
        //查询需要处理的历史数据
        List<CooperationHospitalDoctorInfoDO> cooperationHospitalDoctorInfoDOList = cooperationHospitalDoctorInfoService.findByHospitalIds(HOSPITAL_ID_MAPPING.keySet());
        List<HospitalConfigureBO> hospitalConfigureByIdList = cooperationHospitalConfigureService.getHospitalConfigureByIdList(new ArrayList<>(HOSPITAL_ID_MAPPING.keySet()), ConfigTypeEnum.TYPE_HOSPITAL.getCode());
        Map<Long, String> hospitalMap = hospitalConfigureByIdList.stream().collect(Collectors.toMap(HospitalConfigureBO::getHospitalId, HospitalConfigureBO::getHospitalName));
        //修复填充历史json数据中的医生名称、真实科室名称、电话号码
        Map<Long, DoctorInfoVO> doctorInfoMap = this.getDoctorInfoMap(cooperationHospitalDoctorInfoDOList);
        cooperationHospitalDoctorInfoDOList.forEach(c -> this.fixHistoryData(c, doctorInfoMap));
        cooperationHospitalDoctorInfoService.updateBatchById(cooperationHospitalDoctorInfoDOList);
        List<CooperationHospitalConfigDO> cooperationHospitalConfigDOS = cooperationHospitalDoctorInfoDOList.stream().map(c -> this.convertToConfigDO(c,hospitalMap)).collect(Collectors.toList());
        cooperationHospitalConfigService.saveBatchConfig(cooperationHospitalConfigDOS);
    }

    /**
     * 医生信息配置实体 -> 医院配置主实体
     * @param cooperationHospitalDoctorInfoDO
     * @return
     */
    private CooperationHospitalConfigDO convertToConfigDO(CooperationHospitalDoctorInfoDO cooperationHospitalDoctorInfoDO,Map<Long, String> hospitalMap) {
        Long hospitalId = cooperationHospitalDoctorInfoDO.getHospitalId();
        Long realHospitalId = HOSPITAL_ID_MAPPING.get(hospitalId).getRealHospitalId();
        return CooperationHospitalConfigDO.builder().configType(ConfigTypeEnum.TYPE_HOSPITAL.getCode())
                .hospitalId(hospitalId)
                .realHospitalId(realHospitalId)
                .promotionDepartmentId(HOSPITAL_ID_MAPPING.get(hospitalId).getPromotionDepartmentId())
                .promotionDepartmentName(HOSPITAL_ID_MAPPING.get(hospitalId).getPromotionDepartmentName())
                .url(cooperationHospitalFileFacade.getAllPath(cooperationHospitalFileFacade.uploadPdfFileByDefaultHtml(realHospitalId,hospitalMap.get(hospitalId))))
                .completeStatus(ConfigStatusEnum.CONFIG_FINISH.getCode())
                .configStr(cooperationHospitalDoctorInfoDO.getDoctorIdStr())
                .createdAt(cooperationHospitalDoctorInfoDO.getCreatedAt())
                .changedAt(cooperationHospitalDoctorInfoDO.getChangedAt()).build();
    }

    /**
     * 修复历史json数据
     * @param c
     * @param doctorInfoMap
     */
    private void fixHistoryData(CooperationHospitalDoctorInfoDO c, Map<Long, DoctorInfoVO> doctorInfoMap) {
        List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoRequests = JSONUtil.toList(c.getDoctorIdStr(), SaveConfigureInfoRequest.DoctorBaseInfoRequest.class);
        doctorBaseInfoRequests.forEach(d ->{
            DoctorInfoVO doctorInfoVO = doctorInfoMap.get(d.getDoctorId());
            if(Objects.nonNull(doctorInfoVO)){
                d.setPhone(doctorInfoVO.getPhone());
                d.setDepartmentName(doctorInfoVO.getDepartmentName());
                d.setDoctorName(doctorInfoVO.getDoctorName());
            }
        });
        c.setDoctorIdStr(JSONUtil.toJsonStr(doctorBaseInfoRequests));
    }

    /**
     * 获取所有医生ID对应的医生信息
     * @param cooperationHospitalDoctorInfoDOList
     * @return
     */
    private Map<Long, DoctorInfoVO> getDoctorInfoMap(List<CooperationHospitalDoctorInfoDO> cooperationHospitalDoctorInfoDOList) {
        List<Long> doctorIds = new ArrayList<>();
        cooperationHospitalDoctorInfoDOList.forEach(c -> {
            List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoRequests = JSONUtil.toList(c.getDoctorIdStr(), SaveConfigureInfoRequest.DoctorBaseInfoRequest.class);
            doctorIds.addAll(CollectionUtils.convertList(doctorBaseInfoRequests, SaveConfigureInfoRequest.DoctorBaseInfoRequest::getDoctorId));
        });
        List<DoctorInfoVO> doctorInfos = doctorMapper.queryCooperationHospitalDoctorInfo(doctorIds);
        return CollectionUtils.toMap(doctorInfos,DoctorInfoVO::getDoctorId, Function.identity());
    }
}

