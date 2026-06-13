package com.naiterui.ehp.bs.doctor.service.cooperation.hospital.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.response.cooperation.CooperationHospitalDoctorInfoResponse;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.dao.cooperation.hospital.CooperationHospitalConfigureDao;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDoctorInfoDO;
import com.naiterui.ehp.bs.doctor.dto.CooperationInfoDTO;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigureService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2022/12/15 14:48
 */
@Slf4j
@Service
public class CooperationHospitalConfigureServiceImpl extends ServiceImpl<CooperationHospitalConfigureDao, CooperationHospitalConfigureDO> implements CooperationHospitalConfigureService {

    /**
     * 保存或者修改
     *
     * @param cooperationHospitalConfigureDO
     * @author liuqiuyi
     * @date 2022/12/15 18:59
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateConfigureInfo(CooperationHospitalConfigureDO cooperationHospitalConfigureDO) {
        Assert.notNull(cooperationHospitalConfigureDO, "入参不能为空！");

        LambdaQueryWrapper<CooperationHospitalConfigureDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalConfigureDO>()
                .eq(CooperationHospitalConfigureDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CooperationHospitalConfigureDO::getConfigureType, cooperationHospitalConfigureDO.getConfigureType())
                .eq(CooperationHospitalConfigureDO::getAreaId, cooperationHospitalConfigureDO.getAreaId())
                .eq(CooperationHospitalConfigureDO::getHospitalId, cooperationHospitalConfigureDO.getHospitalId())
                .eq(CooperationHospitalConfigureDO::getDepartmentId, cooperationHospitalConfigureDO.getDepartmentId());
        CooperationHospitalConfigureDO selectOne = baseMapper.selectOne(queryWrapper);
        if (Objects.isNull(selectOne)) {
            save(cooperationHospitalConfigureDO);
        } else {
            cooperationHospitalConfigureDO.setVersion(null);
            cooperationHospitalConfigureDO.setCreatedAt(null);
            cooperationHospitalConfigureDO.setCreatedBy(null);
            cooperationHospitalConfigureDO.setId(selectOne.getId());
            updateById(cooperationHospitalConfigureDO);
        }
    }

    /**
     * 根据区域id 和 医院id获取配置信息
     *
     * @param areaId
     * @param hospitalId
     * @author liuqiuyi
     * @date 2022/12/15 15:37
     */
    @Override
    public HospitalConfigureBO getHospitalConfigureById(Long areaId, Long hospitalId) {
        Assert.notNull(areaId, "区域id不能为空");
        Assert.notNull(hospitalId, "医院id不能为空");

        LambdaQueryWrapper<CooperationHospitalConfigureDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalConfigureDO>()
                .eq(CooperationHospitalConfigureDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CooperationHospitalConfigureDO::getConfigureType, 0)
                .eq(CooperationHospitalConfigureDO::getAreaId, areaId)
                .eq(CooperationHospitalConfigureDO::getHospitalId, hospitalId);

        return Optional.ofNullable(baseMapper.selectOne(queryWrapper))
                .map(cooperationHospitalConfigureDO -> JSONUtil.toBean(cooperationHospitalConfigureDO.getConfigureStr(), HospitalConfigureBO.class))
                .orElseThrow(() -> new BusinessException("配置信息不存在，请检查！"));
    }


    /**
     * 获取部门的配置信息
     *
     * @param areaId
     * @param hospitalId
     * @param departmentIds
     * @author liuqiuyi
     * @date 2022/12/15 16:23
     */
    @Override
    public List<DepartmentConfigureBO> getDepartmentConfigureByIds(Long areaId, Long hospitalId, List<Long> departmentIds) {
        Assert.notNull(areaId, "区域id不能为空");
        Assert.notNull(hospitalId, "医院id不能为空");
        Assert.isTrue(CollectionUtil.isNotEmpty(departmentIds), "科室id不能为空");

        LambdaQueryWrapper<CooperationHospitalConfigureDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalConfigureDO>()
                .eq(CooperationHospitalConfigureDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CooperationHospitalConfigureDO::getConfigureType, 1)
                .eq(CooperationHospitalConfigureDO::getAreaId, areaId)
                .eq(CooperationHospitalConfigureDO::getHospitalId, hospitalId)
                .in(CooperationHospitalConfigureDO::getDepartmentId, departmentIds);

        List<CooperationHospitalConfigureDO> hospitalDepartmentList = Optional.ofNullable(baseMapper.selectList(queryWrapper)).orElseThrow(() -> new BusinessException("配置信息不存在，请检查！"));
        //按照原顺序排序
        Map<Long, CooperationHospitalConfigureDO> departMap = hospitalDepartmentList.stream().collect(Collectors.toMap(CooperationHospitalConfigureDO::getDepartmentId, Function.identity()));
        List<CooperationHospitalConfigureDO> sortedHospitalDepartmentList = new ArrayList<>();
        departmentIds.forEach(d -> sortedHospitalDepartmentList.add(departMap.get(d)));
        // 转换数据
        List<DepartmentConfigureBO> resultList = Lists.newArrayListWithCapacity(sortedHospitalDepartmentList.size());
        sortedHospitalDepartmentList.forEach(cooperationHospitalConfigureDO -> resultList.add(JSONUtil.toBean(cooperationHospitalConfigureDO.getConfigureStr(), DepartmentConfigureBO.class)));
        // 按照优先级排序
        resultList.sort(Comparator.comparing(DepartmentConfigureBO::getSort, Comparator.nullsLast(Integer::compareTo)).reversed());
        return resultList;
    }

    /**
     * 获取部门的配置信息
     *
     * @param areaId
     * @param hospitalId
     * @param departmentId
     * @author liuqiuyi
     * @date 2022/12/15 16:23
     */
    @Override
    public DepartmentConfigureBO getDepartmentConfigureById(Long areaId, Long hospitalId, Long departmentId) {
        List<DepartmentConfigureBO> configureBOList = getDepartmentConfigureByIds(areaId, hospitalId, Lists.newArrayList(departmentId));
        return CollectionUtil.isEmpty(configureBOList) ? new DepartmentConfigureBO() : configureBOList.get(0);
    }

    @Override
    public MutablePair<List<HospitalConfigureBO>, List<DepartmentConfigureBO>> getByHospitalNameOrDepartmentNameOrOfficialAccountName(String hospitalName, String departmentName, String officialAccountName) {
        List<CooperationHospitalConfigureDO> cooperationHospitalConfigureDoList = this.lambdaQuery().eq(CooperationHospitalConfigureDO::getDelFlag, YesNoEnum.NO.getValue()).list();

        cooperationHospitalConfigureDoList = Optional.ofNullable(cooperationHospitalConfigureDoList).orElse(new ArrayList<>());

        //医院
        List<HospitalConfigureBO> hospitalConfigureBoList = cooperationHospitalConfigureDoList.stream().filter(cooperationHospitalConfigureDO -> Objects.equals(cooperationHospitalConfigureDO.getConfigureType(), ConfigTypeEnum.TYPE_HOSPITAL.getCode()))
                .map(cooperationHospitalConfigureDO -> JSON.parseObject(cooperationHospitalConfigureDO.getConfigureStr(), HospitalConfigureBO.class))
                .filter(hospitalConfigureBO -> {
                    if (CharSequenceUtil.isBlank(hospitalName) && CharSequenceUtil.isBlank(officialAccountName)) {
                        return true;
                    }
                    if (CharSequenceUtil.isNotBlank((hospitalName)) && CharSequenceUtil.isNotBlank(hospitalConfigureBO.getHospitalName()) && hospitalConfigureBO.getHospitalName().contains(hospitalName)) {
                        return true;
                    }
                    return CharSequenceUtil.isNotBlank(officialAccountName) && CharSequenceUtil.isNotBlank(hospitalConfigureBO.getOfficialAccountName()) && hospitalConfigureBO.getOfficialAccountName().contains(officialAccountName);
                })
                .collect(Collectors.toList());

        //科室
        List<Long> hospitalIdList = cooperationHospitalConfigureDoList.stream().filter(cooperationHospitalConfigureDO -> Objects.equals(cooperationHospitalConfigureDO.getConfigureType(), ConfigTypeEnum.TYPE_HOSPITAL.getCode()))
                .map(cooperationHospitalConfigureDO -> JSON.parseObject(cooperationHospitalConfigureDO.getConfigureStr(), HospitalConfigureBO.class))
                .filter(hospitalConfigureBO -> CharSequenceUtil.isBlank(hospitalName) || CharSequenceUtil.isNotBlank(hospitalConfigureBO.getHospitalName()) && hospitalConfigureBO.getHospitalName().contains(hospitalName))
                .map(HospitalConfigureBO::getHospitalId)
                .collect(Collectors.toList());
        List<DepartmentConfigureBO> departmentConfigureBoList = cooperationHospitalConfigureDoList.stream().filter(cooperationHospitalConfigureDO -> Objects.equals(cooperationHospitalConfigureDO.getConfigureType(), ConfigTypeEnum.TYPE_DEPARTMENT.getCode()))
                .map(cooperationHospitalConfigureDO -> {
                    DepartmentConfigureBO departmentConfigureBO = JSON.parseObject(cooperationHospitalConfigureDO.getConfigureStr(), DepartmentConfigureBO.class);
                    departmentConfigureBO.setHospitalId(cooperationHospitalConfigureDO.getHospitalId());
                    return departmentConfigureBO;
                }).filter(departmentConfigureBO -> {
                    if (CharSequenceUtil.isBlank(hospitalName) && CharSequenceUtil.isBlank(departmentName) && CharSequenceUtil.isBlank(officialAccountName)) {
                        return true;
                    }
                    if (CharSequenceUtil.isNotBlank(hospitalName) && hospitalIdList.contains(departmentConfigureBO.getHospitalId())) {
                        return true;
                    }
                    if (CharSequenceUtil.isNotBlank(departmentName) && CharSequenceUtil.isNotBlank(departmentConfigureBO.getName()) && departmentConfigureBO.getName().contains(departmentName)) {
                        return true;
                    }
                    return CharSequenceUtil.isNotBlank(officialAccountName) && CharSequenceUtil.isNotBlank(departmentConfigureBO.getOfficialAccountName()) && departmentConfigureBO.getOfficialAccountName().contains(officialAccountName);
                })
                .collect(Collectors.toList());
        return MutablePair.of(hospitalConfigureBoList, departmentConfigureBoList);
    }

    @Override
    public List<HospitalConfigureBO> getHospitalConfigureByIdList(List<Long> hospitalIdList, Integer configureType) {
        if (CollUtil.isEmpty(hospitalIdList)) {
            return Collections.emptyList();
        }
        List<CooperationHospitalConfigureDO> cooperationHospitalConfigureDoList = this.lambdaQuery().eq(CooperationHospitalConfigureDO::getConfigureType, configureType)
                .in(CooperationHospitalConfigureDO::getHospitalId, hospitalIdList)
                .eq(CooperationHospitalConfigureDO::getDelFlag, DelFlagEnum.NO.getValue()).list();
        cooperationHospitalConfigureDoList = Optional.ofNullable(cooperationHospitalConfigureDoList).orElse(Collections.emptyList());
        return cooperationHospitalConfigureDoList.stream().map(cooperationHospitalConfigureDO -> JSON.parseObject(cooperationHospitalConfigureDO.getConfigureStr(), HospitalConfigureBO.class)).collect(Collectors.toList());
    }

    @Override
    public List<CooperationHospitalConfigureDO> findByHospitalIdAndConfigureType(Long hospitalId, Integer configureType) {
        LambdaQueryWrapper<CooperationHospitalConfigureDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalConfigureDO>()
                .eq(CooperationHospitalConfigureDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CooperationHospitalConfigureDO::getConfigureType, configureType)
                .eq(CooperationHospitalConfigureDO::getHospitalId, hospitalId);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<CooperationHospitalConfigureDO> getHospitalAndConfigureList(List<Long> hospitalIdList, Integer configureType) {
        LambdaQueryWrapper<CooperationHospitalConfigureDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalConfigureDO>()
                .eq(CooperationHospitalConfigureDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CooperationHospitalConfigureDO::getConfigureType, configureType)
                .in(CooperationHospitalConfigureDO::getHospitalId, hospitalIdList);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<CooperationHospitalConfigureDO> getHospitalAndConfigureList(Long hospitalId, Long departmentId) {
        LambdaQueryWrapper<CooperationHospitalConfigureDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalConfigureDO>()
                .eq(CooperationHospitalConfigureDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CooperationHospitalConfigureDO::getDepartmentId, departmentId)
                .in(CooperationHospitalConfigureDO::getHospitalId, hospitalId);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        LambdaUpdateWrapper<CooperationHospitalConfigureDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(CooperationHospitalConfigureDO::getId, ids)
                .set(CooperationHospitalConfigureDO::getDelFlag, DelFlagEnum.YES.getValue());
        this.update(updateWrapper);
    }

    @Override
    public List<CooperationHospitalConfigureDO> getByHospitalId(Long hospitalId) {
        LambdaQueryWrapper<CooperationHospitalConfigureDO> queryWrapper = new LambdaQueryWrapper<CooperationHospitalConfigureDO>()
                .eq(CooperationHospitalConfigureDO::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CooperationHospitalConfigureDO::getHospitalId, hospitalId);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<CooperationInfoDTO> getCooperationInfoByDoctorId(Long doctorId) {
        return baseMapper.getCooperationInfoByDoctorId(doctorId);
    }

    @Override
    public CooperationHospitalDoctorInfoDO getCooperationHospitalDoctorInfoInfoByDoctorId(Long doctorId) {
        return baseMapper.getCooperationHospitalDoctorInfoInfoByDoctorId(doctorId);
    }
}
