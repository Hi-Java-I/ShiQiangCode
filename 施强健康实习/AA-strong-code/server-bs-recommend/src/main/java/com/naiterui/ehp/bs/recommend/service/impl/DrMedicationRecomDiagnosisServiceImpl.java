package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.PatientDiagnosisInfoVO;
import com.drstrong.health.common.vo.team.DoctorTeamPatientResponse;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bo.AddRecomDiagnosisBO;
import com.naiterui.ehp.bs.recommend.bo.DrMedicationRecomInfoBO;
import com.naiterui.ehp.bs.recommend.mapper.DrMedicationRecomDiagnosisMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.PatientFacadePlus;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomDiagnosisService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class DrMedicationRecomDiagnosisServiceImpl extends ServiceImpl<DrMedicationRecomDiagnosisMapper
        , DrMedicationRecomDiagnosis> implements IDrMedicationRecomDiagnosisService {

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Override
    public List<DrMedicationRecomDiagnosis> listByPresIdAndType(Long presOfflineId, int presType) {
        return this.list(Wrappers.<DrMedicationRecomDiagnosis>lambdaQuery()
                .eq(DrMedicationRecomDiagnosis::getPrescriptionType, presType)
                .eq(DrMedicationRecomDiagnosis::getRecommendId, presOfflineId));
    }

    @Override
    public List<DrMedicationRecomDiagnosis> listByPresIdsAndType(Collection<Long> recommendIds, int presType) {
        if (CollUtil.isEmpty(recommendIds)) {
            return Lists.newArrayList();
        }
        return this.list(Wrappers.<DrMedicationRecomDiagnosis>lambdaQuery()
                .eq(DrMedicationRecomDiagnosis::getPrescriptionType, presType)
                .in(DrMedicationRecomDiagnosis::getRecommendId, recommendIds)
                .select(DrMedicationRecomDiagnosis::getId, DrMedicationRecomDiagnosis::getDiagnosisId,
                        DrMedicationRecomDiagnosis::getName, DrMedicationRecomDiagnosis::getRemark,
                        DrMedicationRecomDiagnosis::getRecommendId, DrMedicationRecomDiagnosis::getDiagnosisType));
    }

    @Override
    public boolean batchSaveRecommendDiagnosis(List<AddRecomDiagnosisBO> diagnosisList) {
        if (CollUtil.isEmpty(diagnosisList)) {
            return false;
        }
        List<DrMedicationRecomDiagnosis> recomDiagnosisList = BeanUtil.copyToList(diagnosisList, DrMedicationRecomDiagnosis.class);
        return this.saveBatch(recomDiagnosisList);
    }

    @Override
    public List<DrMedicationRecomDiagnosis> listDiagnosisBySerialNumber(List<String> instanceSns) {
        return this.baseMapper.listDiagnosisBySerialNumber(instanceSns);
    }

    @Override
    public Map<String, List<DrMedicationRecomInfoBO>> mapDiagnosisBySerialNumbers(List<String> instanceSns) {
        List<DrMedicationRecomInfoBO> drMedicationRecomInfoBOS = this.baseMapper.listDiagnosisBySerialNumbers(instanceSns);
        // 分组
        return drMedicationRecomInfoBOS.stream().collect(Collectors.groupingBy(DrMedicationRecomInfoBO::getSerialNumber));
    }

    @Override
    public PatientDiagnosisInfoVO getLastPatientDiagnosisInfoByUcPatientId(Long ucPatientId) {

        PatientDiagnosisInfoVO patientDiagnosisInfoVO = this.baseMapper.getLastPatientDiagnosisInfoByUcPatientId(ucPatientId);
        if(ObjectUtil.isNull(patientDiagnosisInfoVO)){
            return new PatientDiagnosisInfoVO();
        }

        if (ObjectUtil.isNotNull(patientDiagnosisInfoVO)) {
            String idCard = patientDiagnosisInfoVO.getIdCard();
            if (StrUtil.isNotEmpty(idCard)) {
                Integer age = DoctorTeamPatientResponse.getAgeFromIdCard(idCard);
                patientDiagnosisInfoVO.setAge(age);
            }
        }

        MedicationRecom medicationRecom = drMedicationRecomService.getLastRecomIdByUcPatientId(ucPatientId);
        if (ObjectUtil.isNull(medicationRecom)) {
            return patientDiagnosisInfoVO;
        }
        List<DrMedicationRecomDiagnosis> drMedicationRecomDiagnoses = listByPresIdAndType(medicationRecom.getId(), PrescriptionConstant.PRES_ONLINE);
        if (CollUtil.isEmpty(drMedicationRecomDiagnoses)) {
            return patientDiagnosisInfoVO;
        }
        patientDiagnosisInfoVO.setLastDiagnosis(drMedicationRecomDiagnoses.stream().map(DrMedicationRecomDiagnosis::getName).collect(Collectors.joining(",")));
        patientDiagnosisInfoVO.setLastDiagnosisTime(DateUtil.parseDateToString(medicationRecom.getCreatedAt(), DateUtil.DATE_TIME_FORMAT));
        return patientDiagnosisInfoVO;
    }

    @Override
    public List<DiagnosisVO> queryDiagnosisVOByInstanceIdList(List<Long> instanceSnList) {
        if (CollUtil.isEmpty(instanceSnList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<DrMedicationRecomDiagnosis> wrapper = Wrappers.<DrMedicationRecomDiagnosis>lambdaQuery()
                .in(DrMedicationRecomDiagnosis::getRecommendId, instanceSnList);
        List<DrMedicationRecomDiagnosis> list = this.list(wrapper);
        if (CollectionUtil.isEmpty(list)) {
            return Lists.newArrayList();
        }
        List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
        list.forEach(l -> {
            diagnosisVOList.add(new DiagnosisVO(l.getDiagnosisId(), l.getName(), "", "", l.getDiagnosisType()));
        });
        return diagnosisVOList;
    }
}