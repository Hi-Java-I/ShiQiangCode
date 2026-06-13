package cn.strong.letao.work.order.model.response;

import cn.strong.common.enums.BaseCode;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.constants.WorkOrderType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 查询工单列表响应
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 17:35.
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel("查询工单详情响应")
@Data
public class SelectWorkOrderResponse extends SelectWorkOrderListResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("工单来源")
    protected Integer source;

    @ApiModelProperty("工单来源名称")
    protected String sourceName;

    @ApiModelProperty("备注")
    protected String remark;

    @ApiModelProperty("工单所属会话ID")
    protected String sessionId;

    public String getSourceName() {
        if (Objects.equals(this.getType(), WorkOrderType.CUSTOM.getCode())) {
            return getSourceUserName();
        }
        return BaseCode.getNameByCode(WorkOrderSource.class, getSource());
    }
}
