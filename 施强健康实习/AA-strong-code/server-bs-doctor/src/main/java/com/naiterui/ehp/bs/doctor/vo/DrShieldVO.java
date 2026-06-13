package com.naiterui.ehp.bs.doctor.vo;

/**
 * 医生屏蔽患者信息封装类
 * @author zhouyanxin
 * @since 1.0.5
 */
public class DrShieldVO {

    /**
     * 被屏蔽的患者Id
     */
    private Long shieldId;

    /**
     * @return Long 取得域 shieldId 的方法。
     */
    public Long getShieldId() {
        return shieldId;
    }

    /**
     * @param shieldId 对域 shieldId 的设置方法.
     */
    public void setShieldId(Long shieldId) {
        this.shieldId = shieldId;
    }
}
