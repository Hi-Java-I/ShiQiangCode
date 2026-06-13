/**
 * 
 */
package com.naiterui.ehp.bs.patient.vo.family;

import java.io.Serializable;

import io.swagger.annotations.ApiModelProperty;

/**
 * 家庭成员VO-用于列表展示

 * @since 2.16
 */
public class FamilyLiteVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -5559965284508428745L;
    @ApiModelProperty(value = "家庭成员id")
    private Long id;
    @ApiModelProperty(value = "家庭成员姓名")
    private String name;
    @ApiModelProperty(value = "家庭成员性别")
    private Integer gender;
    @ApiModelProperty(value = "家庭成员年龄")
    private String age;
    @ApiModelProperty(value = "和本人关系:0：父亲；1：母亲；2：兄弟姐妹；3：子女；4：丈夫；5：妻子；6：本人；7：其他家庭成员 ")
    private Integer relation;

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getGender() {
        return gender;
    }

    public String getAge() {
        return age;
    }

    public Integer getRelation() {
        return relation;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public void setRelation(Integer relation) {
        this.relation = relation;
    }

    @Override
    public String toString() {
        return "FamilyLiteVO [id=" + id + ", name=" + name + ", gender=" + gender + ", age=" + age + ", relation=" + relation + "]";
    }

}
