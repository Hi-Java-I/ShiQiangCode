package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DynamicConfigurationBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDoctorInfoDO;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalDoctorFacade;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.AreaDoctorInfoVO;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DepartmentDoctorInfoVO;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DoctorInfoVO;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SaveConfigureInfoRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SearchDoctorInfoRequest;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigureService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalDoctorInfoService;
import com.naiterui.ehp.bs.doctor.utils.CharacterTypeCheckUtil;
import com.naiterui.ehp.bs.doctor.utils.PinYinNewUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

/**
 * @author liuqiuyi
 * @date 2022/12/15 15:55
 */
@Service
@Slf4j
public class CooperationHospitalDoctorFacadeImpl implements CooperationHospitalDoctorFacade {
    private static final String DOCTOR_IMAGE_PATH = "/doctor/images";

    @Resource
    CooperationHospitalConfigureService cooperationHospitalConfigureService;

    @Resource
    CooperationHospitalDoctorInfoService cooperationHospitalDoctorInfoService;

    @Resource
    DoctorMapper doctorMapper;

    @Value("${file.url}")
    private String fileUrl;


    /**
     * 保存配置信息
     *
     * @param saveConfigureInfoRequest
     * @author liuqiuyi
     * @date 2022/12/15 18:00
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveConfigureInfo(SaveConfigureInfoRequest saveConfigureInfoRequest) {
        // 1.保存科室和医生信息
        CooperationHospitalDoctorInfoDO cooperationHospitalDoctorInfoDO = CooperationHospitalDoctorInfoDO.buildDefaultDO();
        cooperationHospitalDoctorInfoDO.setAreaId(saveConfigureInfoRequest.getAreaId());
        cooperationHospitalDoctorInfoDO.setHospitalId(saveConfigureInfoRequest.getHospitalId());
        cooperationHospitalDoctorInfoDO.setDepartmentIdStr(JSONUtil.toJsonStr(saveConfigureInfoRequest.getDepartmentIdList()));
        cooperationHospitalDoctorInfoDO.setDoctorIdStr(JSONUtil.toJsonStr(saveConfigureInfoRequest.getDoctorBaseInfoList()));
        cooperationHospitalDoctorInfoService.saveOrUpdateDoctorInfo(cooperationHospitalDoctorInfoDO);
        // 2.保存医院配置信息
        CooperationHospitalConfigureDO hospitalConfigureDo = CooperationHospitalConfigureDO.buildDefaultDO();
        hospitalConfigureDo.setConfigureType(0);
        hospitalConfigureDo.setAreaId(saveConfigureInfoRequest.getAreaId());
        hospitalConfigureDo.setHospitalId(saveConfigureInfoRequest.getHospitalId());
        hospitalConfigureDo.setDepartmentId(0L);
        hospitalConfigureDo.setConfigureStr(JSONUtil.toJsonStr(saveConfigureInfoRequest.getHospitalConfigureBO()));
        cooperationHospitalConfigureService.saveOrUpdateConfigureInfo(hospitalConfigureDo);
        // 3.保存科室配置信息
        Map<Long, DepartmentConfigureBO> idDepartmentConfigureBoMap = saveConfigureInfoRequest.getDepartmentConfigureBOList().stream().collect(toMap(DepartmentConfigureBO::getId, dto -> dto, (v1, v2) -> v1));
        idDepartmentConfigureBoMap.forEach((k, v) -> {
            CooperationHospitalConfigureDO departmentConfigureDo = CooperationHospitalConfigureDO.buildDefaultDO();
            departmentConfigureDo.setConfigureType(1);
            departmentConfigureDo.setAreaId(saveConfigureInfoRequest.getAreaId());
            departmentConfigureDo.setHospitalId(saveConfigureInfoRequest.getHospitalId());
            departmentConfigureDo.setDepartmentId(k);
            departmentConfigureDo.setConfigureStr(JSONUtil.toJsonStr(v));
            cooperationHospitalConfigureService.saveOrUpdateConfigureInfo(departmentConfigureDo);
        });
    }

    /**
     * 查询区域下所有的医生信息和科室概要信息
     *
     * @param areaId     区域id
     * @param hospitalId 医院id
     * @return 医院信息和医生信息
     * @author liuqiuyi
     * @date 2022/12/15 15:25
     */
    @Override
    public AreaDoctorInfoVO areaDoctorInfoQuery(Long areaId, Long hospitalId) {
        // 1.获取配置的医院信息
        HospitalConfigureBO hospitalConfigureBo = cooperationHospitalConfigureService.getHospitalConfigureById(areaId, hospitalId);
        AreaDoctorInfoVO resultVo = BeanUtil.copyProperties(hospitalConfigureBo, AreaDoctorInfoVO.class);
        if (CollectionUtil.isNotEmpty(resultVo.getDynamicConfigurationItems())) {
            resultVo.getDynamicConfigurationItems().sort(Comparator.comparing(DynamicConfigurationBO::getSort).reversed());
        }
        // 2.获取医院下配置的科室id和医生id
        ImmutablePair<List<Long>, List<Long>> departmentIdsAndDoctorIds = cooperationHospitalDoctorInfoService.getDepartmentIdsAndDoctorIds(areaId, hospitalId, ConfigTypeEnum.TYPE_HOSPITAL.getCode());
        // 3.获取科室的配置信息
        if(CollUtil.isNotEmpty(departmentIdsAndDoctorIds.getLeft())){
            List<DepartmentConfigureBO> departmentConfigureBOList = cooperationHospitalConfigureService.getDepartmentConfigureByIds(areaId, hospitalId, departmentIdsAndDoctorIds.getLeft());
            resultVo.setDepartmentInfoList(buildDepartmentInfoList(departmentConfigureBOList));
        }
        // 4.查询医生信息
        if(CollUtil.isNotEmpty(departmentIdsAndDoctorIds.getRight())){
            resultVo.setDoctorInfoList(buildDoctorInfoVOListForNew(departmentIdsAndDoctorIds.getRight(), StringUtils.EMPTY));
        }
        return resultVo;
    }

    /**
     * 根据参数查询具体某个科室的医生信息
     *
     * @param areaId
     * @param hospitalId
     * @param departmentId
     * @author liuqiuyi
     * @date 2022/12/15 17:08
     */
    @Override
    public DepartmentDoctorInfoVO departmentDoctorInfoQuery(Long areaId, Long hospitalId, Long departmentId) {
        // 1.获取配置的医院信息
        HospitalConfigureBO hospitalConfigureBo = cooperationHospitalConfigureService.getHospitalConfigureById(areaId, hospitalId);
        DepartmentDoctorInfoVO resultVo = BeanUtil.copyProperties(hospitalConfigureBo, DepartmentDoctorInfoVO.class);
        // 2.获取科室配置信息
        DepartmentConfigureBO departmentConfigureBo = cooperationHospitalConfigureService.getDepartmentConfigureById(areaId, hospitalId, departmentId);
        resultVo.setDepartmentId(departmentId);
        resultVo.setDepartmentName(departmentConfigureBo.getName());
        resultVo.setShowCooperationIcon(departmentConfigureBo.getShowCooperationIcon());
        resultVo.setDynamicConfigurationItems(departmentConfigureBo.getDynamicConfigurationItems());
        if (CollectionUtil.isNotEmpty(resultVo.getDynamicConfigurationItems())) {
            resultVo.getDynamicConfigurationItems().sort(Comparator.comparing(DynamicConfigurationBO::getSort).reversed());
        }
        // 3.获取科室下面的所有医生
        List<Long> doctorIds = cooperationHospitalDoctorInfoService.getDoctorIdListFilterByDepartmentId(areaId, hospitalId, departmentId);
        resultVo.setDoctorInfoList(buildDoctorInfoVOListForNew(doctorIds, StringUtils.EMPTY));
        return resultVo;
    }

    @Override
    public List<DoctorInfoVO> getSearchDoctorInfoList(SearchDoctorInfoRequest searchDoctorInfoRequest) {
        Assert.notNull(searchDoctorInfoRequest, "搜索医生的请求信息不能为空");

        //查询医生信息列表搜索
        List<Long> doctorIdList= new ArrayList<>();
        if(Objects.isNull(searchDoctorInfoRequest.getDepartmentId())){
            // 获取合作医院下配置的所有的医生id集合
            List<CooperationHospitalDoctorInfoDO> doctorInfoList= cooperationHospitalDoctorInfoService.getCooperateHospitalDoctorInfoList(searchDoctorInfoRequest.getHospitalId(), searchDoctorInfoRequest.getAreaId());
            if(CollUtil.isNotEmpty(doctorInfoList)){
                doctorIdList = cooperationHospitalDoctorInfoService.getSearchDoctorIdList(doctorInfoList);
            }
        }else{
            //获取科室合作的医生信息列表
            doctorIdList = cooperationHospitalDoctorInfoService.getDoctorIdListFilterByDepartmentId(searchDoctorInfoRequest.getAreaId(), searchDoctorInfoRequest.getHospitalId(), searchDoctorInfoRequest.getDepartmentId());
        }
        return buildDoctorInfoVOListForNew(doctorIdList, searchDoctorInfoRequest.getSearchDoctorKeyWord());
    }

    /**
     * 获取某个区域某个医院下所有的医生id
     *
     * @param areaId     区域id
     * @param hospitalId 医院id
     * @return 医生ucDoctorId
     * @author liuqiuyi
     * @date 2022/12/19 14:00
     */
    @Override
    public List<Long> queryDoctorIdByAreaIdAndHospitalId(Long areaId, Long hospitalId) {
        ImmutablePair<List<Long>, List<Long>> departmentIdsAndDoctorIds = cooperationHospitalDoctorInfoService.getDepartmentIdsAndDoctorIds(areaId, hospitalId,ConfigTypeEnum.TYPE_DEPARTMENT.getCode());
        return buildDoctorInfoVOList(departmentIdsAndDoctorIds.getRight()).stream().map(DoctorInfoVO::getUcUserId).distinct().collect(toList());
    }

    private List<DoctorInfoVO> buildDoctorInfoVOList(List<Long> doctorIds) {
       return buildDoctorInfoVOListForNew(doctorIds, StringUtils.EMPTY);
    }

    /**
     * 根据医生id集合查询医生信息
     * @param doctorIds 医生id集合
     * @param searchDoctorKeyword 搜索关键字
     * @return List<DoctorInfoVO>
     */
    private List<DoctorInfoVO> buildDoctorInfoVOListForNew(List<Long> doctorIds, String searchDoctorKeyword) {
        if (CollectionUtil.isEmpty(doctorIds)) {
            return Lists.newArrayList();
        }

        List<DoctorInfoVO> doctorInfoVOList = doctorMapper.queryCooperationHospitalDoctorInfo(doctorIds);
        if (CollectionUtil.isEmpty(doctorInfoVOList)) {
            return Lists.newArrayList();
        }

        doctorInfoVOList.forEach(doctorInfoVO -> doctorInfoVO.setHeadUrl(fileUrl + DOCTOR_IMAGE_PATH + doctorInfoVO.getHeadUrl()));

        //进行医生信息遍历，并过滤掉符合条件的医生列表
        doctorInfoVOList = getDoctorInfoVOList(searchDoctorKeyword, doctorInfoVOList);

        // 按照入参的顺序组装返回值
        List<DoctorInfoVO> resultList = Lists.newArrayListWithCapacity(doctorInfoVOList.size());
        Map<Long, DoctorInfoVO> doctorIdInfoMap = doctorInfoVOList.stream().collect(toMap(DoctorInfoVO::getDoctorId, dto -> dto, (v1, v2) -> v1));
        doctorIds.forEach(id -> {
            if (doctorIdInfoMap.containsKey(id)) {
                resultList.add(doctorIdInfoMap.get(id));
            }
        });
        return resultList;
    }



    private List<AreaDoctorInfoVO.DepartmentInfoOutlineVO> buildDepartmentInfoList(List<DepartmentConfigureBO> departmentConfigureBOList) {
        List<AreaDoctorInfoVO.DepartmentInfoOutlineVO> departmentInfoList = Lists.newArrayListWithCapacity(departmentConfigureBOList.size());
        departmentConfigureBOList.forEach(departmentConfigureBO -> departmentInfoList.add(BeanUtil.copyProperties(departmentConfigureBO, AreaDoctorInfoVO.DepartmentInfoOutlineVO.class)));
        return departmentInfoList;
    }

    /**
     * 过滤掉符合条件的医生信息列表
     * @param searchDoctorKeyword 搜索医生关键字
     * @param doctorInfoVOList 查询医生列表
     * @return 符合条件的医生列表
     */
    private List<DoctorInfoVO> getDoctorInfoVOList(String searchDoctorKeyword, List<DoctorInfoVO> doctorInfoVOList){
        if (StringUtils.isEmpty(searchDoctorKeyword)){
            return doctorInfoVOList;
        }

        if (CharacterTypeCheckUtil.isChinese(searchDoctorKeyword)) {
            return doctorInfoVOList.stream().filter(doctorInfoVO -> doctorInfoVO.getDoctorName().contains(searchDoctorKeyword)).collect(Collectors.toList());
        }else{
            return doctorInfoVOList.stream().filter(doctorInfoVO -> isMatchDoctorInfo(doctorInfoVO, searchDoctorKeyword)).collect(Collectors.toList());
        }
    }

    /**
     * 查询是否匹配医生的信息
     * @param doctorInfoVO
     * @param searchDoctorKeyWord
     * @return 判断是否匹配医生的信息
     */
    private boolean isMatchDoctorInfo(DoctorInfoVO doctorInfoVO, String searchDoctorKeyWord) {
        if (StringUtils.isEmpty(doctorInfoVO.getDoctorName())) {
            return false;
        }

        String firstPinYin = PinYinNewUtil.getPinYinHeadChar(doctorInfoVO.getDoctorName());
        String fullPinYin = PinYinNewUtil.getPingYin(doctorInfoVO.getDoctorName());
        //检查输入的关键字是否为英文
        if (StringUtils.isNotBlank(firstPinYin) && StringUtils.isNotBlank(fullPinYin)) {
            return firstPinYin.toLowerCase().contains(searchDoctorKeyWord.toLowerCase())
                    || fullPinYin.toLowerCase().contains(searchDoctorKeyWord.toLowerCase())
                    || doctorInfoVO.getDoctorName().contains(searchDoctorKeyWord);
        }
        return false;
    }
}
