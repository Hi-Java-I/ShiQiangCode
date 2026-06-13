package cn.strong.letao.work.order.model.request.complete;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author Mars
 * @date 2023/8/23 9:12
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BizCompleteEventReq extends WorkOrderEventReq {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("工单类型")
    private Integer type;

    @NotNull(message = "工单业务类型不能为空")
    @ApiModelProperty("工单业务类型")
    private Integer businessType;

    @NotNull(message = "患者ID不能为空")
    @ApiModelProperty("患者ID")
    private Long ucPatientId;

    @ApiModelProperty("医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("内容")
    private WorkOrderContent content;

    /**
     * 复诊提醒：（businessType=6时），枚举值为：1-BD在群聊/私聊/虚拟电话回复；2-患者与同个医生的问诊、续方申请、预约单（发起申请即算）
     * 开通预约：（businessType=15时），枚举值为：1-BD/医生设置出诊时间且打开复诊预约开关；2-BD选择“已与医生沟通，暂不开通”
     */
    @ApiModelProperty("该工单业务类型下的完成类型，具体值由调用方决定")
    private Integer completeType;

}
