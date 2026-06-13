/**
 *
 */
package com.naiterui.ehp.bs.recommend.vo.param;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 原始处方生成参数vo
 * @author Ldl
 * @since 1.0.0
 */
public class OriginalPrescriptionParamVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -2666143223994868084L;
    public static final Integer CHANNEL_APP = 2;// app平台渠道值
    public static final Integer USER_CHANNEL = 3;// 用户渠道

    @JsonProperty(value = "user_id")
    private String userId;// 用户unionID或ODC用户ID
    @JsonProperty(value = "user_channel")
    private Integer userChannel;// 3-请求odc生成处方
    @JsonProperty(value = "channel_id")
    private Integer channelId;// 平台, app和微信写2

    // ----------------以下参数为必需-------------------
    // private Integer doctorType;// 1.普通医生，2.乡村医生 必需:Y
    @JsonProperty("isauthentication")
    private Boolean authenticationed;// 是否认证
    @JsonProperty(value = "doctor_id")
    private Long doctorId;// 医生ID 必需:Y
    @JsonProperty(value = "doctor_name")
    private String doctorName;// 医生名字
    @JsonProperty("patient_id")
    private String patientId;// 患者ID
    @JsonProperty("patient_age")
    private Integer patientAge;// 患者年龄
    @JsonProperty("patient_name")
    private String patientName;// 患者姓名
    // private String recommendTime;// 推荐时间 yyyy-MM-dd HH:mm:ss
    @JsonProperty("recommend_code")
    private String recommendCode;// 外系统推荐ID 推荐单ID
    @JsonProperty("doctor_hospital")
    private String doctorHospital;// 所属医院
    // ----------------以上参数为必需---------------------------

    private OriginalPrescriptionDetailParamVO prescription;// 药方明细

    /**
     * 获取原始处方单 参数明细
     * @author Ldl
     * @since 1.0.0
     */
    public class OriginalPrescriptionDetailParamVO implements Serializable {

        /**
         * 字段或域定义：<code>serialVersionUID</code>
         */
        private static final long serialVersionUID = 5231180603763556603L;
        private String diagnose;// 医生诊断
        private String department;// 医生科室
        private Info info;// 用药人信息
        private List<Product> products;// 药品明细

        public String getDiagnose() {
            return diagnose;
        }

        public void setDiagnose(String diagnose) {
            this.diagnose = diagnose;
        }

        public String getDepartment() {
            return department;
        }

        public void setDepartment(String department) {
            this.department = department;
        }

        public Info getInfo() {
            return info;
        }

        public void setInfo(Info info) {
            this.info = info;
        }

        public List<Product> getProducts() {
            return products;
        }

        public void setProducts(List<Product> products) {
            this.products = products;
        }


        @Override
        public String toString() {
            return "OriginalPrescriptionDetailParamVO [diagnose=" + diagnose + ", department=" + department + ", info=" + info + ", products="
                    + products + "]";
        }

    }

    /*
     * 用药人明细
     */
    public class Info implements Serializable {

        /**
         * 字段或域定义：<code>serialVersionUID</code>
         */
        private static final long serialVersionUID = -3727038776046717071L;
        private Integer age;// 用药人年龄
        @JsonProperty("prescription_age")
        private String prescriptionAge;// 处方笺显示年龄
        private Integer gender;// 用药人性别
        private String name;// 用药人姓名
        private String mobile;// 用药人手机号

        public Integer getAge() {
            return age;
        }

        public void setAge(Integer age) {
            this.age = age;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getMobile() {
            return mobile;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }

        public Integer getGender() {
            return gender;
        }

        public void setGender(Integer gender) {
            this.gender = gender;
        }

        public String getPrescriptionAge() {
            return prescriptionAge;
        }

        public void setPrescriptionAge(String prescriptionAge) {
            this.prescriptionAge = prescriptionAge;
        }


        @Override
        public String toString() {
            return "Info [age=" + age + ", prescriptionAge=" + prescriptionAge + ", gender=" + gender + ", name=" + name + ", mobile=" + mobile + "]";
        }
    }

    /*
     * 药品明细
     */
    public class Product implements Serializable {

        /**
         * 字段或域定义：<code>serialVersionUID</code>
         */
        private static final long serialVersionUID = -1694608216215335935L;
        private String bakup;
        @JsonProperty("sku_id")
        private String skuId;
        @JsonProperty("sale_price")
        private String salePrice; //商品价格
        private Integer quantity;// 数量
        private String usage;// 用法用量文字描述

        public String getBakup() {
            return bakup;
        }

        public void setBakup(String bakup) {
            this.bakup = bakup;
        }

        public String getSkuId() {
            return skuId;
        }

        public void setSkuId(String skuId) {
            this.skuId = skuId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public String getUsage() {
            return usage;
        }

        public void setUsage(String usage) {
            this.usage = usage;
        }

        public String getSalePrice() {
            return salePrice;
        }

        public void setSalePrice(String salePrice) {
            this.salePrice = salePrice;
        }


        @Override
        public String toString() {
            return "Product [bakup=" + bakup + ", skuId=" + skuId + ", salePrice=" + salePrice + ", quantity=" + quantity + ", usage=" + usage + "]";
        }
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Integer getUserChannel() {
        return userChannel;
    }

    public void setUserChannel(Integer userChannel) {
        this.userChannel = userChannel;
    }

    public Integer getChannelId() {
        return channelId;
    }

    public void setChannelId(Integer channelId) {
        this.channelId = channelId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public Integer getPatientAge() {
        return patientAge;
    }

    public void setPatientAge(Integer patientAge) {
        this.patientAge = patientAge;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getRecommendCode() {
        return recommendCode;
    }

    public void setRecommendCode(String recommendCode) {
        this.recommendCode = recommendCode;
    }

    public String getDoctorHospital() {
        return doctorHospital;
    }

    public void setDoctorHospital(String doctorHospital) {
        this.doctorHospital = doctorHospital;
    }

    public OriginalPrescriptionDetailParamVO getPrescription() {
        return prescription;
    }

    public void setPrescription(OriginalPrescriptionDetailParamVO prescription) {
        this.prescription = prescription;
    }

    public Boolean getAuthenticationed() {
        return authenticationed;
    }

    public void setAuthenticationed(Boolean authenticationed) {
        this.authenticationed = authenticationed;
    }


    @Override
    public String toString() {
        return "OriginalPrescriptionParamVO [userId=" + userId + ", userChannel=" + userChannel + ", channelId=" + channelId + ", authenticationed="
                + authenticationed + ", doctorId=" + doctorId + ", doctorName=" + doctorName + ", patientId=" + patientId + ", patientAge="
                + patientAge + ", patientName=" + patientName + ", recommendCode=" + recommendCode + ", doctorHospital=" + doctorHospital
                + ", prescription=" + prescription + "]";
    }

}
