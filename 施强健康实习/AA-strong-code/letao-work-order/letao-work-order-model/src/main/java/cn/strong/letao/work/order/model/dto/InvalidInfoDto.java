package cn.strong.letao.work.order.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author wangjie
 * 2023/3/21 15:00
 */
@Data
@ApiModel("工单失效信息")
public class InvalidInfoDto implements Serializable {

    @ApiModelProperty("工单id")
    private Long workOrderInfoId;
    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;
    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;
    @ApiModelProperty("BDID")
    private Long ucBDId;
    @ApiModelProperty("工单业务类型")
    private Integer businessType;
    @ApiModelProperty("创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdOn;
    @ApiModelProperty("失效时间/完成时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;
    @ApiModelProperty("是否沟通:0未沟通 1沟通")
    private Integer isCommunicate;
}
