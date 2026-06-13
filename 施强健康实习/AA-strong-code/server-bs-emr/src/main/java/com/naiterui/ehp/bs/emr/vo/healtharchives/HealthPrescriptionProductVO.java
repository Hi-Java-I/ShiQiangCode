package com.naiterui.ehp.bs.emr.vo.healtharchives;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author xialiang
 * @Description
 * @date Created in 14:28 2021/8/26
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class HealthPrescriptionProductVO {
    @ApiModelProperty(value = "健康辅助方ID")
    private Long id;

    @ApiModelProperty(value = "订单id")
    private String orderId;
    @ApiModelProperty(value = "健康辅助方创建时间")
    private Date createdAt;
    @ApiModelProperty(value = "药品名称")
    private String commonName;
    @ApiModelProperty(value = "状态，0：未购，1：已购买，2：待支付, 4:已取消, 5:已删除")
    private Integer status;

    @ApiModelProperty(value = "处方编号 ")
    private String serialNumber;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "患者头像")
    private String patientHeadUrl;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "1-海南 2-桐庐")
    private Integer agencyId;

    private List<String> productNames;

    @ApiModelProperty(value = "处方购买状态，0未购、1已购、2失效")
    private Integer buyStatus;

    @ApiModelProperty(value = "售后状态，0未售后、1售后")
    private Integer refundStatus = 0;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "是否退款，0未退款、1退款")
    private Integer haveRefunded = 0;
}
