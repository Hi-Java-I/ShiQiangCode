package com.drstrong.health.assistant.model.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;


@Data
public class LeTaoWorkOrderDTO implements Serializable {

    private Long id;
    private String title;
    private Integer businessType;
    private Integer type;
    private Integer priority;
    private Integer source;
    private Integer state;
    private Long parentId;
    private Integer systemId;
    private String remark;
    private Integer beLongUserId;
    private Integer completeUserId;
    private Date startTime;
    private Date timeoutTime;
    private Date complateTime;
    private Integer duration;
    private Date createdOn;
    private Long createBy;
    private Date modifyOn;
    private Long modifyBy;
    private boolean isDeleted;
    private Integer tenanId;
    private WorkOrderExtraInfoDTO extraInfo;
}
