package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

@ApiModel("中台部门查询返回")
public class DptInfo {
    /**
     * 部门id
     */
    @ApiModelProperty(value = "部门id")
    public String dptId;

    /**
     * 部门名称
     */
    @ApiModelProperty(value = "部门名称")
    public String dptName;

    /**
     * 部门编号
     */
    @ApiModelProperty(value = "部门编号")
    public String dptCode;

    /**
     * 部门下的员工
     */
    @ApiModelProperty(value = "部门下的员工")
    public List<UserInfo> userInfo;

    /**
     * 部门子集
     */
    @ApiModelProperty(value = "部门子集")
    public List<DptInfo> dptChildren;

    public static class UserInfo {
        /**
         * 员工编号
         */
        @ApiModelProperty(value = "员工编号")
        public String userSn;

        /**
         * 员工名称
         */
        @ApiModelProperty(value = "员工名称")
        public String userName;

        /**
         * 员工ID
         */
        @ApiModelProperty(value = "员工ID")
        public String userId;
    }
}
