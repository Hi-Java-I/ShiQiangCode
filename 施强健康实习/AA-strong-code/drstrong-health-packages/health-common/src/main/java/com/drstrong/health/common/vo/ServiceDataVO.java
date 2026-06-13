package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "服务数据VO")
public class ServiceDataVO {
    @ApiModelProperty("id类型 1:BD部门 2:BD")
    private Integer idType;

    @ApiModelProperty("组织部门id")
    private Long hId;

    @ApiModelProperty("组织人员/部门名称")
    private String hName;

    @ApiModelProperty("服务患者数")
    private Integer patientCnt;

    @ApiModelProperty("服务医生数")
    private Integer doctorCnt;

    @ApiModelProperty("服务产生销售额")
    private BigDecimal sales;

    @ApiModelProperty("邀请患者数")
    private Integer invitationCnt;

    @ApiModelProperty("邀请后注册患者")
    private Integer registerCnt;

    @ApiModelProperty("总工单数")
    private Integer workOrderCnt;

    @ApiModelProperty("待处理/处理中工单")
    private Integer pendingAndProcessingWorkOrderCnt;

    @ApiModelProperty("已完成工单")
    private Integer completedWorkOrderCnt;

    @ApiModelProperty("已失效工单")
    private Integer invalidWorkOrderCnt;

    @ApiModelProperty("活跃客户数")
    private Long activeCnt;

    @ApiModelProperty("备案客户数")
    private Long recordCnt;

    @ApiModelProperty("新增备案客户数")
    private Long recordClientNum;

    @ApiModelProperty("扫码患者数")
    private Long scanCodePatientNum;

    @ApiModelProperty("建档患者数")
    private Long registerPatientNum;

    @ApiModelProperty("服务患者数")
    private Long servicePatientNum;

    @ApiModelProperty("服务患者人次")
    private Long servicePatientCnt;

    @ApiModelProperty("服务客户数")
    private Long serviceClientNum;

    @ApiModelProperty("服务客户人次")
    private Long serviceClientCnt;

    @ApiModelProperty("应复诊人数")
    private Long shouldConsultNum;

    @ApiModelProperty("线上复诊数")
    private Long onlineConsultCnt;

    @ApiModelProperty("线下预约数")
    private Long offlineReserveCnt;

    @ApiModelProperty(value = "处理中台接口返回结果用", hidden = true)
    private String erpId;

    @ApiModelProperty("销售代表id,组织架构id拼接，导出数据用")
    private String content;

}
