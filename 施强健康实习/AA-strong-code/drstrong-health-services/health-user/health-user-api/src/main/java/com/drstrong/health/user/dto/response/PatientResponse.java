package com.drstrong.health.user.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.beans.Transient;
import java.io.Serializable;
import java.util.Date;

@Data
public class PatientResponse implements Serializable {

    private Long patientId;

    /**
     * 真实姓名
     */
    private String name;

    /**
     * 微信openId
     */
    private String openId;

    /**
     * 微信unionId
     */
    private String unionId;

    /**
     * 性别
     */
    private Integer gender;
    /**
     * 年龄
     */
    private String age;

    /**
     * 城市id(默认选中的)
     */
    private Integer cityId;

    /**
     * 省份ID
     */
    private Integer provinceId;
    /**
     * 城市ID
     */
    private Integer cityTempId;
    /**
     * 县ID
     */
    private Integer countyId;
    /**
     * 省份名称
     */
    private String provinceName;
    /**
     * 城市名称
     */
    private String cityTempName;
    /**
     * 县名称
     */
    private String countyName;
    /**
     * 电话
     */
    private String phone;
    /**
     * 身高
     */
    private Integer height;
    /**
     * 体重
     */
    private Integer weight;
    /**
     * 患者认证状态
     */
    private Integer status;
    /**
     * 婚姻状态
     */
    private Boolean maritalStatus;

    /**
     * 注册时间
     */
    private Date createAt;

    /**
     * 昵称
     */
    private String nickName;

    /**
     * 是否老用户
     */
    private Boolean old;

    /**
     * 头像
     */
    private String photo;

    /**
     * 密钥（命名选择是为了区分b2c接口密钥sign）
     */
    private String unionKey = "Serwkfjrewkjvlwe3483ddf";

    /**
     * 城市名
     */
    private String city;

    /**
     * 是否可以咨询。完善基本资料后才可咨询
     */
    private Boolean canTalk;

    /**
     * 私人医生数量
     */
    private String personalNum;

    /**
     * 唯一私人医生id
     */
    @JsonInclude(Include.NON_NULL)
    private String defautDr;

    /**
     * <是否有私人医生>
     */
    private Boolean havePersonal;

    /**
     * <患者所属科室－－推广医生所在科室>
     */
    private String department;

    /**
     * 首次绑定手机号 true：是；false：否 不用于json转换，业务判断使用：<code>firstBind</code>
     */
    @JsonIgnore
    private Boolean firstBind;

    /**
     * 患者app使用
     */
    private String token;

    /**
     * 图文咨询收费(单位分)
     */
    private Integer consultCost;

    /**
     * 是否收费1收费，0免费
     */
    private Integer consultPayType;
    /**
     * 身份证号：<code>idNo</code>
     */
    private String idNo;
    /**
     * 出生日期：<code>birthday</code>
     */
    private Long birthday;

    /**
     * 是否实名0未认证，1已认证
     */
    private Integer realStatus;

    /**
     * 是否填写手机 0未填写，1已填写
     */
    private Integer phoneStatus;

    /**
     * 互联网医院机构id,1:海南,2:桐庐
     */
    private Integer agencyId;



    /**
     * 获取患者性别
     * Patient.getGenderStr()
     *
     * @return
     *
     * @Date 2016年6月21日
     * @since 2.5.0
     */
    @Transient
    public String getGenderStr() {
        if (null == this.gender) {
            return "未知";
        }
        String genderStr;
        switch (this.gender) {
            case 0:
                genderStr = "女";
                break;
            case 1:
                genderStr = "男";
                break;
            case 2:
                genderStr = "未知";
                break;
            default:
                genderStr = "未知";
                break;
        }
        return genderStr;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
