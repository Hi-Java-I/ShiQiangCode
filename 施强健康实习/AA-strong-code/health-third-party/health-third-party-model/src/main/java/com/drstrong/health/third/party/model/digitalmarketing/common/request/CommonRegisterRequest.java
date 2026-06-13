package com.drstrong.health.third.party.model.digitalmarketing.common.request;

import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("医生注册请求体（符合健康之路和慧医道）")
public class CommonRegisterRequest {

    /**
     * @see ThirdPartyEnum
     */
    @ApiModelProperty("业务类型 10健康之路 11慧医道")
    private Integer businessType;

    @ApiModelProperty("渠道ID，由jkzl分配")
    private String clientId;

    @ApiModelProperty("用户姓名")
    private String userName;

    @ApiModelProperty("用户电话号码")
    private String telephone;

    @ApiModelProperty("用户类型id 默认1")
    private String roleId;

    @ApiModelProperty("健康之路:用户类型名称 1=医生,2=护士，3=药师，4=技师，5=其他  慧医通:⽤户类型名称 传 医⽣ ")
    private String roleName;

    @ApiModelProperty("省份")
    private String province;

    @ApiModelProperty("城市")
    private String city;

    @ApiModelProperty("时间戳")
    private String timestamp;

    @ApiModelProperty("时间戳(慧医道使用)")
    private String timeStamp;

    @ApiModelProperty("创建账号")
    private Account account;

    @ApiModelProperty("医院信息")
    private Hospital hospital;

    @ApiModelProperty("执业认证信息 三证其一必填")
    private PracticeCert practiceCert;

    @ApiModelProperty("健康之路实名认证信息")
    private RealNameCert realNameCert;

    @ApiModelProperty("慧医道银行卡信息")
    private BankInfo bankInfo;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Account {
        @ApiModelProperty("账号如：18800000000")
        private String account;
        @ApiModelProperty("账号类型：默认为MOBILE")
        private String type;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Hospital {
        @ApiModelProperty("医院ID")
        private String id;
        @ApiModelProperty("医院名称")
        private String name;
        @ApiModelProperty("科室ID")
        private String departmentId;
        @ApiModelProperty("科室名称")
        private String departmentName;
        @ApiModelProperty("职称ID")
        private String titleId;
        @ApiModelProperty("职称名称")
        private String titleName;
        @ApiModelProperty("省份")
        private String provinceName;
        @ApiModelProperty("城市")
        private String cityName;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PracticeCert {
        @ApiModelProperty("卫健委截图")
        private String evidenceAttachment;
        @ApiModelProperty("执业证资料照片地址（最多三张）")
        private List<String> professionalCertification;
        @ApiModelProperty("资格证资料照片地址（最多三张）")
        private List<String> qualificationCertification;
        @ApiModelProperty("工作证资料照片地址（最多三张）")
        private List<String> workCertification;
        @ApiModelProperty("职称证照片地址（最多三张）")
        private List<String> titleCertification;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RealNameCert {
        @ApiModelProperty("身份证号")
        private String idCardNo;
        @ApiModelProperty("身份证正面照片地址")
        private String frontImageUrl;
        @ApiModelProperty("身份证反面照片地址")
        private String versoImageUrl;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BankInfo {

        @ApiModelProperty("慧医道-银行卡号")
        private String cardNo;

        @ApiModelProperty("慧医道-开户银行名称")
        private String bank;

        @ApiModelProperty("慧医道-开户行支行名称")
        private String bankBranch;

        @ApiModelProperty("健康之路-银行卡号")
        private String bankNumber;

        @ApiModelProperty("健康之路-银行类型代码")
        private String bankType;

        @ApiModelProperty("健康之路-开户银行名称")
        private String bankTypeName;

        @ApiModelProperty("健康之路-银行预留手机号，未传时取入参telephone值")
        private String bindMobile;

    }


    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }
}
