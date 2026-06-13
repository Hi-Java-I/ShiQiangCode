package com.drstrong.health.third.party.model.deposit;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class DepositMedicine implements Serializable {
    private static final long serialVersionUID = -6759785014591324432L;

    /** 药品编号[必填] */
    private String number;
    /** 药品类型[必填][枚举11西药, 12 中成药] */
    private String medicine_type = "11";
    /** 商品名称[必填] */
    private String name;
    /** 药品名[必填] */
    private String drug_name;
    /** 通用名[必填] */
    private String common_name;
    /** 品牌名称 */
    private String brand_name;
    /** 英文名 */
    private String english_name;
    /** 汉语拼音 */
    private String pinyin;
    /** 安全分类[枚举1处方药，2otc] */
    private String nmpa_type;
    /** 批准文号[必填] */
    private String approval_number;
    /** 本位码 */
    private String standard_code;
    /** 包装单位[必填] */
    private String packing_unit;
    /** 最小包装单位[必填]*/
    private String packing_unit_limit;
    /** 规格[必填] */
    private String specification;
    /** 贮藏 */
    private String storage;
    /** 化学名称 */
    private String chemical_name;
    /** 成分 */
    private String ingredients;
    /** 性状 */
    private String phenotypic_trait;
    /** 适应症 */
    private String indications;
    /** 用法用量 */
    private String usage_dosage;
    /** 不良反应 */
    private String adverse_effects;
    /** 禁忌 */
    private String contraindications;
    /** 注意事项 */
    private String matters_needing_attention;
    /** 生产企业[必填] */
    private String production_enterprise;
    /** 执行标准 */
    private String execution_standard;
    /** 商品种类 [枚举 1:药品 2:保健品] */
    private String type;
    /** SKU编码 */
    private String sku_number;
    /** SKU名称 */
    private String sku_name;
    /** 包装规格(0.25g*12片*2板/盒)[必填] */
    private String packing_spec;
    /** 单位包装规格数量(24)[必填] */
    private String packing_unit_number;
    /** 规格单位(板)[必填] */
    private String spec_unit;
    /** 规格值 */
    private String spec_value;
    /** 累计售出 */
    private String total_sale;
    /** 售价 */
    private String sale_price;
    /** 重量 */
    private String weight;
    /** 市医保编码 */
    private String city_insurance_id;
    /** 省医保编码 */
    private String province_insurance_id;
    /** 是否单轨  [枚举11单轨 12双轨] */
    private String IsMonorail;
    /** 养护类型 [枚举 0普通养护 1重点养护 2不需要养护] */
    private String Maintenance_type;
    /** 是否麻黄碱 [枚举 0否 1是] */
    private String ephedrine;
    /** 是否冷藏 [枚举 0否 1是] */
    private String Cold_storage;



}
