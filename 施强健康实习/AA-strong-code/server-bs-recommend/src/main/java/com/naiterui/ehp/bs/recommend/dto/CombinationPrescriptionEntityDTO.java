package com.naiterui.ehp.bs.recommend.dto;

import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/7/29 11:37
 * @ClassName: CombinationPrescriptionEntityDTO
 * @Description : 推荐方DTO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CombinationPrescriptionEntityDTO {

    private CombinationPrescriptionEntity combinationPrescriptionEntity;

    /**
     * 是否是虚拟推荐方
     */
    private Boolean isVirtual;
}
