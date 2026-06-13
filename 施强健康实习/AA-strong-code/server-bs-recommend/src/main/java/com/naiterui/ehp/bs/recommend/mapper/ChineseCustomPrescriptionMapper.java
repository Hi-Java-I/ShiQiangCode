package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.recommend.bean.ChineseCustomPrescription;
import com.naiterui.ehp.bs.recommend.vo.recom.res.CmsCommonPrescriptionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChineseCustomPrescriptionMapper {

    /**
     * 分页获取中药常用处方
     * @param pageParam
     * @param prescriptionId
     * @param doctorId
     * @param diagnosis
     * @return
     */
    IPage<CmsCommonPrescriptionVO> getChineseCustomPrescriptionPage(Page<Long> pageParam,
                                                                    @Param("id") Long prescriptionId,
                                                                    @Param("doctorId") Long doctorId,
                                                                    @Param("diagnosis") String diagnosis);

    IPage<ChineseCustomPrescription> queryChineseCustomPrescription(@Param("doctorId") Long doctorId, @Param("keyword") String keyword,Page<ChineseCustomPrescription> page);


    List<ChineseCustomPrescription> queryChineseCustomPrescription(@Param("doctorId") Long doctorId, @Param("keyword") String keyword);
}
