package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.dto.recommend.MedicationRequireDTO;
import com.drstrong.health.common.request.WorkOrderPerformanceRequest;
import com.naiterui.ehp.bs.recommend.bean.MedicationRequire;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface MedicationRequireMapper extends BaseMapper<MedicationRequire> {

    List<MedicationRequireDTO> selectMedicationRequireDTOByWorkOrderPerformanceRequest(@Param("request") WorkOrderPerformanceRequest request);
    int countMedicationRequireByParentInstanceSn(@Param("parentInstanceSn") String parentInstanceSn);
    List<MedicationRequire> pageMedicationRequireByParentInstanceSnList(@Param("parentInstanceSn") String parentInstanceSn,
                                                                          @Param("start") int start,
                                                                          @Param("num") int num);

    List<MedicationRequire> listMedicationRequireByRecommendIds(@Param("recommendIds") Set<Long> recommendIds);

    List<MedicationRequire> listMedicationRequireByParentInstanceSnList(@Param("parentInstanceSnList") Set<String> strings);

    void updateAutoRequireStatus(@Param("requireId") Long requireId, @Param("applyStatus") Integer applyStatus, @Param("applySubStatus") Integer applySubStatus, @Param("newParentInstanceSn") String newParentInstanceSn);

    void updateFailRequire(@Param("requireId")Long requireId, @Param("failReason") String failReason);

    MedicationRequire getById(@Param("id") Long id);
}
