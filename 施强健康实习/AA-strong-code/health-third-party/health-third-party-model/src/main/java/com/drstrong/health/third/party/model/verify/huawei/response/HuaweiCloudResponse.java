package com.drstrong.health.third.party.model.verify.huawei.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
public class HuaweiCloudResponse {

    private String verificationResult;

    private String verificationMessage;

    private String verificationCode;


    /**
     * 身份证信息
     */
    private List<IdCard> idcardResult;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IdCard{

        /**
         * 姓名
         */
        private String name;

        /**
         * 性别
         */
        private String sex;

        /**
         * 民族
         */
        private String ethnicity;

        /**
         * 住址
         */
        private String address;

        /**
         * 身份证号
         */
        private String number;

        /**
         * 签发机关
         */
        private String issue;

        /**
         * 有效期限
         */
        private String validFrom;

        /**
         * 有效期限
         */
        private String validTo;
    }

}
