package com.naiterui.ehp.bs.recommend.mapper.ck;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.recommend.bean.ck.AdsHuihuiEffectResultStatEntity;
import com.naiterui.ehp.bs.recommend.bo.EffectiveRateQueryBO;
import com.naiterui.ehp.bs.recommend.constant.DBName;
import com.naiterui.ehp.bs.recommend.dto.EffectiveBusinessDTO;
import com.naiterui.ehp.bs.recommend.dto.EffectiveResultDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
@DS(DBName.CLICKHOUSE)
public interface AdsHuihuiEffectResultStatMapper extends BaseMapper<AdsHuihuiEffectResultStatEntity> {

    EffectiveResultDTO getEffectiveResult(@Param("diagnosisType") Integer diagnosisType,
                                          @Param("diagnosisId") Long diagnosisId,
                                          @Param("businessType") Integer businessType,
                                          @Param("businessCode") String businessCode);

    List<EffectiveResultDTO> findEffectiveResults(@Param("param") EffectiveRateQueryBO param);


    List<EffectiveResultDTO> diagnosisEffectiveResults(@Param("param") EffectiveRateQueryBO param);

    List<EffectiveResultDTO> calculateMedicineEffectiveRate(@Param("dwLibrary") String dwLibrary, @Param("skuCodes") List<String> skuCodes);


    EffectiveResultDTO calculateDiagnosisMedicineEffectiveRate(@Param("dwLibrary") String dwLibrary,
                                                               @Param("diagnosisId") Long diagnosisId,
                                                               @Param("diagnosisType") Integer diagnosisType,
                                                               @Param("skuCodes") List<String> skuCodes);

    List<EffectiveResultDTO> calculateBatchDiagnosisMedicineEffectiveRate(@Param("dwLibrary") String dwLibrary,
                                                                          @Param("diagnosisId") Long diagnosisId,
                                                                          @Param("diagnosisType") Integer diagnosisType,
                                                                          @Param("skuCodes") List<String> skuCodes);


    List<EffectiveResultDTO> calculateDiagnosisToMedicineEffectiveRate(@Param("dwLibrary") String dwLibrary,
                                                                       @Param("param") EffectiveBusinessDTO effectiveBusinessDTO);

    List<EffectiveResultDTO> combinationEffectiveResults(@Param("dwLibrary") String dwLibrary, @Param("combinationSns") List<String> combinationSns);


    List<EffectiveResultDTO> calculateDiagnosisEffectiveRateV2(@Param("dwLibrary") String dwLibrary, @Param("tupleList") List<Map<String, Object>> tupleList);
}
