package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.impl;

import cn.hutool.json.JSONUtil;
import cn.strong.common.utils.CollectionUtils;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalCockpitsShowConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDoctorInfoDO;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationCommonConfigFacade;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DoctorInfoVO;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SaveConfigureInfoRequest;

import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigureService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/1
 * Time: 9:44
 *
 * @author Administrator
 */
@Service
@Slf4j
public class CooperationCommonConfigFacadeImpl implements CooperationCommonConfigFacade {

    @Resource
    private DoctorMapper doctorMapper;

    @Resource
    private CooperationHospitalConfigureService cooperationHospitalConfigureService;

    /**
     * 根据配置id分组获取驾驶舱配置列表
     * @param showConfigDOList
     * @return Map<Long, List<CooperationHospitalCockpitsShowConfigDO>>
     */
    @Override
    public Map<Long, List<CooperationHospitalCockpitsShowConfigDO>> getHospitalCockpitsShowConfig(List<CooperationHospitalCockpitsShowConfigDO> showConfigDOList){
         if(CollectionUtils.isEmpty(showConfigDOList)){
             return null;
         }
         return showConfigDOList.stream().collect(Collectors.groupingBy(CooperationHospitalCockpitsShowConfigDO::getConfigId));
    }

    /**
     * 根据医院id获取对应的医院配置列表
     * @param hospitalId 医院id
     * @param cooperationHospitalConfigDOList
     * @return Long 配置id
     */
    @Override
    public Long getConfigId(Long hospitalId , List<CooperationHospitalConfigDO> cooperationHospitalConfigDOList){
       Optional<CooperationHospitalConfigDO>  hospitalConfigDOOptional = cooperationHospitalConfigDOList.stream().filter(x->x.getHospitalId().equals(hospitalId)).findFirst();
        return hospitalConfigDOOptional.map(CooperationHospitalConfigDO::getId).orElse(null);
    }

    /**
     * 根据条件获取配置信息
     *
     * @param hospitalIdList 医院列表
     * @return List<HospitalConfigureBO>
     */
    @Override
    public List<HospitalConfigureBO> getHospitalConfigureBOList(List<Long> hospitalIdList, String searchHospitalName, ConfigTypeEnum configTypeEnum) {
        if (CollectionUtils.isEmpty(hospitalIdList)) {
            return Collections.emptyList();
        }

        List<HospitalConfigureBO> hospitalConfigureBOList = cooperationHospitalConfigureService.getHospitalConfigureByIdList(hospitalIdList, configTypeEnum.getCode());
        if (CollectionUtils.isEmpty(hospitalConfigureBOList)) {
            return Collections.emptyList();
        }

        if (StringUtils.isNotEmpty(searchHospitalName)) {
            searchHospitalName = searchHospitalName.trim();
            String finalSearchHospitalName = searchHospitalName;
            hospitalConfigureBOList = hospitalConfigureBOList.stream().filter(x -> x.getHospitalName().contains(finalSearchHospitalName) || finalSearchHospitalName.contains(x.getHospitalName())).collect(Collectors.toList());
        }
        return hospitalConfigureBOList;
    }



    /**
     * 获取医生列表信息
     * @param doctorInfoDOList 医生id集合
     * @return List<DoctorInfoVO>
     */
    @Override
    public List<DoctorInfoVO> getDoctorInfoVOList(List<CooperationHospitalDoctorInfoDO> doctorInfoDOList){

        if(CollectionUtils.isEmpty(doctorInfoDOList)){
            return Collections.emptyList();
        }

        List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoRequestList = new ArrayList<>();
        doctorInfoDOList.stream().forEach(cooperationHospitalDoctorInfoDO -> doctorBaseInfoRequestList.addAll(JSONUtil.toList(cooperationHospitalDoctorInfoDO.getDoctorIdStr(), SaveConfigureInfoRequest.DoctorBaseInfoRequest.class)));
        List<Long> doctorIdList= doctorBaseInfoRequestList.stream().map(SaveConfigureInfoRequest.DoctorBaseInfoRequest::getDoctorId).collect(Collectors.toList());
        return doctorMapper.queryCooperationHospitalDoctorInfo(doctorIdList);
    }

}
