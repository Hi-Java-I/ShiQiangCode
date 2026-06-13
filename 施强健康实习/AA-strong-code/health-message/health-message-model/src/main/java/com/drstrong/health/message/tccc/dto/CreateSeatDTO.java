package com.drstrong.health.message.tccc.dto;

import lombok.Data;

/**
 * @author lx
 * @date 2023/2/6 9:39
 */
@Data
public class CreateSeatDTO {
    /**
     * 名字，必填
     */
    private String name;
    /**
     * 电话，非必填，但是患者回拨功能此字段不能为空
     */
    private String phone;
    /**
     * email，必填
     */
    private String email;

    /**
     * 客服工号，这里使用用户erpId，必填
     */
    private String staffNumber;

    /**
     * 用户坐席角色
     */
    private Integer userRole;

    /**
     * 用户id
     */
    private Long ucUserId;

}
