/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

import com.naiterui.ehp.bs.doctor.utils.StringUtils;

/**
 * 默认银行卡VO
 * @author guoyongxiang
 * @since 2.0.0
 */
public class DefCardVO {

    /**
     * 卡ID：<code>cardId</code>
     */
    private Long cardId;
    /**
     * 银行名：<code>bankName</code>
     */
    private String bankName;
    /**
     * 支行名：<code>bankName</code>
     */
    private String branch;

    /**
     * 卡号：<code>cardNum</code>
     */
    private String cardNum;

    /**
     * 开户名：<code>accountName</code>
     */
    private String accountName;

    /**
     * 构造函数
     */
    public DefCardVO() {
        this.cardId = 0L;
    }

    /**
     * 构造函数
     * @param cardId
     * @param bankName
     * @param cardTailNum
     * @param branch
     * @param accountName
     */
    public DefCardVO(Long cardId, String bankName, String cardNum, String branch,
            String accountName) {
        super();
        this.cardId = cardId;
        this.bankName = bankName;
        this.cardNum = cardNum;
        this.branch = branch;
        this.accountName = accountName;

    }

    /**
     * @return Long 取得域 cardId 的方法。
     */
    public Long getCardId() {
        return cardId;
    }

    /**
     * @param cardId 对域 cardId 的设置方法.
     */
    public void setCardId(Long cardId) {
        this.cardId = cardId;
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
     * @return String 取得域 cardNum 的方法。
     */
    public String getCardNum() {
        return cardNum;
    }

    /**
     * @param cardNum 对域 cardNum 的设置方法.
     */
    public void setCardNum(String cardNum) {
        this.cardNum = cardNum;
    }

    /**
     * @return String 取得域 cardTailNum 的方法。
     */
    public String getCardTailNum() {
        return StringUtils.getCardTailNum(cardNum);
    }

    /**
     * @return String 取得域 branch 的方法。
     */
    public String getBranch() {
        return branch;
    }

    /**
     * @param branch 对域 branch 的设置方法.
     */
    public void setBranch(String branch) {
        this.branch = branch;
    }

    /**
     * @return String 取得域 accountName 的方法。
     */
    public String getAccountName() {
        return accountName;
    }

    /**
     * @param accountName 对域 accountName 的设置方法.
     */
    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

}
