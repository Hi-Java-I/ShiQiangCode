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
 * @date 2025/5/15 12:01
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("活动管理-机构删除的参数")
public class ProjectOrgDeleteRequest implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("机构id")
    @NotNull(message = "机构id不能为空")
    private Long orgId;

    @ApiModelProperty("操作人id")
    @NotNull(message = "操作人id不能为空")
    private Long operateId;
}
