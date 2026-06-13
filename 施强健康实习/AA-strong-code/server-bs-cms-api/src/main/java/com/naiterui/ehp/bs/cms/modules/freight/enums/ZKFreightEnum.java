package com.naiterui.ehp.bs.cms.modules.freight.enums;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * @Auther: lw
 * @Date: 2020/12/31
 * @Description:
 */
@Slf4j
public enum ZKFreightEnum {
    WAREHOUSE_NO_FREIGN_PRICE("满多少不需要邮费",8800),
    PROVICE_1("安徽省",1100),
    PROVICE_2("福建省",900),
    PROVICE_3("甘肃省",1500),
    PROVICE_4("广东省",700),
    PROVICE_5("贵州省",1100),
    PROVICE_6("海南省",900),
    PROVICE_7("河北省",1200),
    PROVICE_8("河南省",1100),
    PROVICE_9("黑龙江省",1700),
    PROVICE_10("湖北省",1100),
    PROVICE_11("湖南省",900),
    PROVICE_12("吉林省",1700),
    PROVICE_13("江苏省",1100),
    PROVICE_14("江西省",900),
    PROVICE_15("辽宁省",1200),
    PROVICE_16("青海省",1500),
    PROVICE_17("山东省",1200),
    PROVICE_18("山西省",1200),
    PROVICE_19("陕西省",1200),
    PROVICE_20("四川省",1100),
    PROVICE_21("云南省",1100),
    PROVICE_22("浙江省",1100),
    PROVICE_23("重庆市",1100),
    PROVICE_24("北京市",1200),
    PROVICE_25("天津市",1200),
    PROVICE_26("上海市",1100),
    PROVICE_27("广西壮族自治区",900),
    PROVICE_28("内蒙古自治区",1500),
    PROVICE_29("宁夏回族自治区",1500),
    PROVICE_30("新疆维吾尔自治区",1900),
    PROVICE_31("西藏自治区",1900);
    
    /**
     * 省份
     */
    private String province;
    /**
     * 价格
     */
    private Integer price;

    ZKFreightEnum(String province, Integer price) {
        this.province = province;
        this.price = price;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    /**
     * 根据省份获取邮费
     */
    public static Integer getEnumByStatus(String province) {
        if(StringUtils.isNotEmpty(province)){
            ZKFreightEnum[] enums = ZKFreightEnum.values();
            for (ZKFreightEnum e : enums) {
                if (e.getProvince().equals(province)) {
                    return e.getPrice();
                }
            } 
        }else {
            return 0;
        }
        log.warn("根据省份未找到邮费，province:{}",province);
        return 1900;
    }
}