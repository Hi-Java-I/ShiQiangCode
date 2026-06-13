package com.naiterui.ehp.bs.recommend.service.prescription;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.prescription.PrescriptionSkuDTO;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionSkuDetailEntity;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 处方主体关联药品表 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-12
 */
public interface IPrescriptionSkuDetailService extends IService<PrescriptionSkuDetailEntity> {

    /**
     * 批量保存处方药品
     *
     * @param prescriptionSn
     * @param dtos
     */
    void batchSavePrescriptionMedicine(String prescriptionSn, List<PrescriptionSkuDTO> dtos);


    /**
     * 删除处方药品
     *
     * @param prescriptionSn
     */
    void delPrescriptionMedicineBySn(String prescriptionSn);


    /**
     * 查询处方药品
     *
     * @param prescriptionSn
     * @return
     */
    List<PrescriptionSkuDetailEntity> queryByPrescriptionSn(String prescriptionSn);

    /**
     * 批量查询处方药品
     *
     * @param prescriptionSnList
     * @return
     */
    List<PrescriptionSkuDetailEntity> queryByPrescriptionSnList(List<String> prescriptionSnList);

    void batchDelPrescriptionMedicineBySn(List<String> prescriptionSnList);

    Map<String, List<PrescriptionSkuDetailEntity>> queryByPrescriptionSnByMap(List<String> prescriptionSnList);
}
