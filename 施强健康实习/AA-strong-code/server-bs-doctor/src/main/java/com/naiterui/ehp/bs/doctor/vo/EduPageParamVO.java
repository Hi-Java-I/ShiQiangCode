package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

import com.naiterui.common.repository.page.PageParamVO;

/**
 * 宣教列表定制分页参数

 * @version 2017年4月2日 by wangchuan
 */
public class EduPageParamVO extends PageParamVO implements Serializable {

    // 个性化宣教开始查
    public static final Integer QUERY_BEGIN_TYPE_PRIVATE = 1;
    // 有科室公共宣教开始查
    public static final Integer QUERY_BEGIN_TYPE_PUBLIC_HAS_DEPT = 2;
    // 无科室公共宣教开始查
    public static final Integer QUERY_BEGIN_TYPE_PUBLIC_NO_DEPT = 3;

    private static final long serialVersionUID = -7806758600602773434L;

    /** 查询开始的宣教类型，用于列表拼接查询 */
    private Integer queryType;

    /** 上一页结束的序号 */
    private Integer startIndex;

    public Integer getQueryType() {
        return this.queryType;
    }

    public void setQueryType(Integer queryType) {
        this.queryType = queryType;
    }

    public Integer getStartIndex() {
        return this.startIndex;
    }

    public void setStartIndex(Integer startIndex) {
        this.startIndex = startIndex;
    }

    @Override
    public String toString() {
        return "EduPageParamVO{" + "queryType=" + this.queryType + ", startIndex=" + this.startIndex + '}';
    }
}
