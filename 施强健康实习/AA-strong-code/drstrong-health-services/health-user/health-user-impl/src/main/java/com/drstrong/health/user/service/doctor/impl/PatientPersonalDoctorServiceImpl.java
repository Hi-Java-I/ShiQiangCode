package com.drstrong.health.user.service.doctor.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.UcBindDoctorInfoDTO;
import com.drstrong.health.user.entity.PatientPersonalDoctor;
import com.drstrong.health.user.dao.PatientPersonalDoctorDao;
import com.drstrong.health.user.enums.HisDockingStatus;
import com.drstrong.health.user.service.doctor.IPatientPersonalDoctorService;
import com.drstrong.health.user.utils.DateUtils;
import com.drstrong.health.user.utils.JsonUtils;
import com.drstrong.health.user.vo.patientpersiondoctor.PatientPersonDoctorVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 私人医生记录。患者扫医生二维码后申请该医生为自己的私人医生时，记录该数据。患者端获取私人医生列表、医生端获取患者列表、后 服务实现类
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-12
 */
@Service
public class PatientPersonalDoctorServiceImpl extends ServiceImpl<PatientPersonalDoctorDao, PatientPersonalDoctor>
        implements IPatientPersonalDoctorService {


    @Resource
    PatientPersonalDoctorDao patientPersonalDoctorDao;

    @Override
    public PatientPersonalDoctorDTO selectDoctorAndPatientRelation(Long ucPatientId, Long ucDoctorId) {
        List<PatientPersonalDoctor> personalDoctors = this
                .list(Wrappers.<PatientPersonalDoctor>lambdaQuery()
                        .eq(PatientPersonalDoctor::getUcDoctorId, ucDoctorId)
                        .eq(PatientPersonalDoctor::getUcPatientId, ucPatientId)
                        .orderByDesc(PatientPersonalDoctor::getCreateAt));
        if (CollectionUtil.isNotEmpty(personalDoctors)){
            PatientPersonalDoctorDTO patientPersonalDoctorDTO = new PatientPersonalDoctorDTO();
            BeanUtil.copyProperties(personalDoctors.get(0), patientPersonalDoctorDTO);
            return patientPersonalDoctorDTO;
        }
        return null;
    }


    @Override
    public UcBindDoctorInfoDTO selectDoctorAndPatientRelationSource(Long ucPatientId, Integer page, Integer size) {
        return null;
    }

    @Override
    public List<PatientPersonalDoctorDTO> selectPatientBindingUnConsult(LocalDateTime createTime) {
        if (Objects.isNull(createTime)) {
            return new ArrayList<>();
        }
        Date startDate = DateUtils.getLocalDateDayStartConvertToDate(createTime.toLocalDate());
        Date endDate = DateUtils.getLocalDateDayEndConvertToDate(createTime.toLocalDate());
        List<PatientPersonalDoctor> bindingUnConsultList = patientPersonalDoctorDao.selectPatientBindingUnConsult(startDate, endDate);
        if (CollectionUtils.isEmpty(bindingUnConsultList)) {
            return new ArrayList<>();
        }
        List<PatientPersonalDoctorDTO> collect = bindingUnConsultList.stream().map(x -> BeanUtil.toBean(x, PatientPersonalDoctorDTO.class)).collect(Collectors.toList());
        for (PatientPersonalDoctorDTO dto : collect) {
            dto.setId(dto.getUcDoctorId().toString());
        }
        return collect;
    }

    @Override
    public List<PatientPersonalDoctorDTO> selectPatientBindingByUcPatientIds(List<Long> ucPatientIds) {
        if (CollectionUtils.isEmpty(ucPatientIds)){
            return new ArrayList<>();
        }
        List<PatientPersonalDoctor> bindingUnConsultList = patientPersonalDoctorDao.selectPatientBindingByUcPatientIds(ucPatientIds);
        if (CollectionUtils.isEmpty(bindingUnConsultList)){
            return new ArrayList<>();
        }
        return bindingUnConsultList.stream().map(x -> BeanUtil.toBean(x, PatientPersonalDoctorDTO.class)).collect(Collectors.toList());
    }

    @Override
    public Map<Long, List<PatientPersonalDoctorDTO>> checkBindByUcPatientIds(List<Long> ucPatientIdList) {
        if (CollectionUtil.isEmpty(ucPatientIdList)){
            return Maps.newHashMap();
        }
        List<PatientPersonalDoctor> bindingRecords = patientPersonalDoctorDao.selectPatientBindingByUcPatientIds(ucPatientIdList);
        if (CollectionUtils.isEmpty(bindingRecords)) {
            return ucPatientIdList.stream()
                    .collect(Collectors.toMap(id -> id, id -> Collections.emptyList()));
        }

        // 按 ucPatientId 分组，天然支持一个 ID 对应多个记录
        Map<Long, List<PatientPersonalDoctor>> groupedRecords = bindingRecords.stream()
                .collect(Collectors.groupingBy(PatientPersonalDoctor::getUcPatientId));

        // 构建结果：存在记录则转换列表，否则返回空列表
        return ucPatientIdList.stream()
                .collect(Collectors.toMap(
                        id -> id,
                        id -> groupedRecords.getOrDefault(id, Collections.emptyList())
                                .stream()
                                .map(record -> BeanUtil.toBean(record, PatientPersonalDoctorDTO.class))
                                .collect(Collectors.toList())
                ));
    }

    @Override
    public List<PatientPersonDoctorVO> queryPatientPersonAuthList(Long ucPatientId, Long ucDoctorId) {
        if (Objects.isNull(ucPatientId)) {
            return Lists.newArrayList();
        }
        // 获取患者绑定的医生
        List<PatientPersonalDoctor> list = getPatientPersonalDoctors(ucPatientId, ucDoctorId);
        if (CollectionUtil.isEmpty(list)) {
            return Lists.newArrayList();
        }
        return buildPatientPersionDoctorList(list);
    }

    private List<PatientPersonDoctorVO> buildPatientPersionDoctorList(List<PatientPersonalDoctor> list) {
        return list.stream().map(item -> {
            PatientPersonDoctorVO patientPersonalDoctor = new PatientPersonDoctorVO();
            patientPersonalDoctor.setUcPatientId(item.getUcPatientId());
            patientPersonalDoctor.setUcDoctorId(item.getUcDoctorId());
            return patientPersonalDoctor;
        }).collect(Collectors.toList());
    }

    private List<PatientPersonalDoctor> getPatientPersonalDoctors(Long ucPatientId, Long ucDoctorId) {
        return this.lambdaQuery()
                .eq(PatientPersonalDoctor::getUcPatientId, ucPatientId)
                .eq(Objects.nonNull(ucDoctorId), PatientPersonalDoctor::getUcDoctorId, ucDoctorId)
                .eq(PatientPersonalDoctor::getRelationFlag, 0)
                .list();
    }
}
