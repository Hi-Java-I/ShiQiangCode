package com.naiterui.ehp.bs.cms.modules.doctorList.vo;

import lombok.Data;

import java.util.Date;

@Data
public class DoctorListCountVO {


    /**
     * 名单名称
     */
    private String listName;

    /**
     * 操作内容
     */
    private String count;

    /**
     * 操作时间
     */
    private Date updateTime;
}
