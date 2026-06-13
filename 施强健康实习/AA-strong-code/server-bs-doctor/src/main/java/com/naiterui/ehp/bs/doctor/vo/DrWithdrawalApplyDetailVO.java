/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

/**
 * 提现申请VO
 * @author guoyongxiang
 * @since 2.0.0
 */
public class DrWithdrawalApplyDetailVO extends DrWithdrawalApplyVO {

    private String remark;
    private String bankIcon;

    /**
     * @return String 取得域 remark 的方法。
     */
    public String getRemark() {
        return remark;
    }

    /**
     * @param remark 对域 remark 的设置方法.
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * @return String 取得域 bankIcon 的方法。
     */
    public String getBankIcon() {
        return bankIcon;
    }

    /**
     * @param bankIcon 对域 bankIcon 的设置方法.
     */
    public void setBankIcon(String bankIcon) {
        this.bankIcon = bankIcon;
    }
}
