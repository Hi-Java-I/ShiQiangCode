package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.vo.prescription.WesternCustomPrescriptionQueryVO;
import com.naiterui.ehp.bs.recommend.bean.DrCommonPrescription;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DrCommonPrescriptionMapper {

    void addFrequency(@Param("id") Long prescriptionId);

    void addChineseFrequency(@Param("id") Long prescriptionId);

    /**
     * 分页获取西药常用处方
     * @param pageParam
     * @param prescriptionId
     * @param doctorId
     * @param diagnosis
     * @param type
     * @param prescriptonId
     * @return
     */
    IPage<DrCommonPrescription> getCommonPrescriptonPage(Page<Long> pageParam,
                                                         @Param("id") Long prescriptionId,
                                                         @Param("doctorId") Long doctorId,
                                                         @Param("diagnosis") String diagnosis, @Param("type")Integer type,
                                                         @Param("prescriptonId")Long prescriptonId);

    IPage<DrCommonPrescription> getWesternDr(@Param("westernCustomPrescriptionQueryVO") WesternCustomPrescriptionQueryVO westernCustomPrescriptionQueryVO, Page<DrCommonPrescription> page);

    List<DrCommonPrescription> getDr(@Param("doctorId") Long doctorId, @Param("keyword") String keyword);

    List<DrCommonPrescription> getWesternDr(@Param("westernCustomPrescriptionQueryVO") WesternCustomPrescriptionQueryVO westernCustomPrescriptionQueryVO);
}
