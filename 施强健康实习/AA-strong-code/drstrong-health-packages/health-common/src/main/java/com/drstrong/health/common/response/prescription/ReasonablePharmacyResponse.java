package com.drstrong.health.common.response.prescription;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 合理用药response
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 09:37 2025/9/12
 * @description ：合理用药response
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReasonablePharmacyResponse {

    /**
     * sku code
     */
    private String skuCode;

    /**
     * sku id
     */
    private Long skuId;

    /**
     * sku name
     */
    private String skuName;

    /**
     * 药品编码
     */
    private String medicineCode;

    /**
     * 药品冲突信息
     */
    private List<WesternMedicineConflict> westernMedicineConflictList;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WesternMedicineConflict {

        /**
         * 冲突药品sku code
         */
        private String skuCode;

        /**
         * 冲突药品sku id
         */
        private Long skuId;

        /**
         * 冲突药品 sku name
         */
        private String skuName;

        /**
         * 药品编码
         */
        private String medicineCode;

        /**
         * 冲突类型 1-配伍禁忌 2-儿童用药禁忌 3-老年人用药禁忌 4-男性用药禁忌 5-女性用药禁忌
         */
        private Integer conflictType;

        /**
         * 冲突原因
         */
        private String conflictReason;

        /**
         * 冲突建议
         */
        private String conflictSuggest;
    }
}
