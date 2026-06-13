package com.drstrong.health.user.enums;

public enum ActivityEnum {
    DEFAULT_ACTIVITY(0L,"默认项目","ACT_DEFAULT","默认项目",0),
    WORK_WOMEN(1L, "职业女性", "ACT_ZYNX","基于劳动力老龄化的职业女性全生命周期健康管理项目",0),
    MIND_BODY(2L, "心身临观", "ACT_XSLG","心身健康新探索:多中心临床现察项目助力心身相关障碍防治",0),
    CLIMACTERIC(3L,"更年期","ACT_GNQ","更年期项目",0),
    DM_HEALTHWAY(4L,"数字营销-健康之路","ACT_DMHEALTHWAY","",101),
    DM_HUIYIDAO(5L,"数字营销-慧医道","ACT_DMHUIYIDAO","",102),
    WORKING_WOMEN_REACH(7L,"职业女性-触达项目","ACT_ZYNX_REACH","",0)
    ;

    private final Long id;

    private final String name;

    private final String code;

    private final String title;

    /**
     * 第三方平台类型 ThirdPartyEnum
     */
    private final Integer thirdPartyType;

    ActivityEnum(Long id, String name, String code, String title, Integer thirdPartyType) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.title = title;
        this.thirdPartyType = thirdPartyType;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public Integer getThirdPartyType() {
        return thirdPartyType;
    }
    public static ActivityEnum getById(Long id) {
        for (ActivityEnum activityEnum : ActivityEnum.values()) {
            if (activityEnum.getId().equals(id)) {
                return activityEnum;
            }
        }
        return null;
    }

    public static ActivityEnum getByCode(String code) {
        for (ActivityEnum activityEnum : ActivityEnum.values()) {
            if (activityEnum.getCode().equals(code)) {
                return activityEnum;
            }
        }
        return null;
    }

    /**
     * 根据code获取getThirdPartyType
     */
    public static Integer getThirdPartyTypeByCode(String code) {
        for (ActivityEnum activityEnum : ActivityEnum.values()) {
            if (activityEnum.getCode().equals(code)) {
                return activityEnum.getThirdPartyType();
            }
        }
        return null;
    }


}
