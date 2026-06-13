package com.drstrong.health.eventcenter.maxwel.dto;



import lombok.Data;

import java.util.Date;

@Data
public class WorkOrderInfoDTO {
    private Long id;
    private String title;
    private Integer type;
    private Integer priority;
    private Integer source;
    private Integer state;
    private Long parentId; // changed from parent_id
    private Integer businessType; // changed from business_type
    private Integer systemId; // changed from system_id
    private String remark;
    private Long belongUserId; // changed from belong_user_id
    private Date startTime; // changed from start_time
    private Date timeoutTime; // changed from timeout_time
    private Date completeTime; // changed from complete_time
    private Long completeUserId; // changed from complete_user_id
    private Long duration;
    private Object extraInfo; // changed from extra_info
    private Date createdOn; // changed from created_on
    private Long createdBy; // changed from created_by
    private Date modifiedOn; // changed from modified_on
    private Long modifiedBy; // changed from modified_by
    private Integer isDeleted; // changed from is_deleted
    private Date dealTime; // changed from deal_time
    private Object subState; // changed from sub_state
    private Integer tenantId; // changed from tenant_id
    private Integer subStateSecondState; // changed from sub_state_secondState
    private String extraInfoDoctorPatientGroupId; // changed from extra_info_doctorPatientGroupId
    private String extraInfoAssistantPatientGroupId; // changed from extra_info_assistantPatientGroupId
    private Long extraInfoUcPatientId; // changed from extra_info_ucPatientId
    private Long extraInfoUcDoctorId; // changed from extra_info_ucDoctorId
    private String taskTagIds; // changed from task_tag_ids
    private String parentPath; // changed from parent_path
    private Integer taskCompleteProgress; // changed from task_complete_progress
    private String taskExtraInfo; // changed from task_extra_info
    private Integer taskTypeId; // changed from task_type_id
    private String bizId; // changed from biz_id
    private Integer allocatedNum; // changed from allocated_num
    private Integer stateTag; // changed from state_tag
    private Integer extraInfoIsCommunicate; // changed from extra_info_is_communicate

}
