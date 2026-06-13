package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import com.naiterui.ehp.bs.recommend.dto.MedicationRecomDetailDTO;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomDrugCycleVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DrMedicationRecomDetailMapper extends BaseMapper<MedicationRecomDetail> {

    List<MedicationRecomDetailDTO> listBySerialNumberAndType(@Param("serialNumber") String serialNumber);

    List<MedicationRecomDetailDTO> listBySerialNumberAndTypes(@Param("serialNumbers") List<String> serialNumbers);
}