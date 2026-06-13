package com.drstrong.health.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/11 14:41
 * @ClassName: ConvertDiagnosisDataVO
 * @Description : 转换诊断or证型数据VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConvertDiagnosisDataVO {

    private String diagnosisInfo;

    private String chineseDiagnosisInfo;
}
