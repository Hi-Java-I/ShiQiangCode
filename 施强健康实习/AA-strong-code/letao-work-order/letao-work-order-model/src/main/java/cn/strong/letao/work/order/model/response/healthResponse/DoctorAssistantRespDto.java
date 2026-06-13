package cn.strong.letao.work.order.model.response.healthResponse;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: zsy
 * @Date: 2024/8/16 14:34
 */
@Data
@ApiModel("医助用户信息")
public class DoctorAssistantRespDto {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("用户中心的用户id")
    private Long ucUserId;
    @ApiModelProperty("真实姓名")
    private String realName;
    @ApiModelProperty("ERP ID")
    private String erpId;
    @ApiModelProperty("部门id")
    private Long departmentId;
    @ApiModelProperty("部门名称")
    private String departmentName;
    @ApiModelProperty("公司Id")
    private Long companyId;
    @ApiModelProperty("公司名称")
    private String companyName;
    @ApiModelProperty("职位Id")
    private Long jobId;
    @ApiModelProperty("职位名称")
    private String jobName;
    @ApiModelProperty("账户状态0:正常，1:停用")
    private Integer accountStatus;
    @ApiModelProperty("坐班状态0:坐班中，1:休息")
    private Integer shiftStatus;
    @ApiModelProperty("创建时间")
    private Date createdAt;
    @ApiModelProperty("创建人")
    private Long createdBy;
    @ApiModelProperty("修改时间")
    private Date changedAt;
    @ApiModelProperty("修改人")
    private Long changedBy;
    @ApiModelProperty("是否删除 0：正常 1：删除")
    private Integer delFlag;
    @ApiModelProperty("医助工单类型 1:医助医生 2:测试医助 3:销售医助")
    private Integer workOrderType;
    @ApiModelProperty("环信ID")
    private String emUserId;
}