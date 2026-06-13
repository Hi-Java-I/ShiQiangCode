package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.dto.prescription.DrStandardDiagnosisDTO;
import com.naiterui.ehp.bs.recommend.bean.DrStandardDiagnosis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * <p>
 * 医生标准诊断库 Mapper 接口
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-09-05
 */
@Mapper
public interface DrStandardDiagnosisMapper extends BaseMapper<DrStandardDiagnosis> {

    /**
     * 根据IDs 查询
     */
    List<DrStandardDiagnosisDTO> selectDrStandardDiagnosisDTOByIds(@Param("ids") Collection<Long> ids);

    List<Long> selectIdByDiagnosisName(@Param("diagnosisName") String diagnosisName);

    List<DrStandardDiagnosis> selectDiagnosisByName(@Param("searchKey") String searchKey);
}
