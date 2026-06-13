/**
 *
 */
package com.naiterui.ehp.bs.patient.vo.family.param;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

import com.naiterui.ehp.bs.patient.utils.StringUtil;

import io.swagger.annotations.ApiModelProperty;

/**
 * 家庭成員參數信息
 * @since 2.18
 */
public class FamilyParamVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 3804738244518854630L;

    @ApiModelProperty(value = "成员ID")
    private Long familyId;
    @ApiModelProperty(value = "家庭成员姓名")
    private String name;
    @ApiModelProperty(value = "家庭成员性别")
    private Integer gender;
    @ApiModelProperty(value = "家庭成员出生日期")
    private String birth;
    @ApiModelProperty(value = "和本人关系:0：父亲；1：母亲；2：兄弟姐妹；3：子女；4：丈夫；5：妻子；6：本人；7：其他家庭成员")
    private Integer relation;
    @ApiModelProperty(value = "手机号")
    private String phone;
    @ApiModelProperty(value = "身份证号")
    private String idCard;

    public String getName() {
        return name;
    }

    public Integer getGender() {
        return gender;
    }

    public String getBirth() {
        return birth;
    }

    public Integer getRelation() {
        return relation;
    }

    public String getPhone() {
        return StringUtil.securePhone(phone);
    }

    public String getIdCard() {
        return this.idCard;
    }


    public void setName(String name) {
        this.name = name;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public void setBirth(String birth) {
        this.birth = birth;
    }

    public void setRelation(Integer relation) {
        this.relation = relation;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }

    public Long getFamilyId() {
        return familyId;
    }

    public void setFamilyId(Long familyId) {
        this.familyId = familyId;
    }


    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
