package com.drstrong.health.assistant.model.response;

import com.drstrong.health.imapi.domain.vo.GroupMemberInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * @author zzw
 * @since 2022/9/19
 */
@Data
@ApiModel("处理中工单信息")
public class ProcessingWorkOrderVO implements Serializable {
    @ApiModelProperty("工单id")
    private String workOrderId;

    @ApiModelProperty("挂起数量")
    private Integer suspendNumber = 0;

    @ApiModelProperty("手动挂起数量")
    private Integer suspendManualNumber = 0;

    @ApiModelProperty("自动挂起数量")
    private Integer suspendAutoNumber = 0;

    @ApiModelProperty("挂起的工单ID")
    private Set<Long> suspendWorkOrderIds;

    @ApiModelProperty("群聊id")
    private String groupId;

    @ApiModelProperty("私聊id")
    private String assistantPatientGroupId;

    @ApiModelProperty("导诊群id")
    private String guideConsultGroupId;

    @ApiModelProperty("医生私聊群id")
    private String doctorDaGroupId;

    @ApiModelProperty("群聊类型")
    private Integer groupType;

    @ApiModelProperty("群聊名称")
    private String groupName;

    @ApiModelProperty("群聊最后一条聊天")
    private ChatRecordVO chatRecord;

//    @ApiModelProperty("工单信息")
//    private List<GroupWorkOrderVO> groupWorkOrders;

    @ApiModelProperty("群成员头像")
    private List<String> headerUrlList;

    @ApiModelProperty(value = "医生信息")
    private GroupMemberInfoVO doctorInfo;

    @ApiModelProperty(value = "患者信息")
    private GroupMemberInfoVO patientInfo;

    @ApiModelProperty(value = "销售信息")
    private List<GroupMemberInfoVO> assistantInfos;

    @ApiModelProperty(value = "医助信息")
    private List<GroupMemberInfoVO> doctorAssistantInfos;

    @ApiModelProperty("工单id列表")
    private List<String> workOrderIdList;

    @ApiModelProperty("工单类型列表")
    private List<Integer> businessTypeList;

    @ApiModelProperty("医院名称")
    private String hospitalFollowName = "杭州桐庐施强互联网医院";

    @ApiModelProperty("医院图片")
    private String hospitalFollowUrl = "https://file.drstrong.cn/frontend/hospital-zj/strong.png";

    @ApiModelProperty("是否投诉 0否 1是")
    private Integer isComplaint = 0;
}
