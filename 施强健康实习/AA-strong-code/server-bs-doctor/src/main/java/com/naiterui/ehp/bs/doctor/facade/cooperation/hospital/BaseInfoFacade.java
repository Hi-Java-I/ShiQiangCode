package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bp.domain.Department;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.BaseInfoBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import com.naiterui.ehp.bs.doctor.dto.DoctorConfigJsonDTO;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.CockpitCommonRequest;
import com.naiterui.ehp.bs.doctor.service.ICityService;
import com.naiterui.ehp.bs.doctor.service.IDepartmentService;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.IHospitalService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigureService;
import com.naiterui.ehp.bs.doctor.service.impl.DoctorServiceImpl;
import com.naiterui.ehp.bs.doctor.vo.HospitalVO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/22
 * Time: 15:51
 *
 * @author Administrator
 */
@Component
public class BaseInfoFacade {

    @Resource
    private IHospitalService iHospitalService;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private ICityService iCityService;

    @Resource
    private CooperationHospitalConfigService cooperationHospitalConfigService;

    @Resource
    private CooperationHospitalConfigureService cooperationHospitalConfigureService;

    /**
     * 根据请求的对象查询对应的信息
     *
     * @param cockpitCommonRequest 驾驶舱请求对象
     * @return BaseInfoBO
     */
    public BaseInfoBO getBaseInfoBO(CockpitCommonRequest cockpitCommonRequest) {
        BaseInfoBO baseInfoBO = new BaseInfoBO();

        if (Objects.isNull(cockpitCommonRequest)) {
            return baseInfoBO;
        }

        //查询医院名称
        setHospitalNameValue(baseInfoBO,cockpitCommonRequest);

        //查询科室部门名称(读取配置表中的名称)
        setDepartmentNameValue(baseInfoBO,cockpitCommonRequest);

        //查询医生名称
        if (Objects.nonNull(cockpitCommonRequest.getDoctorId()) && cockpitCommonRequest.getDoctorId() > 0) {
            Doctor doctorInfo = doctorService.getDoctorById(cockpitCommonRequest.getDoctorId());
            if (Objects.nonNull(doctorInfo)) {
                baseInfoBO.setDoctorName(doctorInfo.getName());
            }
        }
        return baseInfoBO;
    }

    /**
     * 设置医院名称赋值
     * @param baseInfoBO 基础信息返回的对象
     * @param cockpitCommonRequest 请求信息
     */
    private void setHospitalNameValue(BaseInfoBO baseInfoBO, CockpitCommonRequest cockpitCommonRequest){
        if (Objects.isNull(cockpitCommonRequest.getHospitalId()) || cockpitCommonRequest.getHospitalId() <=0) {
            return;
        }

        List<CooperationHospitalConfigDO> hospitalConfigList = cooperationHospitalConfigService.getCooperationHospitalConfigDOList(cockpitCommonRequest.getHospitalId());
        if (CollectionUtils.isEmpty(hospitalConfigList)) {
            return;
        }

        CooperationHospitalConfigDO cooperationHospitalConfigDO;
        Optional<CooperationHospitalConfigDO> hospitalConfigDoOptional = hospitalConfigList.stream().findFirst();
        if (hospitalConfigDoOptional.isPresent()) {
            cooperationHospitalConfigDO = hospitalConfigDoOptional.get();
            HospitalVO hospitalVO = iHospitalService.getHospitalById(cooperationHospitalConfigDO.getRealHospitalId().intValue());
            baseInfoBO.setAreaName(Objects.nonNull(hospitalVO) ? getCityName(hospitalVO) : StringUtils.EMPTY);
            baseInfoBO.setHospitalName(hospitalVO.getName());
        }
    }

    /**
     * @param baseInfoBO 基础信息返回的对象
     * @param cockpitCommonRequest 请求信息
     */
    private void setDepartmentNameValue(BaseInfoBO baseInfoBO, CockpitCommonRequest cockpitCommonRequest) {
        if (Objects.isNull(cockpitCommonRequest.getDepartmentId()) || Objects.isNull(cockpitCommonRequest.getHospitalId())) {
            return;
        }

        List<CooperationHospitalConfigureDO> hospitalConfigureDoList = cooperationHospitalConfigureService.getHospitalAndConfigureList(cockpitCommonRequest.getHospitalId(), cockpitCommonRequest.getDepartmentId());
        if (CollectionUtils.isEmpty(hospitalConfigureDoList)) {
            return;
        }

        List<DepartmentConfigureBO> departmentConfigureBoList = hospitalConfigureDoList.stream()
                .map(cooperationHospitalConfigureDO -> JSON.parseObject(cooperationHospitalConfigureDO.getConfigureStr(), DepartmentConfigureBO.class)).collect(Collectors.toList());

        Optional<DepartmentConfigureBO> departmentConfigureOptional = departmentConfigureBoList.stream().findFirst();
        if (departmentConfigureOptional.isPresent()) {
            DepartmentConfigureBO departmentConfigureBO = departmentConfigureOptional.get();
            baseInfoBO.setDepartmentName(departmentConfigureBO.getName());
        }
    }

    /**
     * 获取城市名称
     *
     * @param hospitalVO 医院配置对象
     * @return String
     */
    private String getCityName(HospitalVO hospitalVO) {
        String cityFullName = iCityService.getFullCityName(hospitalVO.getCityId(), ",");
        if (StringUtils.isNotEmpty(cityFullName)) {
            List<String> cityList = Arrays.asList(cityFullName.split(","));
            Optional<String> cityOptional = cityList.stream().filter(x -> x.endsWith("市")).findFirst();
            return cityOptional.orElse(StringUtils.EMPTY);
        }
        return StringUtils.EMPTY;
    }

}
