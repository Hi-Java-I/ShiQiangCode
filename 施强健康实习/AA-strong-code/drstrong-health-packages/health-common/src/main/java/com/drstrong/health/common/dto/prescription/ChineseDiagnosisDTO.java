package com.drstrong.health.common.dto.prescription;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "ChineseDiagnosis对象", description = "中医标准诊断库")
public class ChineseDiagnosisDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    private Long id;

    private String code;

    @ApiModelProperty("gb21诊断编码")
    private String gb21Code;

    private String name;

    @ApiModelProperty("gb21诊断名称")
    private String gb21Name;

    @ApiModelProperty("同义词（多个以英文逗号分隔）")
    private String synonym;

    @ApiModelProperty("汉语简拼")
    private String pinyin;

    @ApiModelProperty("父ID")
    private Long parentId;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("修改时间")
    private LocalDateTime changedAt;

    @ApiModelProperty("修改人")
    private String changedBy;

    @ApiModelProperty("乐观锁")
    private Integer version;
}
