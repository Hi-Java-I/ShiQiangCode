package com.naiterui.ehp.bs.recommend.service.prescription;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.prescription.PrescriptionRecomAuditDTO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomAuditEntity;

/**
 * <p>
 * 推荐处方审核记录表 服务类
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2024-06-11
 */
public interface IPrescriptionRecomAuditService extends IService<PrescriptionRecomAuditEntity> {

    /**
     * 保存推荐处方审核记录
     *
     * @param dto
     */
    void artificialAudit(PrescriptionRecomAuditDTO dto) throws BusinessException;
}
