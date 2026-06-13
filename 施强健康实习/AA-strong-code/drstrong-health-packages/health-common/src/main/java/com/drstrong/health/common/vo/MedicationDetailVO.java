package com.drstrong.health.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/1/10 9:11
 * @ClassName: MedicationDetailVO
 * @Description : 药品详情通用VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MedicationDetailVO {

    private String medicationCode;

    private Integer medicationNum;

    private Integer medicationType;
}
