package com.drstrong.health.common.dto.prescription;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p> 包含JPA相关注解的entity
 * 医生标准诊断库
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-09-05
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "DrStandardDiagnosis对象", description = "医生标准诊断库")
public class DrStandardDiagnosisDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("主要编码")
    private String mainCode;

    @ApiModelProperty("附加编码")
    private String attachCode;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("别名")
    private String alias;

    @ApiModelProperty("常用搜索词")
    private String commonKeywords;

    @ApiModelProperty("初始权重(常用诊断,上限9)")
    private Integer weightDef;

    @ApiModelProperty("自定义权重(上限51)")
    private Integer weightCustom;

    @ApiModelProperty("乐观锁")
    private Integer version;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新时间")
    private LocalDateTime changedAt;

    @ApiModelProperty("更新人")
    private String changedBy;

    @ApiModelProperty("数据的版本标识。0（ICD-10以下的诊断数据），1（ICD-10的西医诊断数据）")
    private Integer dataVersion;


}
