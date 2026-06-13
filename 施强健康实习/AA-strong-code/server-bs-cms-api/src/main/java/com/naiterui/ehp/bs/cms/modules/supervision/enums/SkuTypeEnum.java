package com.naiterui.ehp.bs.cms.modules.supervision.enums;

/**
 * @Auther: lw
 * @Date: 2020/6/16
 * @Description:
 */
public enum SkuTypeEnum {
    //1西药，2中药
    //他达拉非片
    CEPHALOSPORINS("85","1"),
    //氟康唑片
    QUINOLONES("68","1"),
    //黄体酮胶囊
    CARDIOVASCULAR_DRUGS("81","2"),
    //盐酸舍曲林片
    ANTIFUNGAL("87","2");

    private String code;
    private String type;

    SkuTypeEnum(String code, String type) {
        this.code = code;
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    /**
     * 获取药品类型
     * @return
     */
    public static String typeBycode(String code) {
        for (SkuTypeEnum value : SkuTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getType();
            }
        }
        return "";
    }
}