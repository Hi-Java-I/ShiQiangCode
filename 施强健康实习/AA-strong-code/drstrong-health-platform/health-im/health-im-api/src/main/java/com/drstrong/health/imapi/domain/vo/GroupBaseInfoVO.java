package com.drstrong.health.imapi.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author lx
 * @date 2022/12/12 16:39
 */
@Data
public class GroupBaseInfoVO {
    /**
     * 群聊id
     */
    private String groupId;

    /**
     * 群类型,0医患群、1医生团队群、2患者和医助群聊、3患者的导诊群
     */
    private Integer groupType;

    /**
     * 群主id
     */
    private Long owner;

    /**
     * 如果是医患群主，存患者id
     */
    private String groupBusinessId;

    /**
     * 群聊名称
     */
    private String groupName;

    /**
     * 群组描述，根据用户输入创建，字符串类型。
     */
    private String description;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 删除标志
     */
    private Boolean deleteFlag;
}
