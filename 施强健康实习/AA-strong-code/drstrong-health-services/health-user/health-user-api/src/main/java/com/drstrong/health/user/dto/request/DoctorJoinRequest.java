package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author wuheng
 */
@Data
public class DoctorJoinRequest implements Serializable {

    private static final long serialVersionUID = 689782964620442388L;
    @ApiModelProperty("项目id")
    @NotBlank(message = "项目id不能为空")
    private Long projectId;

    @ApiModelProperty("用户类型")
    @NotNull(message = "用户类型不能为空")
    private Integer userType;

    @ApiModelProperty("医生ucId")
    @NotNull(message = "用户类型不能为空")
    private Long ucUserId;

}
