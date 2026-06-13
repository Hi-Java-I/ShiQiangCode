package com.naiterui.ehp.bs.cms.modules.recommend.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityInfoVO;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.RecomAuditLog;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.HealthPrescriptionVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.MedicationRecomDetailVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.MedicationRecomVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineCode;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author guoyongxiang
 * @date 2019-06-19 15:55
 * @since 1.0.0
 */
@DS(DsName.EHP)
public interface RecomAuditLogMapper extends BaseMapper<RecomAuditLog> {

    @Transactional(readOnly = true)
    Page<MedicationRecomVO> getHealthPage(@Param("page") IPage<MedicationRecomVO> page, @Param("ew") Wrapper<MedicationRecomVO> entityWrapper);

    @Transactional(readOnly = true)
    Page<MedicationRecomVO> getPage(@Param("page") IPage<MedicationRecomVO> page, @Param("ew") Wrapper<MedicationRecomVO> entityWrapper);

    @Transactional(readOnly = true)
    Page<MedicationRecomVO> getIncludedPage(@Param("page") IPage<MedicationRecomVO> page, @Param("ew") Wrapper<MedicationRecomVO> entityWrapper );

    @Transactional(readOnly = true)
    MedicationRecomDetailVO getDetail(@Param("recomId") Long recomId);

    @Transactional(readOnly = true)
    HealthPrescriptionVO getHealthDetail(@Param("recomId") Long recomId);

    @Transactional(readOnly = true)
    List<MedicineCode> getChineseMedicineCodeByIds(@Param("ids") List<Long> ids);

    /**
     * 获取诊断及备注
     * @param recomList
     * @return
     */
    @Transactional(readOnly = true)
    List<DiagnosisRecomVO> getDiagnosisInfo(@Param("ids")List<Long> recomList);


    /**
     * 获取诊断及备注
     * @param recomList
     * @return
     */
    @Transactional(readOnly = true)
    List<DiagnosisRecomVO> getDiagnosisInfoActivity(@Param("list")List<ActivityInfoVO> recomList);

    @Transactional(readOnly = true)
    List<MedicationRecomVO> getNoPage(@Param("ew") QueryWrapper<MedicationRecomVO> entityWrapper);
}
