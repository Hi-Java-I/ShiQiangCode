package com.drstrong.health.user.vo.doctorassistant;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.utils.UserUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel("医助用户信息")
public class DaDoctorAssistantVO {
    @ApiModelProperty("id")
    private Long id;

    /**
     * 用户中心的用户id
     */
    @ApiModelProperty("用户中心的用户id")
    private Long ucUserId;

    /**
     * 真实姓名
     */
    @ApiModelProperty("真实姓名")
    private String realName;

    /**
     * ERP ID
     */
    @ApiModelProperty("ERP ID")
    private String erpId;

    /**
     * 部门id
     */
    @ApiModelProperty("部门id")
    private Long departmentId;

    /**
     * 部门ids，包含主岗和兼岗，用,分割
     */
    @ApiModelProperty("部门ids，包含主岗和兼岗，用,分割")
    private String departmentIds;

    /**
     * 部门名称
     */
    @ApiModelProperty("部门名称")
    private String departmentName;

    /**
     * 公司Id
     */
    @ApiModelProperty("公司Id")
    private Long companyId;

    /**
     * 公司名称
     */
    @ApiModelProperty("公司名称")
    private String companyName;

    /**
     * 职位Id
     */
    @ApiModelProperty("职位Id")
    private Long jobId;

    /**
     * 职位名称
     */
    @ApiModelProperty("职位名称")
    private String jobName;

    /**
     * 账户状态0:正常，1:停用
     */
    @ApiModelProperty("账户状态0:正常，1:停用")
    private Integer accountStatus;

    /**
     * 坐班状态0:坐班中，1:休息
     */
    @ApiModelProperty("坐班状态0:坐班中，1:休息")
    private Integer shiftStatus;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private Date createdAt;

    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    private Long createdBy;

    /**
     * 修改时间
     */
    @ApiModelProperty("修改时间")
    private Date changedAt;

    /**
     * 修改人
     */
    @ApiModelProperty("修改人")
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    @ApiModelProperty("是否删除 0：正常 1：删除")
    private Integer delFlag;

    @ApiModelProperty("医助工单类型 1:医助医生 2:测试医助 3:销售医助")
    private Integer workOrderType;
    /**
     * 环信ID
     */
    @ApiModelProperty("环信ID")
    private String emUserId;


    public String getEmUserId() {
        return UserUtil.getEmUserId(ucUserId, AccountTypeEnum.DOCTOR_ASSISTANT.getValue());
    }
}
