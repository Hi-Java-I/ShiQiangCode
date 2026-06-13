package com.drstrong.health.common.vo.scaleCenter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/10 13:52
 * @ClassName: ImportScaleCenterDrugSettingVO
 * @Description : 导入量表关联推荐药品配置数据VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImportScaleCenterDrugSettingVO {

    private Long id;

    private Long scaleCenterId;

    private Long combinationId;

    private Integer businessType;

    private String businessCode;

    private String businessName;

    private String businessDesc;

    private String businessImg;
}
