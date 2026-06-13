package com.naiterui.ehp.bs.recommend.service.prescription.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.PrescriptionRecommendConstant;
import com.drstrong.health.common.dto.prescription.PrescriptionRecomAuditDTO;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionRecom;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomAuditEntity;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionRecomAuditMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionRecomAuditService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * <p>
 * 推荐处方审核记录表 服务实现类
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2024-06-11
 */
@Service
@Slf4j
public class PrescriptionRecomAuditServiceImpl extends ServiceImpl<PrescriptionRecomAuditMapper, PrescriptionRecomAuditEntity> implements IPrescriptionRecomAuditService {

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    private PrescriptionRecommendMapper prescriptionRecommendMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void artificialAudit(PrescriptionRecomAuditDTO dto) throws BusinessException {
        log.info("cms人工审核推荐处方param:{}", JSONUtil.toJsonStr(dto));
        PrescriptionRecom prescriptionRecom = prescriptionRecommendMapper.getPrescriptionRecomByPrescriptionSn(dto.getPrescriptionSn());
        if (ObjectUtil.isNull(prescriptionRecom)) {
            throw new BusinessException(ExceptionCodes.FAILED, "未查询到该推荐处方");
        }
        if (ObjectUtil.notEqual(prescriptionRecom.getAuditStatus(), 0)) {
            throw new BusinessException(ExceptionCodes.FAILED, "处方不能重复审核");
        }
        dto.setBeforeAuditStatus(prescriptionRecom.getAuditStatus());
        if (ObjectUtil.isNotNull(prescriptionRecom.getDoctorId())) {
            dto.setDoctorId(prescriptionRecom.getDoctorId());
            dto.setUcDoctorId(Optional.ofNullable(doctorFacadePlus.selectByDoctorId(prescriptionRecom.getDoctorId())).map(DoctorVO::getUcUserId).orElse(0L));
        }
        dto.setAuditUserId(ObjectUtil.isNotNull(dto.getOperatorId()) ? String.valueOf(dto.getOperatorId()) : "0");
        dto.setPrescriptionId(prescriptionRecom.getId());
        dto.setPrescriptionType(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
        dto.setAuditType(PrescriptionRecommendConstant.AUDIT_TYPE_ARTIFICIAL);
        dto.setAuditName(dto.getOperatorName());
        dto.setPrescriptionSn(prescriptionRecom.getPrescriptionSn());
        PrescriptionRecomAuditEntity prescriptionRecomAuditEntity = BeanUtil.copyProperties(dto, PrescriptionRecomAuditEntity.class);
        prescriptionRecomAuditEntity.setCreatedBy(String.valueOf(dto.getOperatorId()));
        boolean save = this.save(prescriptionRecomAuditEntity);
        if (!save) {
            log.error("处方审核记录保存失败,prescriptionSn:{}", dto.getPrescriptionSn());
            throw new BusinessException(ExceptionCodes.FAILED, "处方审核失败");
        }
        prescriptionRecommendService.updateAuditStatusByPrescriptionSn(dto.getPrescriptionSn(), dto.getAuditStatus(), dto.getOperatorName());
    }
}
