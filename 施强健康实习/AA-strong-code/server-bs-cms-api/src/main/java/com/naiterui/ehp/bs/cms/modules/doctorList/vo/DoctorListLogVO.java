package com.naiterui.ehp.bs.cms.modules.doctorList.vo;

import lombok.Data;

import java.util.Date;

@Data
public class DoctorListLogVO {

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 操作人
     */
    private String operationName;

    /**
     * 操作内容
     */
    private String operationLog;

    /**
     * 操作时间
     */
    private Date operationTime;
}
