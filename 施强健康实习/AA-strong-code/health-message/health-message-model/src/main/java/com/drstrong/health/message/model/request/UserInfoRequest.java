package com.drstrong.health.message.model.request;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserInfoRequest implements Serializable {
    private static final long serialVersionUID = 202601061121523523L;

    private Long ucUserId;

    private Long userId;

    private Integer userType;

    private String erpId;

    private String name;
}
