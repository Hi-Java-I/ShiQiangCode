package com.naiterui.ehp.bs.recommend.mapper;


import com.drstrong.health.common.response.patient.LastPatientInfoVo;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomDetailVO;
import com.naiterui.ehp.bs.recommend.vo.OrderItem;
import com.naiterui.ehp.bs.recommend.vo.mall.MallPrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.postsale.MedicationDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * @author admin235
 */
@Mapper
public interface MedicationRecomDetailMapper {

    List<String> getDrug(@Param("recomId")Long recomId);

    List<MedicationRecomDetail> listSkuName(@Param("recomIds") Set<Long> recomIds);

    int getCount(@Param("recomId")Long recomId);

    List<MedicationRecomDetailVO> getMedicationRecomDetailVOs(@Param("recomId") Long recomId);

    List<MedicationRecomDetailVO> getMedicationRecomDetailVOsByRecomIds(@Param("recomIds") Set<Long> recomIds);

    List<MallPrescriptionDetailVO> getMallRecomDetailVOsByRecomIds(@Param("prescriptionIds") Set<Long> prescriptionIds);

    List<MedicationRecomDetailVO> geRecomDetailByOrderItems(@Param("orderItems") List<OrderItem> orderItems);

    List<MedicationRecomDetailVO> geRecomDetailByProductIdAndRecomId(@Param("productId") Long productId, @Param("recommendId") Long recommendId);

    List<Long> selectNoPayRecomDeail(@Param("skuId") Long skuId);

    /**
     * 注意此方法会修改处方中所有SKU的价格
     * @param recomIds
     * @param price
     */
    @Deprecated
    void updatePriceRecomDeail(@Param("recomIds") List<Long> recomIds, @Param("price") Integer price);

    void updatePriceRecomDeailBySkuId(@Param("recomIds") List<Long> recomIds, @Param("price") Integer price, @Param("skuId") Long skuId);

    List<Long> getRecomId();

    void recoverRecomStatus(@Param("recomIds") List<Long> recomIds);

    MedicationDetailVO getDetail(@Param("recomId") Long recomId);

    LastPatientInfoVo selectLatestRecomByDoctorAndPatient(@Param("ucDoctorId") Long ucDoctorId,
                                                          @Param("ucPatientId") Long ucPatientId);
}
