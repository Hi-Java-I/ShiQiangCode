package com.naiterui.ehp.bs.cms.modules.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("bank_card")
public class BankCard implements Serializable {

    private static final long serialVersionUID = 8526237280712447584L;

    private long id;
    private long userId;   // 用户ID(医生ID，或商务代表ID)
    private String name;
    private String bankName;  // 银行名称
    private String bankCardNum;// 银行卡号
    private long bankId;  // 银行外键ID(关联银行词典表bank.bId)
    private int userType;  // 用户类型(0,商务代表；1,医生)
    private Date createdAt;
    private Date changedAt;
    private Integer isDefault;
    private String branch; // 银行卡支行信息

    /**
     * 银行卡类型（0：本人卡，1：亲属卡）
     */
    private Integer cardType;
}