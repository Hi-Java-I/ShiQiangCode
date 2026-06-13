package com.drstrong.health.common.vo.scaleCenter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/10 10:22
 * @ClassName: ImportScaleCenterCategoryVO
 * @Description : 导入量表关联分类数据VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImportScaleCenterCategoryVO {

    /**
     * ID
     */
    private Long id;

    /**
     * 量表中心名称
     */
    private String scaleCenterName;

    /**
     * 分类名称
     */
    private String categoryName;
}
