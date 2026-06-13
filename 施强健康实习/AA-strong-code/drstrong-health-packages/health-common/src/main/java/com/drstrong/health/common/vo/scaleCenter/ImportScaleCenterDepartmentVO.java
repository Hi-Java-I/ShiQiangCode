package com.drstrong.health.common.vo.scaleCenter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/10 10:32
 * @ClassName: ImportScaleCenterDepartmentVO
 * @Description : 导入量表关联科室数据VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImportScaleCenterDepartmentVO {

    /**
     * ID
     */
    private Long id;

    /**
     * 端
     * @see com.drstrong.health.common.enums.AccountTypeEnum
     */
    private Integer appType;

    /**
     * 科室ID
     */
    private Long departmentId;

    /**
     * 量表中心ID
     */
    private Long scaleCenterId;
}
