package cn.strong.letao.work.order.model.request.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author ：wangjie
 * @date ：2022/9/24 10:12
 */
@Data
@ApiModel("工单备注修改记录")
public class UpdateRemarkRecordReq implements Serializable {
    @ApiModelProperty(value = "工单备注")
    private String remark;

    @ApiModelProperty(value = "修改时间")
    private Date updateDate;

    @ApiModelProperty(value = "修改人姓名")
    private String name;

    @ApiModelProperty(value = "修改人erp号")
    private String erpSn;
}
