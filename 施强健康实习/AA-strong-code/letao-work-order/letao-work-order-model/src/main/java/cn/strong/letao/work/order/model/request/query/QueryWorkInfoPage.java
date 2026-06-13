package cn.strong.letao.work.order.model.request.query;

import cn.strong.common.base.SortedPageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author ：jiangHaoTing
 * @date ：2022/9/24 14:48
 */

@ApiModel("根据健管的信息，工单状态，查询工单列表参数")
@Data
public class QueryWorkInfoPage extends SortedPageRequest implements Serializable {
    @ApiModelProperty(value = "工单所属用户的ERP员工号")
    private String belongUserErpSn;
    @ApiModelProperty(value = "所属用户的用户中心id")
    private String belongUserId;
    @ApiModelProperty(value = "工单所属用户ID", hidden = true)
    private Long longBelongUserId;
    @ApiModelProperty("患者ID")
    private Long ucPatientId;
    @ApiModelProperty("医生ID")
    private Long ucDoctorId;
    @ApiModelProperty("查询类型")
    private Integer selectType;
    @ApiModelProperty("工单id")
    private Long workOrderId;
    @ApiModelProperty("患者姓名/医生姓名")
    private String queryName;
    @ApiModelProperty("工单业务类型")
    private Integer businessType;
    @ApiModelProperty("提醒人姓名 (模糊查询)")
    private String reminder;

}
