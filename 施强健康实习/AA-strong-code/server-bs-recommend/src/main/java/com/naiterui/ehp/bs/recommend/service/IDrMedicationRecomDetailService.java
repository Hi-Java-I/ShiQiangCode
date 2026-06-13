package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import com.naiterui.ehp.bs.recommend.dto.MedicationRecomDetailDTO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 线上处方详情表
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-22
 */
public interface IDrMedicationRecomDetailService extends IService<MedicationRecomDetail> {


    /**
     * 根据处方id和类型查询药品名称list
     *
     * @param presOfflineId
     * @param presType  0: 线上  1：线下
     * @return
     */
    List<String> getSpuNamesByPresIdAndType(Long presOfflineId, int presType);

    /**
     * 根据处方id和类型查询药品名称list
     *
     * @param recommendIds
     * @param presType  0: 线上  1：线下
     * @return
     */
    List<MedicationRecomDetail> getSpuNamesByPresIdAndType(List<Long> recommendIds, int presType);

    /**
     * 根据处方id和类型查询药品详情 list
     *
     * @param recommendIds
     * @param presType  0: 线上  1：线下
     * @return
     */
    List<MedicationRecomDetail> getMedicationDetailByPresIdAndType(Collection<Long> recommendIds, int presType);



    /**
     * 删除处方药品信息，未加逻辑删除字段，后面优化
     *
     * @param recommendId
     * @param presType  0: 线上  1：线下
     * @return
     */
    void removeByPresIdAndType(Long recommendId, int presType);

    /**
     * 根据处方笺编号和处方类型查询药品详情
     *
     * @param serialNumber
     * @return
     */
    List<MedicationRecomDetailDTO> listBySerialNumberAndType(String serialNumber);


    /**
     * 根据处方笺编号和处方类型查询药品详情
     *
     * @param serialNumbers
     * @return
     */
    List<MedicationRecomDetailDTO> listBySerialNumberAndTypes(List<String> serialNumbers);

    /**
     * 根据处方ID查询处方药品记录
     *
     * @param recommendIdList
     * @return
     */
    List<MedicationRecomDetail> batchQueryByInstanceIds(Set<Long> recommendIdList);
}