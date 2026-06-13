package com.naiterui.ehp.bs.doctor.vo.sign;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.naiterui.ehp.bp.domain.DrSignContinuousRecord;

/**
 * 一键签到，未签到信息
 * @author wangchuan
 * @since
 */
public class OneKeySignVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 5085680233191792207L;

    /** 未签到日期列表 */
    private List<String> unsignDateList = new ArrayList<>();

    /** 最后连续签到日期记录 */
    private DrSignContinuousRecord record;

    public List<String> getUnsignDateList() {
        return unsignDateList;
    }

    public void setUnsignDateList(List<String> unsignDateList) {
        this.unsignDateList = unsignDateList;
    }

    public DrSignContinuousRecord getRecord() {
        return record;
    }

    public void setRecord(DrSignContinuousRecord record) {
        this.record = record;
    }
}
