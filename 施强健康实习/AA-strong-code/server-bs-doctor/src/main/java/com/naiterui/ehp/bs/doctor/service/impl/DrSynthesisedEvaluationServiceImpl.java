package com.naiterui.ehp.bs.doctor.service.impl;

import com.drstrong.health.common.dto.evaluation.SynthesisedEvaluationDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.naiterui.ehp.bs.doctor.domain.SynthesisedEvaluation.EvaluationScoreInfo;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.SynthesisedEvaluationRequest;
import com.drstrong.health.common.vo.evaluation.SynthesisedEvaluationVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.domain.SynthesisedEvaluation;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.mapper.DrSynthesisedEvaluationMapper;
import com.naiterui.ehp.bs.doctor.service.IDrSynthesisedEvaluationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * <p>
 * 医生综合评价 服务实现类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-10-16
 */
@Service
@Slf4j
public class DrSynthesisedEvaluationServiceImpl extends ServiceImpl<DrSynthesisedEvaluationMapper, SynthesisedEvaluation> implements IDrSynthesisedEvaluationService {

    @Resource
    private DoctorFacade doctorFacade;


    @Override
    public Boolean addEvaluation(SynthesisedEvaluationDTO evaluationDTO) throws BusinessException {
        SynthesisedEvaluation synthesisedEvaluation = new SynthesisedEvaluation();
        Result<DoctorVO> doctorVOResult = doctorFacade.selectByUcUserId(evaluationDTO.getUcDoctorId());
        DoctorVO doctorVO = doctorVOResult.getData();
        if (!doctorVOResult.isSuccess() || ObjectUtil.isNull(doctorVO)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "医生不存在");
        }
        synthesisedEvaluation.setDoctorId(doctorVO.getId());
        synthesisedEvaluation.setUcDoctorId(evaluationDTO.getUcDoctorId());
        Integer evaluationRecordType = evaluationDTO.getEvaluationRecordType();
        if (ObjectUtil.equals(evaluationRecordType, SynthesisedEvaluationDTO.BD_CREATE_TYPE)) {
            synthesisedEvaluation.setBdUcId(evaluationDTO.getOperatorUcId());
        } else if (ObjectUtil.equals(evaluationRecordType, SynthesisedEvaluationDTO.DA_CREATE_TYPE)) {
            synthesisedEvaluation.setDaUcId(evaluationDTO.getOperatorUcId());
        }
        synthesisedEvaluation.setEvaluationScoreInfo(new EvaluationScoreInfo(evaluationDTO.getScore(), evaluationDTO.getEvaluationRecordType()));
        synthesisedEvaluation.setStatisticsDate(evaluationDTO.getStatisticsDate());
        synthesisedEvaluation.setEvaluationRecordType(evaluationRecordType);
        synthesisedEvaluation.setCreatedBy(evaluationDTO.getOperatorUcId());
        synthesisedEvaluation.setChangedBy(evaluationDTO.getOperatorUcId());
        return this.save(synthesisedEvaluation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveEvaluation(List<SynthesisedEvaluation> evaluations) {
        this.saveBatch(evaluations);
    }

    @Override
    public void delEvaluationByDoctorIdAndMonth(List<Long> doctorIds, String month) {
        YearMonth yearMonth = YearMonth.parse(month);
        LocalDate firstDay = yearMonth.atDay(1);
        LocalDate lastDay = yearMonth.atEndOfMonth();
        Wrapper<SynthesisedEvaluation> wrapper = Wrappers.<SynthesisedEvaluation>lambdaUpdate()
                .in(SynthesisedEvaluation::getDoctorId, doctorIds)
                .between(SynthesisedEvaluation::getStatisticsDate, firstDay, lastDay)
                .eq(SynthesisedEvaluation::getEvaluationRecordType, 0)
                .set(SynthesisedEvaluation::getDelFlag, DelFlagEnum.YES.getValue());
        this.update(null, wrapper);
    }

    @Override
    public PageResult<SynthesisedEvaluationVO> getEvaluationList(SynthesisedEvaluationRequest request) throws BusinessException {
        if (ObjectUtil.isNull(request.getEvaluationRecordType())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        IPage<SynthesisedEvaluationVO> page = new Page<>(request.getPageNo(), request.getPageSize());
        Page<SynthesisedEvaluationVO> pageResult = baseMapper.getSynthesisedEvaluation(page, request);
        return new PageResult<>(pageResult.getRecords(), (int) pageResult.getTotal(), (int) pageResult.getSize(), (int) pageResult.getCurrent());
    }
}
