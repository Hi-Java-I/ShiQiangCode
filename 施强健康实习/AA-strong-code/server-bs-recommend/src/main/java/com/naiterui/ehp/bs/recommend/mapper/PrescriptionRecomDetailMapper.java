package com.naiterui.ehp.bs.recommend.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomDetailEntity;
import com.naiterui.ehp.bs.recommend.vo.activity.PrescriptionRecomDetailInfoVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zws
 * 推荐处方药品
 */
@Mapper
public interface PrescriptionRecomDetailMapper extends BaseMapper<PrescriptionRecomDetailEntity> {
    /**
     * 根据临观活动推荐处方获取推荐药品信息
     */
    List<PrescriptionRecomDetailInfoVO> getPrescriptionRecomDetailInfoVoByPrescriptionRecomIdList(@Param("prescriptionRecomIdList") List<Long> prescriptionRecomIdList);

    /**
     * 根据临观活动推荐处方获取推荐药品信息
     * <p/>药品信息从新商城获取
     *
     * @author liuqiuyi
     * @date 2024/4/1 21:10
     */
    List<PrescriptionRecomDetailInfoVO> getRecomDetailByRecomIdList(@Param("prescriptionRecomIdList") List<Long> prescriptionRecomIdList);

    /**
     * 查询包含给定药品的审核通过 未删除的推荐处方药品详情
     * 同时是该医生的 药品种类完全相同
     * 未判定数量
     * @param medicineIds
     * @return
     */
    List<PrescriptionRecomDetailEntity> getAllMatchPrescriptionRecomDetails(@Param("medicineIds") List<Long> medicineIds, @Param("medicineSize") Integer medicineSize, @Param("doctorId") Long doctorId);

    /**
     * 查询包含给定药品的审核通过 未删除的推荐处方药品详情
     * 未判定数量
     * @param medicineIds
     * @return
     */
    List<PrescriptionRecomDetailEntity> getMatchMedicinePrescriptionRecomDetails(@Param("medicineIds") List<Long> medicineIds, @Param("medicineSize") Integer medicineSize);

    List<PrescriptionRecomDetailInfoVO> getRecomDetailInfoByPrescriptionRecomIdList(@Param("prescriptionRecomIdList") List<Long> prescriptionRecomIdList);
}
