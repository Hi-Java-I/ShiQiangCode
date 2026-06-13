package cn.strong.letao.work.order.model.response;

import cn.strong.common.enums.BaseCode;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.model.bo.SubStateBo;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 查询工单列表响应
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 17:35.
 */
@ApiModel("查询工单列表响应")
@Data
public class SelectWorkOrderListResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("工单ID")
    private String id;
    @ApiModelProperty("工单标题")
    private String title;
    @ApiModelProperty("工单类型名称")
    private String typeName;
    @ApiModelProperty("工单类型")
    private Integer type;

    @ApiModelProperty("工单编号，也是工单ID")
    private String no;

    @ApiModelProperty("工单状态名称")
    private String stateName;
    @ApiModelProperty("工单状态")
    private Integer state;

    @ApiModelProperty("工单主状态")
    private Integer mainState;

    @ApiModelProperty("工单等级名称")
    private String priorityName;
    @ApiModelProperty("工单等级")
    private Integer priority;

    @ApiModelProperty("工单创建人ID")
    private Long sourceUserId;

    @ApiModelProperty("工单创建人名称")
    private String sourceUserName;

    @ApiModelProperty("工单处理人ID")
    private Long belongUserId;

    @ApiModelProperty("工单处理人名称")
    private String belongUserName;

    @ApiModelProperty("工单创建时间,格式:yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @ApiModelProperty("工单开始时间,格式:yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @ApiModelProperty("工单超时时间,格式:yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timeoutTime;

    @ApiModelProperty("子状态:1已解决 2未解决 3无需解决 4条件失效 5超时失效 6已过期")
    private String subState;

    @ApiModelProperty("工单流程标题")
    private String processTitle;

    @ApiModelProperty("业务工单类型 1-私聊工单 2-建档工单 3-随访确认工单 4-疗效追踪工单 20-自定义工单")
    private Integer businessType;

    @ApiModelProperty("业务工单类型名称")
    private String businessTypeName;

    @ApiModelProperty("扩展信息")
    private String extraInfo;

    @ApiModelProperty("是否显示已超时（目前用于自定义工单）")
    private Boolean hasExpired;

    @ApiModelProperty("工单备注")
    private String remark;

    public String getTypeName() {
        return BaseCode.getNameByCode(WorkOrderType.class, getType());
    }

    public Integer getState() {
        // 自定义工单显示状态逻辑
        if (Objects.equals(WorkOrderType.CUSTOM.getCode(), this.type)) {
            if (Boolean.TRUE.equals(this.hasExpired)) {
                return WorkOrderState.EXPIRED.getCode();
            }
        } else if (StringUtils.isNotBlank(this.subState) && isPending(this.state)) {
            SubStateBo subStateBo = JSON.parseObject(this.subState, SubStateBo.class);
            if (Objects.nonNull(subStateBo) && Objects.equals(SecondStateEnum.EXPIRED.getCode(), subStateBo.getSecondState())) {
                return WorkOrderState.EXPIRED.getCode();
            }
        }
        return state;
    }

    public Integer getMainState() {
        return this.state;
    }

    private boolean isPending(Integer state) {
        return Objects.equals(WorkOrderState.PENDING.getCode(), state);
    }

    public String getStateName() {
        return BaseCode.getNameByCode(WorkOrderState.class, getState());
    }

    public String getPriorityName() {
        return BaseCode.getNameByCode(WorkOrderPriority.class, getPriority());
    }

    public String getBusinessTypeName() {
        return BaseCode.getNameByCode(WorkOrderBusinessType.class, getBusinessType());
    }
}
