package cn.strong.letao.work.order.model.request.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author ：jiangHaoTing
 * @date ：2022/9/24 10:12
 */
@Data
@ApiModel("根据健管，医生，患者的信息查询关联待处理/处理中的工单查询入参")
public class QueryWorkOrderReq implements Serializable {

    @ApiModelProperty(value = "工单所属用户的ERP员工号")
    private String belongUserErpSn;
    @ApiModelProperty(value = "工单所属用户id")
    private String belongUserId;
    @ApiModelProperty("患者ID")
    private Long ucPatientId;
    @ApiModelProperty("医生ID")
    private Long ucDoctorId;
    @ApiModelProperty("工单id")
    private Long workOrderId;
    @ApiModelProperty("患者姓名/医生姓名")
    private String queryName;
    @ApiModelProperty("工单业务类型")
    private Integer businessType;

}
