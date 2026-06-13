package com.drstrong.health.common.vo.scaleCenter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/3 16:34
 * @ClassName: ImportScaleCenterTemplateVO
 * @Description : 导入量表模板VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImportScaleCenterTemplateVO {

    private Long id;

    /**
     * 量表中心模板ID
     */
    private Long templateId;

    /**
     * 量表中心模板名称
     */
    private String templateName;

    /**
     * 量表中心模板跳转路径
     */
    private String templateUrl;

    /**
     * 量表中心模板描述
     */
    private String templateDesc;
}
