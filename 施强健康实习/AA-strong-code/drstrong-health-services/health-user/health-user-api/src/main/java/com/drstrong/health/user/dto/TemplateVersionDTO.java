package com.drstrong.health.user.dto;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/15
 */
@Data
public class TemplateVersionDTO {

    /**
     * 模板编号
     */
    private String templateCode;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 版本号
     */
    private Integer templateVersion;

}
