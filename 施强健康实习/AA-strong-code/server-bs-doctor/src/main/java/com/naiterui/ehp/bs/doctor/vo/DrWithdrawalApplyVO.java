/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

import java.util.Date;

/**
 * 提现申请VO
 * @author guoyongxiang
 * @since 2.0.0
 */
public class DrWithdrawalApplyVO {

    /**
     * 申请编号：<code>id</code>
     */
    private Long id;
    /**
     * 申请时间：<code>createdAt</code>
     */
    private Date createdAt;
    /**
     * 申请金额：<code>amount</code>
     */
    private Integer amount;
    /**
     * 提现银行：<code>bankName</code>
     */
    private String bankName;
    /**
     * 银行卡尾号：<code>cardTailNum</code>
     */
    private String cardTailNum;
    /**
     * 审核状态名：<code>statusName</code>
     */
    private String statusName;
    /**
     * 状态文字颜色：<code>color</code>
     */
    private String color;

    /**
     * 构造函数
     */
    public DrWithdrawalApplyVO() {
        super();
    }

    /**
     * 构造函数
     * @param id
     * @param createdAt
     * @param amount
     * @param bankName
     * @param cardTailNum
     * @param statusName
     * @param color
     */
    public DrWithdrawalApplyVO(Long id, Date createdAt, Integer amount, String bankName,
            String cardTailNum, String statusName, String color) {
        super();
        this.id = id;
        this.createdAt = createdAt;
        this.amount = amount;
        this.bankName = bankName;
        this.cardTailNum = cardTailNum;
        this.statusName = statusName;
        this.color = color;
    }

    /**
     * @return Long 取得域 id 的方法。
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id 对域 id 的设置方法.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return Integer 取得域 amount 的方法。
     */
    public Integer getAmount() {
        return amount;
    }

    /**
     * @param amount 对域 amount 的设置方法.
     */
    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    /**
     * @return Date 取得域 createdAt 的方法。
     */
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * @param createdAt 对域 createdAt 的设置方法.
     */
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * @return String 取得域 bankName 的方法。
     */
    public String getBankName() {
        return bankName;
    }

    /**
     * @param bankName 对域 bankName 的设置方法.
     */
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    /**
     * @return String 取得域 cardTailNum 的方法。
     */
    public String getCardTailNum() {
        return cardTailNum;
    }

    /**
     * @param cardTailNum 对域 cardTailNum 的设置方法.
     */
    public void setCardTailNum(String cardTailNum) {
        this.cardTailNum = cardTailNum;
    }

    /**
     * @return String 取得域 statusName 的方法。
     */
    public String getStatusName() {
        return statusName;
    }

    /**
     * @param statusName 对域 statusName 的设置方法.
     */
    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }

    /**
     * @return String 取得域 color 的方法。
     */
    public String getColor() {
        return color;
    }

    /**
     * @param color 对域 color 的设置方法.
     */
    public void setColor(String color) {
        this.color = color;
    }

}
