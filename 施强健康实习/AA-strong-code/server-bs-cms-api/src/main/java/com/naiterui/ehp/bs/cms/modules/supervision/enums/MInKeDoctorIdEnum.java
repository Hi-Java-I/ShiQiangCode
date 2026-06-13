package com.naiterui.ehp.bs.cms.modules.supervision.enums;

/**
 * @Auther: lw
 * @Date: 2020/6/24
 * @Description:
 */
public enum MInKeDoctorIdEnum {
    LI_XIANG_HUI("1001013","李向会","4957A6C6-8FA1-41F6-86DC-73D3124FE6D7"),
    ZHANG_YA_FEN("1001012","张亚芬","FB391511-B5E1-4E56-B403-662B8F448913"),
    ZHENG_GENG_YUN("1001014","郑耕耘","F1E5DC68-B661-4D90-8DCA-C003927742A7"),
    YE_YOUQ_QING("1001015","叶有清","7A448277-F1A3-4895-8111-08067419E667"),
    SHAO_JUN("1","邵珺","AC2F66E9-D6B4-4B9D-9D1C-7BDEFF535952");
    private String doctorId;
    private String name;
    private String minkeId;

    MInKeDoctorIdEnum(String doctorId, String name, String minkeId) {
        this.doctorId = doctorId;
        this.name = name;
        this.minkeId = minkeId;
    }

    public String getMinkeId() {
        return minkeId;
    }

    public void setMinkeId(String minkeId) {
        this.minkeId = minkeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
    }

    /**
     * 医生id找民科id
     * @return
     */
    public static String minkeIdByDoctorId(String doctorId) {
        for (MInKeDoctorIdEnum value : MInKeDoctorIdEnum.values()) {
            if (value.getDoctorId().equals(doctorId)) {
                return value.getMinkeId();
            }
        }
        return "";
    }
}