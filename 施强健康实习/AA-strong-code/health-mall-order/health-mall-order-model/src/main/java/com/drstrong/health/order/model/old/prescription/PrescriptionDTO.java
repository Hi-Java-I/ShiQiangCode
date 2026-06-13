package com.drstrong.health.order.model.old.prescription;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @ClassName: PrescriptionDTO
 * @Author:fant
 * @Description: 同一店铺处方信息
 * @Date:Create in 9:37 2022/8/10
 * @version: v2.0
 */
@Data
public class PrescriptionDTO implements Serializable {

    private static final long serialVersionUID = 2392219315906067969L;
    /**
     * 中药处方信息
     */
    private List<MallPrescriptionDTO> chinesePrescriptionList;

    /**
     * 西药处方信息
     */
    private List<MallPrescriptionDTO> westernPrescriptionList;

    /**
     * 店铺id
     */
    private Long storeId;

    private Integer agencyId;

    /**
     * 中西药处方需要分组，用于后面的购物车清除以及处方购买状态的修改
     */
    private Map<Integer, Set<Long>> prescriptionInfo;

}
