/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo.bs;

import java.util.List;

/**
 * 调用B2C医生推荐(附带第一个订单)实体
 * @author fangguanhong
 * @since 1.0.0
 */
public class DrRecomListVO {
    /**
     * 请求结果码：<code>code</code>
     */
    private Integer code;
    /**
     * 相应信息：<code>msg</code>
     */
    private String msg;
    /**
     * 推荐列表
     * 字段或域定义：<code>data</code>
     */
    private List<DrRecomVO> data;

    /**
     * @return List<DrRecomVO> 取得域 data 的方法。
     */
    public List<DrRecomVO> getData() {
        return data;
    }

    /**
     * @param data 对域 data 的设置方法.
     */
    public void setData(List<DrRecomVO> data) {
        this.data = data;
    }

    /**
     * @return Integer 取得域 code 的方法。
     */
    public Integer getCode() {
        return code;
    }

    /**
     * @param code 对域 code 的设置方法.
     */
    public void setCode(Integer code) {
        this.code = code;
    }

    /**
     * @return String 取得域 msg 的方法。
     */
    public String getMsg() {
        return msg;
    }

    /**
     * @param msg 对域 msg 的设置方法.
     */
    public void setMsg(String msg) {
        this.msg = msg;
    }
}
