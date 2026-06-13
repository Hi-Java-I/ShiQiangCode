package com.naiterui.ehp.bs.patient.vo.patient;

import com.naiterui.common.repository.page.PageVO;

/**
 * B2C获取积分列表
 * @author wangzehao
 * @since 1.0.0
 */
public class B2cBalanceInfo implements java.io.Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 4156427589883392345L;

    /**
     * 积分列表
     */
    private PageVO<PointList> pointList;

    /**
     * 总的信息
     */
    private B2cInfo accountVO;

    public PageVO<PointList> getPointList() {
        return pointList;
    }

    public void setPointList(PageVO<PointList> pointList) {
        this.pointList = pointList;
    }

    public B2cInfo getAccountVO() {
        return accountVO;
    }

    public void setAccountVO(B2cInfo accountVO) {
        this.accountVO = accountVO;
    }

}
