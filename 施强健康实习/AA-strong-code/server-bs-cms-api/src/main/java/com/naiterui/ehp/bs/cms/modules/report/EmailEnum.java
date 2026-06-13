package com.naiterui.ehp.bs.cms.modules.report;

/**
 * @Auther: lw
 * @Date: 2021/3/19
 * @Description:
 */
public enum EmailEnum {
    TONG_JIAN_JIANG("tongjianjiang@cnstrong.cn"),
    YAO_MIN1("yaomin1@cnstrong.cn"),
    XIE_LU("xielu@cnstrong.cn"),
    LU_LI_SHAN("lulishan@cnstrong.cn"),
    JIANG_YI_RU("jiangyiru1@cnstrong.cn"),
    SUN_YU("sunyu1@cnstrong.cn"),
    XIA_JIA_LE("xiajiale@cnstrong.cn"),
	ZHAO_XI_WANG("zhaoxiwang@cnstrong.cn"),
	JIANG_ZHU_JIU("jiangzhujiu@cnstrong.cn"),
	ZHANG_XUAN("zhangxuan2@cnstrong.cn"),
	FU_YUE_XIA("fuyuexia@cnstrong.cn"),
	DONG_LI_LI("donglili@cnstrong.cn"),
	ZHANG_LI("zhangli@cnstrong.cn"),
	YAN_LAN_SHENG("yanlansheng@cnstrong.cn"),
    ZHOU_YU_FAN("zhouyufan@cnstrong.cn"),
    WEI_CHEN_XI("weichenxi@cnstrong.cn"),
	//Developer
    LI_LIN_QIAN("lilinqian@cnstrong.cn"),
	HU_SHENG_TE("hushengte1@cnstrong.cn"),
	ZHANG_KUN_PENG("zhangkunpeng1@cnstrong.cn");

	private String email;

    EmailEnum(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}