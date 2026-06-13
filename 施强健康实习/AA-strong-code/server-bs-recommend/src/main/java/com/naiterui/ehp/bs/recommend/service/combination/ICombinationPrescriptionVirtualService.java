package com.naiterui.ehp.bs.recommend.service.combination;

import com.drstrong.health.common.dto.combination.VirtualCombinationPrescriptionDTO;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionVirtualEntity;
import com.naiterui.ehp.bs.recommend.dto.RepairVirtualCombinationDTO;

import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/7/31 16:44
 * @ClassName: ICombinationPrescriptionVirtualService
 * @Description : 虚拟推荐方Service
 */
public interface ICombinationPrescriptionVirtualService {

    /**
     * 保存虚拟推荐方
     *
     * @param dto
     */
    void saveVirtualCombinationPrescription(VirtualCombinationPrescriptionDTO dto);

    /**
     * 通过SN查询虚拟推荐方
     *
     * @param virtualCombinationSn
     * @return
     */
    CombinationPrescriptionVirtualEntity queryVirtualCombinationBySn(String virtualCombinationSn);

    /**
     * 通过SNList查询虚拟推荐方
     *
     * @param virtualCombinationSnList
     * @return
     */
    Map<String, CombinationPrescriptionVirtualEntity> queryVirtualCombinationMapBySnList(List<String> virtualCombinationSnList);

    /**
     * 修复虚拟推荐方保存
     *
     * @param dto
     */
    void repairVirtualCombination(RepairVirtualCombinationDTO dto);
}
