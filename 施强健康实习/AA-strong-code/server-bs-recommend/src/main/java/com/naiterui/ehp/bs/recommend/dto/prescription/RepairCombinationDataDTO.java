package com.naiterui.ehp.bs.recommend.dto.prescription;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/2/20 21:24
 * @ClassName: RepairCombinationDataDTO
 * @Description : 修复组合方数据接口
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RepairCombinationDataDTO {

    private List<String> prescriptionList;

    private List<Long> prescriptionRecomIdList;

    private Integer agencyId;
}
