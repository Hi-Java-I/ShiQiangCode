package com.naiterui.ehp.bs.recommend.vo.chinese.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * 中药材保持校验 VO
 *
 * @author liuqiuyi
 * @date 2022/12/19 10:24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("中药材开方前校验结果")
public class ChineseMedicineSaveCheckResultVO implements Serializable {
    private static final long serialVersionUID = 2427115468724316966L;

    @ApiModelProperty("下架的药材id")
    private Set<Long> downMedicineIdList;

    @ApiModelProperty("未按倍数开具的药材id")
    private Set<Long> dosageMedicineIdList;

    @ApiModelProperty("没有库存的药材id")
    private Set<Long> noStockMedicineIdList;

    @ApiModelProperty("中药冲突信息")
    private Set<ChineseMedicineConflict> chineseMedicineConflictList;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("中药冲突")
    public static class ChineseMedicineConflict {

        @ApiModelProperty("药品id")
        private Long medicineId;

        @ApiModelProperty("相关冲突药品ids")
        private List<Long> conflictMedicineIds;

        @ApiModelProperty("冲突类型 1-相反 2-相畏")
        private Integer medicineConflictType;
    }
}
