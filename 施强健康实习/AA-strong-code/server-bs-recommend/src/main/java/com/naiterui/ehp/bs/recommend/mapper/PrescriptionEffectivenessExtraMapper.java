package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionEffectivenessExtra;
import com.naiterui.ehp.bs.recommend.dto.PrescriptionEffectivenessExtraDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PrescriptionEffectivenessExtraMapper extends BaseMapper<PrescriptionEffectivenessExtra> {

    List<PrescriptionEffectivenessExtraDTO> repairHistoryCountRangePage(@Param("batchSize") int batchSize);
}
