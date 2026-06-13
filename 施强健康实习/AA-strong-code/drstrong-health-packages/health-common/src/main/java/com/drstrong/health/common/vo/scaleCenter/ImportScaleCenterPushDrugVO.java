package com.drstrong.health.common.vo.scaleCenter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/10 13:50
 * @ClassName: ImportScaleCenterPushDrugVO
 * @Description : 导入量表关联推药数据VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImportScaleCenterPushDrugVO {

    private Long id;

    private Long scaleCenterId;

    private String pushDrugTitle;

    private String diagnosisInfo;

    private String chineseDiagnosisInfo;
}
