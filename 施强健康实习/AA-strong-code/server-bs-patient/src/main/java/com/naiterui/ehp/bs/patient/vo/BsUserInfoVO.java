package com.naiterui.ehp.bs.patient.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: zkp
 * @date: 2021/9/15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BsUserInfoVO {
    /**
     *   1 医生，2患者，3医助
     */
    private Integer mType;
    /**
     * id
     */
    private Long mId;
    /**
     * 名字
     */
    private String mName;
    /**
     * 头像地址
     */
    private String mHeadUrl;
    /**
     * 创建时间
     */
    private Long createTime;

    /**
     * 用户中心Id
     */
    private Long ucUserId = 0L;

    /**
     * erpId
     */
    private String erpId;

}