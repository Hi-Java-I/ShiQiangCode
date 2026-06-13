package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("数据权限 DTO")
public class BsDataPermissionDTO implements Serializable {
    private static final long serialVersionUID = 3715655704067250215L;
    /**
     * 主键
     */
    @ApiModelProperty("id")
    private Long id;

    /**
     * erpId
     */
    @ApiModelProperty("erpId")
    private String erpId;

    /**
     * 部门ID集合
     */
    @ApiModelProperty("权限部门集合")
    private List<Integer> deptIds;
}
