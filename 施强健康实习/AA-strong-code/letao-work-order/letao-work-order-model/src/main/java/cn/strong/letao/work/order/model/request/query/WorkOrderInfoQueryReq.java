package cn.strong.letao.work.order.model.request.query;

import cn.strong.common.base.SortedPageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("工单查询入参")
public class WorkOrderInfoQueryReq extends SortedPageRequest implements Serializable {

    @ApiModelProperty(value = "工单所属用户的ERP员工号")
    private String belongUserErpSn;

    @ApiModelProperty(value = "所属用户的用户中心id")
    private String belongUserId;

    @ApiModelProperty(value = "工单所属用户id")
    private Long longBelongUserId;

    @ApiModelProperty(value = "工单id")
    private Long workOrderId;

    @ApiModelProperty(value = "工单id")
    private List<Long> workOrderIdList;

    @ApiModelProperty(value = "工单业务类型")
    private Integer businessType;

    @ApiModelProperty(value = "工单业务类型列表")
    private List<Integer> businessTypeList;

    @ApiModelProperty(value = "工单状态列表")
    private List<Integer> stateList;

    @ApiModelProperty(value = "工单状态")
    private Integer state;

    @ApiModelProperty(value = "工单子状态")
    private Integer subState;

    @ApiModelProperty(value = "转交状态 0-未转交，1-转交")
    private Integer transferFlag;

    @ApiModelProperty("医患群id")
    private String doctorPatientGroupId;

    @ApiModelProperty("私聊群组id")
    private String assistantPatientGroupId;

    @ApiModelProperty(value = "创建时间-开始")
    private Date createTimeStart;

    @ApiModelProperty(value = "创建时间-结束")
    private Date createTimeEnd;

    @ApiModelProperty(value = "分配时间-开始")
    private Date allocateTimeStart;

    @ApiModelProperty(value = "分配时间-结束")
    private Date allocateTimeEnd;

    @ApiModelProperty(value = "处理时间-开始")
    private Date dealTimeStart;

    @ApiModelProperty(value = "处理时间-结束")
    private Date dealTimeEnd;

    @ApiModelProperty(value = "结束时间-开始")
    private Date completeTimeStart;

    @ApiModelProperty(value = "结束时间-结束")
    private Date completeTimeEnd;

    @ApiModelProperty("医生/患者姓名")
    private String name;

    @ApiModelProperty("工单类型 1001:销售 1002:健管")
    private Integer type;

    @ApiModelProperty("患者ID")
    private Long ucPatientId;

    @ApiModelProperty("医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("患者ID列表")
    private List<Long> ucPatientIdList;

    @ApiModelProperty("医生ID列表")
    private List<Long> ucDoctorIdList;

    @ApiModelProperty("工单处理人姓名")
    private String acceptorName;

    @ApiModelProperty("查询一期工单类型-兼容茴茴老版本app 1:是 查询一期工单 其他值:查询所有工单")
    private Integer isOldType;

    @ApiModelProperty("修改时间排序 0:正序 1:倒序")
    private Integer orderByModifiedOn;

    @ApiModelProperty("是否有效 0:无效 1:有效")
    private Integer isValid;

    @ApiModelProperty("工单状态标签：1-自动完成；2-健管完成")
    private Integer stateTag;

    @ApiModelProperty("工单分配标签：1-未处理；2-未处理未完成；3-已处理未完成；")
    private Integer allocateTag;

    @ApiModelProperty("被分配次数类型：1-1次；2-2次；3-3次；4-4次；5-5次及5次以上")
    private Integer allocatedNumType;

    @ApiModelProperty("几小时未分配标志：2-2小时未分配")
    private Integer unAllocatedFlag;

    @ApiModelProperty("排序类型：0:正序 1:倒序")
    private Integer sortType;

    @ApiModelProperty("提醒人姓名")
    private String reminder;

    @ApiModelProperty("工单挂起标签：0-不挂起；1-主动挂起；2-自动挂起")
    private Integer suspendTag;

    @ApiModelProperty("工单挂起标签列表")
    private Set<Integer> suspendTags;

    @ApiModelProperty(value = "最多查询的记录数")
    private Integer limit;

    @ApiModelProperty("关联工单标识")
    private Long relationSign;

    @ApiModelProperty(value = "父类BD工单ID")
    private Long parentWorkOrderId;

    @ApiModelProperty("疗效跟踪-用药计划id")
    private Set<String> patientMedicationScheduleIds;

    @ApiModelProperty("疗效反馈-处方id")
    private Set<Long>  prescriptionIds;

    @ApiModelProperty("疗效反馈-处方序列号")
    private Set<String> serialNumbers;
}
