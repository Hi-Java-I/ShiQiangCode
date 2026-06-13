package com.drstrong.health.user.dto.request.activity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/5/16 9:43
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("查询账号有权限的机构信息")
public class QueryAuthOrgInfoRequest implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("项目Id")
    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    @ApiModelProperty("用户Id")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @ApiModelProperty("机构等级")
    private Integer orgLevel;

    @ApiModelProperty("查询关键字")
    private String queryKeyword;
}
