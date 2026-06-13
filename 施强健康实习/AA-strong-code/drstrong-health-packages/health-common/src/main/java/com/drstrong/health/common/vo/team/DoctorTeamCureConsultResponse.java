package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@ApiModel("医生团队数据-问诊明细列表")
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorTeamCureConsultResponse {

    @ApiModelProperty(value = "问诊id")
    private Long cureConsultId;

    @ApiModelProperty(value = "业务ID")
    private String businessId;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "医生头像")
    private String doctorHeadImg;

    @ApiModelProperty(value = "患者ucId")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者真实姓名")
    private String patientName;

    @ApiModelProperty(value = "患者昵称")
    private String nickName;

    @ApiModelProperty(value = "展示的 患者姓名")
    private String formatPatientName;

    @ApiModelProperty(value = "问诊时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date cureConsultTime;

    @ApiModelProperty(value = "问诊费")
    private BigDecimal consultPrice;

    @ApiModelProperty(value = "格式化后 展示价格  示例 19元/次")
    private String formatConsultPrice;

    @ApiModelProperty("问诊状态：0待问诊（待支付）、1进行中、2问诊自动结束、3超时自动取消，4医生手动取消，5待接诊，21医生主动关闭，22医生拒诊，23医生超时未接诊")
    private Integer consultStatus;

    @ApiModelProperty("退款标识 0-未退款 1-退款")
    private Integer refundStatus;

    @ApiModelProperty("业务状态：问诊状态值：1-进行中  2-已完成  3-超时退款   处方状态值：0-未购买 1-已购买 2-已售后   案例分享状态值：0-待审核  1-已审核")
    private Integer businessStatus;

    @ApiModelProperty("业务状态：问诊状态值：1-进行中  2-已完成  3-超时退款   处方状态值：0-未购买 1-已购买 2-已售后   案例分享状态值：0-待审核  1-已审核")
    private String businessStatusValue;

}
