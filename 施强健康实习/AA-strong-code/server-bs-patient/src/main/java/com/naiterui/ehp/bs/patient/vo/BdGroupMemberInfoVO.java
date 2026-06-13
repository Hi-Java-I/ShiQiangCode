package com.naiterui.ehp.bs.patient.vo;

import lombok.Data;

@Data
public class BdGroupMemberInfoVO {

    /**
     * 姓名
     */
    private String userName;

    /**
     * 用户中心的用户id
     */
    private Long ucUserId;

    /**
     * 头像
     */
    private String headUrl;

}