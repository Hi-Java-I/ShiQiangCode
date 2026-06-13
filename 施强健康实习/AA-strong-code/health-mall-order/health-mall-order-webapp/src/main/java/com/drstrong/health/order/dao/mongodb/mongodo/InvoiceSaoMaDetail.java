package com.drstrong.health.order.dao.mongodb.mongodo;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceSaoMaDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品名称 是 90
     */
    private String goodsname;

    /**
     * 数量 是 最大长度 24
     */
    private String num;

    /**
     * 单价含税标志 是 0:不含税,1:含税 目前只支持含税
     */
    private String hsbz;

    /**
     * 单价 是 36.18
     */
    private String price;

    /**
     * 税率 是 10（只支持 0.xxx）
     */
    private String taxrate;

    /**
     * 规格型号 否 40
     */
    private String spec;


    /**
     * 单位 否（成品油必须有且
     * 只能是升或者吨）
     * 20
     */
    private String unit;


    /**
     * 商品编码 是（签订免责协议客
     * 户可不传）
     * 19
     */
    private String spbm;

    /**
     * 自行编码 否 20
     */
    private String zsbm;

    /**
     * 优惠政策标识: 0：不使用; 1：使用
     * 否 1
     */
    private String yhzcbs;

    /**
     * 增值税特殊管
     * 理
     * 否（当 yhzcbs 为 1
     * 时，此项必填）
     * 50
     */
    private String zzstsgl;

    /**
     * 零税率标识: 空：非零税率; 1：免税; 2：不征税; 3：普通零税率 否 1
     */
    private String lslbs;

    /**
     * 差额（仅支持
     * 一条明细时使
     * 否（默认值 0） 15.2，不小于 0，含税
     */
    private String  kce;

    /**
     * 折扣额（若大 于 0，表示该行
     * 有折扣）
     * 否（默认值 0） 15.2，不小于 0，含税
     */
    private String zke;

    @JSONField(serialize = false)
    private Long skuId;

}
