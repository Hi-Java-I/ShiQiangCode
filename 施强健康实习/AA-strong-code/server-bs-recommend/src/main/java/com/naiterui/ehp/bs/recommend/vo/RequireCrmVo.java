package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 推送购药信息VO
 * @author zhangjiandong
 * @since 2.5.0
 */
public class RequireCrmVo implements Serializable {

    /**
     * CRM同步操作状态 1-新增<code>OPE_TYPE_INSERT</code>
     */
    public static final int OPE_TYPE_INSERT = 1;
    /**
     * CRM同步操作状态 2-修改：<code>OPE_TYPE_UPDATE</code>
     */
    public static final int OPE_TYPE_UPDATE = 2;
    /**
     * 审核状态 1-未确认：<code>ORDER_STATUS_UNCONFIRM</code>
     */
    public static final int ORDER_STATUS_UNCONFIRM = 1;
    /**
     * 审核状态 2-已确认：<code>ORDER_STATUS_UNCONFIRM</code>
     */
    public static final int ORDER_STATUS_CONFIRM = 2;
    /**
     * 审核状态 3-已下单：<code>ORDER_STATUS_ORDERED</code>
     */
    public static final int ORDER_STATUS_ORDERED = 3;
    /**
     * 审核状态 4-已取消：<code>ORDER_STATUS_CANCEL</code>
     */
    public static final int ORDER_STATUS_CANCEL = 4;

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -4090721865022254431L;
    /**
     * 求药信息集合
     */
    private List<RequireItemVo> medicationRequires;
    /**
     * 状态 1-新增,2-修改
     */
    private Integer flag;

    /**
     * 构造函数
     */
    public RequireCrmVo() {
        super();
    }

    /**
     * 构造函数
     * @param medicationRequires
     * @param flag
     */
    public RequireCrmVo(List<RequireItemVo> medicationRequires, Integer flag) {
        super();
        this.medicationRequires = medicationRequires;
        this.flag = flag;
    }

    /**
     * @return List<RequireItemVo> 取得域 medicationRequires 的方法。
     */
    public List<RequireItemVo> getMedicationRequires() {
        return medicationRequires;
    }

    /**
     * @return Integer 取得域 flag 的方法。
     */
    public Integer getFlag() {
        return flag;
    }

    /**
     * @param medicationRequires 对域 medicationRequires 的设置方法.
     */
    public void setMedicationRequires(List<RequireItemVo> medicationRequires) {
        this.medicationRequires = medicationRequires;
    }

    /**
     * @param flag 对域 flag 的设置方法.
     */
    public void setFlag(Integer flag) {
        this.flag = flag;
    }

}
