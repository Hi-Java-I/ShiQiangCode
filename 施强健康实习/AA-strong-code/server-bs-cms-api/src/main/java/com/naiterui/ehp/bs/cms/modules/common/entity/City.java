package com.naiterui.ehp.bs.cms.modules.common.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 省市区表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_city")
public class City extends BaseTree {


    private static final long serialVersionUID = -3458483424956116825L;
    /**
     * 省 市 区 名称
     */
    private String name;

    /**
     * 省市区全名
     */
    private String fullName;

    /**
     * 类型:0:全国 1:省 2;市 3:区
     */
    private Integer type;


    /**
     * 是否有效0无效，1有效
     */
    private Integer available;

    /**
     * parent_name
     */
    private String parentName;

    /**
     * 直辖市 0：不是；1：是
     */
    private Integer municipality;

    /**
     * 权重 0：默认权重
     */
    private Integer weight;

    /**
     * 是否热门城市 0：否 1：是 用于代发货项目
     */
    private Integer hot;

}
