package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@ApiModel("销售端数据权限 VO类")
public class BsDataPermissionVO implements Serializable {
    private static final long serialVersionUID = 6186586587263061046L;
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
    @ApiModelProperty("部门ID集合")
    private List<Integer> deptIds;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    private Long createdBy;

    /**
     * 修改时间
     */
    @ApiModelProperty("修改时间")
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    @ApiModelProperty("修改人")
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    @ApiModelProperty("否删除 0：正常 1：删除")
    private Integer delFlag;
}
