package com.naiterui.ehp.bs.doctor.service.cooperation.hospital.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.vo.doctor.CooperationDoctorlVO;
import com.drstrong.health.common.vo.doctor.CooperationHospitalVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.ConfigPageDoctorBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.constants.DoctorConstants;
import com.naiterui.ehp.bs.doctor.dao.cooperation.hospital.CooperationHospitalDoctorInfoDao;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDoctorInfoDO;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.SaveConfigureInfoRequest;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigureService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalDoctorInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 合作医院医生信息
 *
 * @author liuqiuyi
 * @date 2022/12/15 14:58
 */
@Slf4j
@Service
public class CooperationHospitalDoctorInfoServiceImpl extends ServiceImpl<CooperationHospitalDoctorInfoDao, CooperationHospitalDoctorInfoDO> implements CooperationHospitalDoctorInfoService {


    /**
     * 历史数据未迁移处理的医院
     */
    private static final List<Long> HISTORY_HOSPITAL_ID_LIST = Lists.newArrayList(6L, 14L, 16L, 2L, 30L, 1L,18L);
    @Resource
    private CooperationHospitalConfigService cooperationHospitalConfigService;
    @Resource
    private CooperationHospitalConfigureService cooperationHospitalConfigureService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateDoctorInfo(CooperationHospitalDoctorInfoDO cooperationHospitalDoctorInfoDO) {
        Assert.notNull(cooperationHospitalDoctorInfoDO, "保存入参不能为空");

        LambdaQueryWrapper<CooperationHospitalDoctorInfoDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalDoctorInfoDO>()
                .eq(CooperationHospitalDoctorInfoDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CooperationHospitalDoctorInfoDO::getAreaId, cooperationHospitalDoctorInfoDO.getAreaId())
                .eq(CooperationHospitalDoctorInfoDO::getHospitalId, cooperationHospitalDoctorInfoDO.getHospitalId());

        CooperationHospitalDoctorInfoDO selectDoctorInfoDO = baseMapper.selectOne(queryWrapper);
        if (Objects.isNull(selectDoctorInfoDO)) {
            save(cooperationHospitalDoctorInfoDO);
        } else {
            cooperationHospitalDoctorInfoDO.setVersion(null);
            cooperationHospitalDoctorInfoDO.setCreatedAt(null);
            cooperationHospitalDoctorInfoDO.setCreatedBy(null);
            cooperationHospitalDoctorInfoDO.setId(selectDoctorInfoDO.getId());
            updateById(cooperationHospitalDoctorInfoDO);
        }
    }

    /**
     * 根据区域id和医院id，获取配置的科室id和医生id
     *
     * @param areaId
     * @param hospitalId
     * @author liuqiuyi
     * @date 2022/12/15 16:03
     */
    @Override
    public ImmutablePair<List<Long>, List<Long>> getDepartmentIdsAndDoctorIds(Long areaId, Long hospitalId, Integer configType) {
        return Optional.ofNullable(queryByAreaIdAndHospitalId(areaId, hospitalId)).map(cooperationHospitalDoctorInfoDO -> {
            // 获取所有的部门id
            List<Long> departmentIdList = JSONUtil.toList(cooperationHospitalDoctorInfoDO.getDepartmentIdStr(), Long.class);
            // 获取所有的医生信息，并按照优先级进行排序
            List<Long> doctorIdList = this.getDoctorIdFromConfigType(configType, cooperationHospitalDoctorInfoDO);
            return ImmutablePair.of(departmentIdList, doctorIdList);
        }).orElseThrow(() -> new BusinessException("未找到配置项信息，请检查配置！"));
    }

    private List<Long> getDoctorIdFromConfigType(Integer configType, CooperationHospitalDoctorInfoDO cooperationHospitalDoctorInfoDO) {
        Long hospitalId = cooperationHospitalDoctorInfoDO.getHospitalId();
        if(ConfigTypeEnum.TYPE_HOSPITAL.getCode().equals(configType) && !HISTORY_HOSPITAL_ID_LIST.contains(hospitalId)){
            CooperationHospitalConfigDO cooperationHospitalConfigDO = cooperationHospitalConfigService.getByHospitalIdNotContainPersonalConfig(hospitalId);
            return Optional.ofNullable(JSONUtil.toList(cooperationHospitalConfigDO.getConfigStr(), ConfigPageDoctorBO.class)).orElse(Lists.newArrayList())
                    .stream().map(ConfigPageDoctorBO::getDoctorId).collect(Collectors.toList());
        }else {
            return Optional.ofNullable(JSONUtil.toList(cooperationHospitalDoctorInfoDO.getDoctorIdStr(), SaveConfigureInfoRequest.DoctorBaseInfoRequest.class)).orElse(Lists.newArrayList())
                    .stream().sorted(Comparator.comparing(SaveConfigureInfoRequest.DoctorBaseInfoRequest::getGlobalSort, Comparator.nullsLast(Integer::compareTo)).reversed())
                    .map(SaveConfigureInfoRequest.DoctorBaseInfoRequest::getDoctorId)
                    .collect(Collectors.toList());
        }
    }

    private CooperationHospitalDoctorInfoDO queryByAreaIdAndHospitalId(Long areaId, Long hospitalId) {
        Assert.notNull(areaId, "区域id不能为空");
        Assert.notNull(hospitalId, "医院id不能为空");

        LambdaQueryWrapper<CooperationHospitalDoctorInfoDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalDoctorInfoDO>()
                .eq(CooperationHospitalDoctorInfoDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CooperationHospitalDoctorInfoDO::getAreaId, areaId)
                .eq(CooperationHospitalDoctorInfoDO::getHospitalId, hospitalId);
        return baseMapper.selectOne(queryWrapper);
    }

    /**
     * 获取医生id，根据部门id进行筛选
     *
     * @param areaId
     * @param hospitalId
     * @param departmentId
     * @author liuqiuyi
     * @date 2022/12/16 15:17
     */
    @Override
    public List<Long> getDoctorIdListFilterByDepartmentId(Long areaId, Long hospitalId, Long departmentId) {
        return Optional.ofNullable(queryByAreaIdAndHospitalId(areaId, hospitalId)).map(cooperationHospitalDoctorInfoDO ->
                Optional.ofNullable(JSONUtil.toList(cooperationHospitalDoctorInfoDO.getDoctorIdStr(), SaveConfigureInfoRequest.DoctorBaseInfoRequest.class)).orElse(Lists.newArrayList())
                        .stream().filter(doctorBaseInfoRequest -> Objects.equals(doctorBaseInfoRequest.getDepartmentId(), departmentId))
                        .sorted(Comparator.comparing(SaveConfigureInfoRequest.DoctorBaseInfoRequest::getSort, Comparator.nullsLast(Integer::compareTo)).reversed())
                        .map(SaveConfigureInfoRequest.DoctorBaseInfoRequest::getDoctorId)
                        .collect(Collectors.toList()))
                .orElse(Lists.newArrayList());
    }

    @Override
    public List<Long> getSearchDoctorIdList(List<CooperationHospitalDoctorInfoDO> doctorInfoList){
        if(CollectionUtil.isEmpty(doctorInfoList)){
            return Lists.newArrayList();
        }

        List<Long> doctorIdAllList = Lists.newArrayList();
        doctorInfoList.stream().forEach(doctorInfo-> {
            List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoRequestList = JSONUtil.toList(doctorInfo.getDoctorIdStr(), SaveConfigureInfoRequest.DoctorBaseInfoRequest.class);
            List<Long> tempDoctorIdList = doctorBaseInfoRequestList.stream().sorted(Comparator.comparing(SaveConfigureInfoRequest.DoctorBaseInfoRequest::getSort, Comparator.nullsLast(Integer::compareTo)).reversed())
                    .map(SaveConfigureInfoRequest.DoctorBaseInfoRequest::getDoctorId)
                    .collect(Collectors.toList());
            doctorIdAllList.addAll(tempDoctorIdList);
        });
        return doctorIdAllList;
    }

    /**
     * 根据医院id集合，批量获取配置信息
     * @param hospitalIds
     * @return
     */
    @Override
    public List<CooperationHospitalDoctorInfoDO> findByHospitalIds(Set<Long> hospitalIds) {
        LambdaQueryWrapper<CooperationHospitalDoctorInfoDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalDoctorInfoDO>()
                .eq(CooperationHospitalDoctorInfoDO::getDelFlag, DelFlagEnum.NO.getValue())
                .in(CooperationHospitalDoctorInfoDO::getHospitalId, hospitalIds);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<CooperationHospitalDoctorInfoDO> getCooperateHospitalDoctorInfoList(Long hospitalId, Long areaId) {
        LambdaQueryWrapper<CooperationHospitalDoctorInfoDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalDoctorInfoDO>()
                .eq(CooperationHospitalDoctorInfoDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CooperationHospitalDoctorInfoDO::getHospitalId, hospitalId)
                .eq(CooperationHospitalDoctorInfoDO::getAreaId, areaId);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public CooperationHospitalVO queryCooperationHospitalDepartment(Long hospitalId, Long doctorId) {
        //获取医院ID
        CooperationHospitalConfigDO cooperationHospitalConfigDO = cooperationHospitalConfigService.getByRealHospitalIdNotContainPersonalConfig(hospitalId);
        if (Objects.isNull(cooperationHospitalConfigDO)) {
            return null;
        }
        //获取医生信息
        List<CooperationHospitalDoctorInfoDO> cooperationHospitalDoctorInfoDOS = this.findByHospitalIds(Collections.singleton(cooperationHospitalConfigDO.getHospitalId()));
        if (CollUtil.isEmpty(cooperationHospitalDoctorInfoDOS)) {
            return null;
        }
        List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoRequests = JSONUtil.toList(cooperationHospitalDoctorInfoDOS.get(0).getDoctorIdStr(), SaveConfigureInfoRequest.DoctorBaseInfoRequest.class);
        if (CollectionUtil.isEmpty(doctorBaseInfoRequests)) {
            return null;
        }
        List<CooperationHospitalVO> list = doctorBaseInfoRequests.stream().filter(doctorBaseInfoRequest -> doctorBaseInfoRequest.getDoctorId().equals(doctorId)).map(doctor -> {
            CooperationHospitalVO cooperationHospitalVO = new CooperationHospitalVO();
            cooperationHospitalVO.setDepartmentId(doctor.getDepartmentId());
            cooperationHospitalVO.setDepartmentName(doctor.getDepartmentName());
            return cooperationHospitalVO;
        }).collect(Collectors.toList());
        return CollectionUtil.isNotEmpty(list) ? list.get(0) : null;
    }

    @Override
    public List<CooperationHospitalVO> queryCooperationDepartmentList(Long hospitalId) {
        //获取医院ID
        CooperationHospitalConfigDO cooperationHospitalConfigDO = cooperationHospitalConfigService.getByRealHospitalIdNotContainPersonalConfig(hospitalId);
        if (Objects.isNull(cooperationHospitalConfigDO) || Objects.isNull(cooperationHospitalConfigDO.getHospitalId())) {
            return null;
        }
        //查询科室信息
        List<CooperationHospitalConfigureDO> departmentConfigureDOS = cooperationHospitalConfigureService.list(getQueryWrapper(cooperationHospitalConfigDO.getHospitalId()));
        if (CollUtil.isEmpty(departmentConfigureDOS)) {
            return null;
        }
        List<DepartmentConfigBO> departmentConfigBOS = departmentConfigureDOS.stream().map(d -> JSONUtil.toBean(d.getConfigureStr(), DepartmentConfigBO.class)).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(departmentConfigBOS)) {
            return null;
        }
        return departmentConfigBOS.stream().map(depart -> {
            CooperationHospitalVO cooperationHospitalVO = new CooperationHospitalVO();
            cooperationHospitalVO.setDepartmentId(depart.getId());
            cooperationHospitalVO.setDepartmentName(depart.getName());
            return cooperationHospitalVO;
        }).collect(Collectors.toList());
    }

    @Override
    public List<CooperationDoctorlVO> queryCooperationDoctorList(Long hospitalId, Long departmentId) {
        //获取医院ID
        CooperationHospitalConfigDO cooperationHospitalConfigDO = cooperationHospitalConfigService.getByRealHospitalIdNotContainPersonalConfig(hospitalId);
        if (Objects.isNull(cooperationHospitalConfigDO)) {
            return null;
        }
        //获取医生信息
        List<CooperationHospitalDoctorInfoDO> cooperationHospitalDoctorInfoDOS = this.findByHospitalIds(Collections.singleton(cooperationHospitalConfigDO.getHospitalId()));
        if (CollUtil.isEmpty(cooperationHospitalDoctorInfoDOS)) {
            return null;
        }
        List<SaveConfigureInfoRequest.DoctorBaseInfoRequest> doctorBaseInfoRequests = JSONUtil.toList(cooperationHospitalDoctorInfoDOS.get(0).getDoctorIdStr(), SaveConfigureInfoRequest.DoctorBaseInfoRequest.class);
        if (CollectionUtil.isEmpty(doctorBaseInfoRequests)) {
            return null;
        }
        return doctorBaseInfoRequests.stream().filter(doctorBaseInfoRequest -> departmentId.equals(doctorBaseInfoRequest.getDepartmentId())).map(doctor -> {
            CooperationDoctorlVO cooperationDoctorlVO = new CooperationDoctorlVO();
            cooperationDoctorlVO.setDoctorId(doctor.getDoctorId());
            cooperationDoctorlVO.setDoctorName(doctor.getDoctorName());
            return cooperationDoctorlVO;
        }).collect(Collectors.toList());
    }

    private LambdaQueryWrapper<CooperationHospitalConfigureDO> getQueryWrapper(Long hospitalId) {
        return new LambdaQueryWrapper<CooperationHospitalConfigureDO>()
                .eq(CooperationHospitalConfigureDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CooperationHospitalConfigureDO::getHospitalId, hospitalId)
                .eq(CooperationHospitalConfigureDO::getConfigureType, ConfigTypeEnum.TYPE_DEPARTMENT.getCode());
    }

}
