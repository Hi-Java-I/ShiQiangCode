package cn.strong.letao.work.order.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/8/12 16:36
 */
@Data
@ApiModel("erp员工基础信息")
public class ErpStaffBaseResponse {

    @ApiModelProperty("员工档案号")
    private String staffSn;
    @ApiModelProperty("员工姓名")
    private String trueName;
    @ApiModelProperty("公司ID")
    private Long companyId;
    @ApiModelProperty("公司名称")
    private String companyName;
    @ApiModelProperty("部门Id")
    private Long dptId;
    @ApiModelProperty("部门名称")
    private String dptName;
    @ApiModelProperty("部门层级")
    private Integer dptLevel;
    @ApiModelProperty("岗位ID")
    private Long jobId;
    @ApiModelProperty("岗位名称")
    private String jobName;
    @ApiModelProperty("大区ID")
    private Long majorAreaId;
    @ApiModelProperty("大区名称")
    private String majorAreaName;
    @ApiModelProperty("员工状态, 01:实习生,02:带训期,03:试用期,04:已转正,07:兼职,10:外包,98:拟离职,99:离职")
    private Integer stuffState;
    @ApiModelProperty("入职日期")
    private String hireDate;
    @ApiModelProperty("转正日期")
    private String regularDate;
    @ApiModelProperty("离职日期")
    private String leaveDate;
    @ApiModelProperty("是否删除")
    private Boolean flag;
    @ApiModelProperty("是否主岗")
    private Boolean isMain;
    private String weight;
}
