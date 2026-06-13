package com.naiterui.ehp.bs.recommend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * @Author Zan
 * @Create 2025/3/21 11:34
 * @ClassName: CombinationMedicineSetDTO
 * @Description : 推荐方辅助类（为了去重），存储药品和协定方集合
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CombinationMedicineSetDTO {

    private Set<String> medicineUniqueSet;

    private Set<String> prescriptionUniqueSet;

}
