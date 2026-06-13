package com.drstrong.health.user.dto.request.activity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/5/15 14:18
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("保存项目机构 请求参数")
public class SaveProjectOrgRequest implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("项目id")
    @NotNull(message = "项目id不能为空")
    private Long projectId;

    @ApiModelProperty("父机构id")
    private Long parentOrgId;

    @ApiModelProperty("机构名称")
    @NotBlank(message = "机构名称不能为空")
    @Length(max = 50, message = "机构名称不能超过50字符")
    private String orgName;

    @ApiModelProperty("负责人名称")
    @NotBlank(message = "负责人名称不能为空")
    @Length(max = 20, message = "负责人名称不能超过20字符")
    private String leaderName;

    @ApiModelProperty("计划任务数")
    private Integer planTaskCount;

    @ApiModelProperty("操作人Id")
    @NotNull(message = "操作人Id不能为空")
    private Long operatorId;

    @ApiModelProperty(value = "机构层级，内部使用，不对外暴露", hidden = true)
    private Integer orgLevel;
}
