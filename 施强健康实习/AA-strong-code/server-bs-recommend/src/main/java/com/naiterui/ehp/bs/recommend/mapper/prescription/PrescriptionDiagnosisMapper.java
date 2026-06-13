package com.naiterui.ehp.bs.recommend.mapper.prescription;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionDiagnosisEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 处方关联诊断表 Mapper 接口
 * </p>
 *
 * @author zhagnzhenwu
 * @since 2023-12-12
 */
@Mapper
public interface PrescriptionDiagnosisMapper extends BaseMapper<PrescriptionDiagnosisEntity> {

}
