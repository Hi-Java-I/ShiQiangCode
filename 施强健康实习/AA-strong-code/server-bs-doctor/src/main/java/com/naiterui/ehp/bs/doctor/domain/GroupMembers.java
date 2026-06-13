package com.naiterui.ehp.bs.doctor.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: lw
 * @Date: 2020/8/25
 * @Description:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupMembers {
/**
     *   1 医生，2患者，3医助*/


    private Integer mType;
/**
     * id*/


    private Long mId;
/**
     * 名字*/


    private String mName;
/**
     * 头像地址*/


    private String mHeadUrl;
/**
     * 创建时间
     */

    private Long createTime;

/**
     * 用户中心id*/


    private Long ucUserId = 0L;

}
