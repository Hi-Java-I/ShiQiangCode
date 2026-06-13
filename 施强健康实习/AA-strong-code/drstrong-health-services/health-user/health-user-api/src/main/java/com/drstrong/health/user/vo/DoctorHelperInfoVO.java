package com.drstrong.health.user.vo;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 医生辅助号信息VO
 */
@Data
public class DoctorHelperInfoVO {

    /**
     * 用户id
     */
    private Long id;

    /**
     * 用户中心id
     */
    private Long ucUserId;

    /**
     * 姓名
     */
    private String realName;

    /**
     * 手机
     */
    private String phone;

    /**
     * 绑定医生id
     */
    private Long doctorId;

    /**
     * 绑定医生姓名
     */
    private String doctorName;

    /**
     * 添加时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;

    /**
     * 账号状态
     */
    private Integer accountStatus;

    /**
     * 密码
     */
    private String password;

    /**
     * 绑定医生列表
     */
    private List<DoctorInfoVO> bindDoctorList;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class DoctorInfoVO {

        /**
         * 医生id
         */
        private Long doctorId;

        /**
         * 医生姓名
         */
        private String doctorName;

    }

}
