/**
 * 
 */
package com.naiterui.ehp.bs.patient.utils;

/**
 * @Description 职称类
 */
public class TitleUtil {

    /**
     * 根据ID获取职称
     * <详细描述>
     * @param id
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015-6-20 下午2:31:30 by guoyongxiang
     */
    public static String getTitle(Integer id) {
        Enum[] teArr = Enum.values();
        for (Enum te : teArr) {
            if (te.getId().equals(id)) {
                return te.getName();
            }
        }
        return "其他";
    }

    public static Integer getCareerType(Integer id) {
        Enum[] teArr = Enum.values();
        for (Enum te : teArr) {
            if (te.getId().equals(id)) {
                return te.getCareerType();
            }
        }
        return 0;
    }

    public enum Enum {

        PHYSICIAN (0, 1,"医师"),
        DEPUTY_CHIEF_PHYSICIAN (1, 1, "副主任医师"),
        CHIEF_PHYSICIAN (2, 1, "主任医师"),
        ATTENDING_PHYSICIAN (3, 1, "主治医师"),
        MAIN_HOSPITAL_PHYSICIAN (4, 1, "住院医师"),

        PSYCHOLOGICAL_COUNSELOR(5, 2, "心理咨询师"),
        SECOND_LEVEL_PSYCHOLOGICAL_COUNSELOR(6, 2, "二级心理咨询师"),
        THREE_LEVEL_PSYCHOLOGICAL_COUNSELOR(7, 2, "三级心理咨询师"),

        ONE_LEVEL_HEALTH_MANAGEMENT_PROFESSIONAL(8,  3,"一级健康管理师"),
        SECOND_LEVEL_HEALTH_MANAGEMENT_PROFESSIONAL(9,  3,"二级健康管理师"),
        THREE_LEVEL_HEALTH_MANAGEMENT_PROFESSIONAL(10,  3,"三级健康管理师"),
        FOUR_LEVEL_HEALTH_MANAGEMENT_PROFESSIONAL(11,  3,"四级健康管理师"),
        HEALTH_MANAGEMENT_PROFESSIONAL(12,  3,"健康管理师");
        /** 职称编号 */
        private Integer id;
        /** 职称名称 */
        private String name;

        private Integer careerType;

        private Enum(Integer id, Integer careerType, String name) {
            this.id = id;
            this.name = name;
            this.careerType = careerType;
        }

        public Integer getId() {
            return this.id;
        }

        public String getName() {
            return this.name;
        }

        public Integer getCareerType() {
            return this.careerType;
        }
    }
}
