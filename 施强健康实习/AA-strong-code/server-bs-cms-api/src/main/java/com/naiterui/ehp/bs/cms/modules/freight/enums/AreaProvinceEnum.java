package com.naiterui.ehp.bs.cms.modules.freight.enums;

/**
 * @Auther: lw
 * @Date: 2021/1/14
 * @Description:
 */
public enum AreaProvinceEnum {
    HUABEI("华北","北京市,天津市,河北省,山西省,内蒙古自治区"),
    DONGBEI("东北","黑龙江省,吉林省,辽宁省"),
    HUADONG("华东","上海市,山东省,江苏省,安徽省,浙江省,江西省,福建省"),
    ZHONGNAN("中南","河南省,湖北省,湖南省,广西壮族自治区,广东省,海南省"),
    XINAN("西南","重庆市,西藏自治区,四川省,云南省,贵州省"),
    XIBEI("西北","新疆维吾尔自治区,青海省,甘肃省,宁夏回族自治区,陕西省");
    
    private String area;
    private String provinceNames;

    AreaProvinceEnum(String area, String provinceNames) {
        this.area = area;
        this.provinceNames = provinceNames;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getProvinceNames() {
        return provinceNames;
    }

    public void setProvinceNames(String provinceNames) {
        this.provinceNames = provinceNames;
    }
}