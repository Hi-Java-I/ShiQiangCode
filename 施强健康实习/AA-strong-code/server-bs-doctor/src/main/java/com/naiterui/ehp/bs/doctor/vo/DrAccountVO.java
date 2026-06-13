/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

/**
 * 医生账户vo
 * @author guoyongxiang
 * @since 2.0.0
 */
public class DrAccountVO {

    /**
     * 账户余额：<code>balance</code>
     */
    private Integer balance;
    /**
     * 累计收入：<code>totalIncome</code>
     */
    private Integer totalIncome;
    /**
     * 提示文字：<code>tips</code>
     */
    private String tips;
    /**
     * 通知文本：<code>notice</code>
     */
    private String notice;
    /**
     * 是否开启提现：<code>openApply</code>
     */
    private boolean openApply;
    /**
     * 默认银行卡：<code>defCardId</code>
     */
    private DefCardVO defCard;

    /**
     * 构造函数
     */
    public DrAccountVO() {
        super();
    }

    /**
     * 构造函数
     * @param balance
     * @param totalIncome
     * @param tips
     * @param notice
     * @param openApply
     * @param defCard
     */
    public DrAccountVO(Integer balance, Integer totalIncome, String tips, String notice,
            boolean openApply, DefCardVO defCard) {
        super();
        this.balance = balance;
        this.totalIncome = totalIncome;
        this.tips = tips;
        this.notice = notice;
        this.openApply = openApply;
        this.defCard = defCard;
    }

    /**
     * @return Integer 取得域 balance 的方法。
     */
    public Integer getBalance() {
        return balance;
    }

    /**
     * @param balance 对域 balance 的设置方法.
     */
    public void setBalance(Integer balance) {
        this.balance = balance;
    }

    /**
     * @return Integer 取得域 totalIncome 的方法。
     */
    public Integer getTotalIncome() {
        return totalIncome;
    }

    /**
     * @param totalIncome 对域 totalIncome 的设置方法.
     */
    public void setTotalIncome(Integer totalIncome) {
        this.totalIncome = totalIncome;
    }

    /**
     * @return String 取得域 tips 的方法。
     */
    public String getTips() {
        return tips;
    }

    /**
     * @param tips 对域 tips 的设置方法.
     */
    public void setTips(String tips) {
        this.tips = tips;
    }

    /**
     * @return String 取得域 notice 的方法。
     */
    public String getNotice() {
        return notice;
    }

    /**
     * @param notice 对域 notice 的设置方法.
     */
    public void setNotice(String notice) {
        this.notice = notice;
    }

    /**
     * @return boolean 取得域 openApply 的方法。
     */
    public boolean isOpenApply() {
        return openApply;
    }

    /**
     * @param openApply 对域 openApply 的设置方法.
     */
    public void setOpenApply(boolean openApply) {
        this.openApply = openApply;
    }

    /**
     * @return DefCardVO 取得域 defCard 的方法。
     */
    public DefCardVO getDefCard() {
        return defCard;
    }

    /**
     * @param defCard 对域 defCard 的设置方法.
     */
    public void setDefCard(DefCardVO defCard) {
        this.defCard = defCard;
    }

}
