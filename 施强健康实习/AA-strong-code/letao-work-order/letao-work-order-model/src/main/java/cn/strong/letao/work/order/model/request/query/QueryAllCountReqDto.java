package cn.strong.letao.work.order.model.request.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author wangjie
 * 工单数查询
 */
@ApiModel("工单数查询")
@Data
public class QueryAllCountReqDto implements Serializable {

    @ApiModelProperty("erp号")
    private String erpSn;

    @ApiModelProperty("状态列表")
    private List<Integer> stateList;

    @ApiModelProperty("工单类型 1001:回复工单(销售工单) 1002:跟进工单(健管工单) 1004:代办")
    private Integer type;

    @ApiModelProperty("业务类型")
    private Integer businessType;

    @ApiModelProperty("医生ID列表")
    private List<Long> ucDoctorIdList;

}
