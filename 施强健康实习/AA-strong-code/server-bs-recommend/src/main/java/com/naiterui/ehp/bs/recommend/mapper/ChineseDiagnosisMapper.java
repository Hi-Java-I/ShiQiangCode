package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.dto.prescription.ChineseDiagnosisDTO;
import com.naiterui.ehp.bs.recommend.bean.ChineseDiagnosis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * <p>
 * 中医标准诊断库 Mapper 接口
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-09-05
 */
@Mapper
public interface ChineseDiagnosisMapper extends BaseMapper<ChineseDiagnosis> {


    /**
     * 根据IDs 查询
     */
    List<ChineseDiagnosisDTO> selectChineseDiagnosisDTOByIds(@Param("ids") Collection<Long> ids);

    List<ChineseDiagnosis> selectChineseDiagnosisByName(@Param("searchKey") String searchKey);
}
