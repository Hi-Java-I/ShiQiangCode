package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 协定方删除请求参数
 * @author wangjie
 */
@ApiModel("协定方删除请求参数")
@EqualsAndHashCode(callSuper = true)
@Data
public class AgreementDeleteEventReq extends WorkOrderEventReq {

    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String ucDoctorName;

    @ApiModelProperty("协定方编号")
    private List<String> orderSn;

    @ApiModelProperty("失效类型 1:协定方删除 2:医生换绑 3:协定方更换医生")
    private Integer invalidType;

}
