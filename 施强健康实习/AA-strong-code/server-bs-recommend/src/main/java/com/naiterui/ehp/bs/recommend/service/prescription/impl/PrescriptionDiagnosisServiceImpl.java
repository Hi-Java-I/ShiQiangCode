package com.naiterui.ehp.bs.recommend.service.prescription.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.prescription.CommonDiagnosisDTO;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionDiagnosisEntity;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionDiagnosisMapper;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionDiagnosisService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 处方关联诊断表 服务实现类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-12
 */
@Service
public class PrescriptionDiagnosisServiceImpl extends ServiceImpl<PrescriptionDiagnosisMapper, PrescriptionDiagnosisEntity> implements IPrescriptionDiagnosisService {

    @Value("${recommend.diagnosis.limit:1000}")
    private Integer diagnosisLimit;

    @Value("${recommend.chinese.diagnosis.limit:1000}")
    private Integer chineseDiagnosisLimit;

    @Override
    public void batchSavePrescriptionDiagnosis(String prescriptionSn, List<CommonDiagnosisDTO> dtos) {
        //参数校验
        checkPrescriptionDiagnosisParam(prescriptionSn, dtos);
        //先删除诊断，再批量保存
        delPrescriptionDiagnosisBySn(prescriptionSn);
        List<PrescriptionDiagnosisEntity> diagnosisEntities = BeanUtil.copyToList(dtos, PrescriptionDiagnosisEntity.class);
        diagnosisEntities.forEach(d -> d.setPrescriptionSn(prescriptionSn));
        this.saveBatch(diagnosisEntities);
    }

    @Override
    public void delPrescriptionDiagnosisBySn(String prescriptionSn) {
        LambdaUpdateWrapper<PrescriptionDiagnosisEntity> updateWrapper = Wrappers.<PrescriptionDiagnosisEntity>lambdaUpdate()
                .eq(PrescriptionDiagnosisEntity::getPrescriptionSn, prescriptionSn)
                .set(PrescriptionDiagnosisEntity::getDelFlag, DelFlagEnum.YES.getValue())
                .set(PrescriptionDiagnosisEntity::getChangedAt, LocalDateTime.now());
        this.update(updateWrapper);
    }

    @Override
    public void batchDelPrescriptionBySn(List<String> prescriptionSnList) {
        LambdaUpdateWrapper<PrescriptionDiagnosisEntity> updateWrapper = Wrappers.<PrescriptionDiagnosisEntity>lambdaUpdate()
                .in(PrescriptionDiagnosisEntity::getPrescriptionSn, prescriptionSnList)
                .set(PrescriptionDiagnosisEntity::getDelFlag, DelFlagEnum.YES.getValue())
                .set(PrescriptionDiagnosisEntity::getChangedAt, LocalDateTime.now());
        this.update(updateWrapper);
    }

    @Override
    public List<PrescriptionDiagnosisEntity> queryByPrescriptionSn(String prescriptionSn) {
        LambdaQueryWrapper<PrescriptionDiagnosisEntity> queryWrapper = Wrappers.<PrescriptionDiagnosisEntity>lambdaQuery()
                .eq(PrescriptionDiagnosisEntity::getPrescriptionSn, prescriptionSn)
                .eq(PrescriptionDiagnosisEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return list(queryWrapper);
    }

    @Override
    public Map<String, List<PrescriptionDiagnosisEntity>> queryDiagnosisMap(List<String> prescriptionSnList) {
        LambdaQueryWrapper<PrescriptionDiagnosisEntity> queryWrapper = Wrappers.<PrescriptionDiagnosisEntity>lambdaQuery()
                .in(PrescriptionDiagnosisEntity::getPrescriptionSn, prescriptionSnList)
                .eq(PrescriptionDiagnosisEntity::getDelFlag, DelFlagEnum.NO.getValue());
        List<PrescriptionDiagnosisEntity> list = this.list(queryWrapper);
        if (CollUtil.isEmpty(list)) {
            return MapUtil.empty();
        }
        return list.stream().collect(Collectors.groupingBy(PrescriptionDiagnosisEntity::getPrescriptionSn));
    }

    private void checkPrescriptionDiagnosisParam(String prescriptionSn, List<CommonDiagnosisDTO> dtos) {
        if (StrUtil.isEmpty(prescriptionSn)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "处方编号不能为空");
        }
        if (CollUtil.isEmpty(dtos)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "诊断不能为空");
        }
        List<CommonDiagnosisDTO> westernMedicineDiagnosisList = filterDiagnosis(dtos, DiagnosisConstant.DIAGNOSIS);
        if (CollUtil.size(westernMedicineDiagnosisList) > diagnosisLimit) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "西医诊断数量不能超过" + diagnosisLimit + "个");
        }
        List<CommonDiagnosisDTO> chineseMedicineDiagnosisList = filterDiagnosis(dtos, DiagnosisConstant.CHINESE_DIAGNOSIS);
        if (CollUtil.size(chineseMedicineDiagnosisList) > chineseDiagnosisLimit) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "中医证型数量不能超过" + chineseDiagnosisLimit + "个");
        }
    }

    private List<CommonDiagnosisDTO> filterDiagnosis(List<CommonDiagnosisDTO> dtos, int diagnosisType) {
        return dtos.stream().filter(d -> ObjectUtil.equals(d.getDiagnosisType(), diagnosisType)).collect(Collectors.toList());
    }

}
