package com.drstrong.health.cure.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.*;

/**
*
*  @author wuheng
*/
@Data
@TableName("cure_reserve_detail")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Builder
public class CureReserveDetail implements Serializable {

    private static final long serialVersionUID = 1733447943273L;


    /**
    * 主键
    */
    @TableId(value = "id",type = IdType.AUTO)
    @ApiModelProperty(value = "主键")
    private Long id;

    /**
    * 预约单ID
    */
    @ApiModelProperty(value = "预约单ID")
    private Long reserveId;

    /**
    * 就诊序号
    */
    @ApiModelProperty(value = "就诊序号")
    private String reserveNum;

    /**
    * 就诊地址
    */
    @ApiModelProperty(value = "就诊地址")
    private String reserveAdress;

    /**
    * 取号密码/凭证号
    */
    @ApiModelProperty(value = "取号密码/凭证号")
    private String accessCipher;

    /**
    * 医院患者ID
    */
    @ApiModelProperty(value = "医院患者ID")
    private String hospitalPatientId;

    /**
    * 医院医生ID
    */
    @ApiModelProperty(value = "医院医生ID")
    private String hospitalDoctorId;

    /**
    * 排班id
    */
    @ApiModelProperty(value = "排班id")
    private String schedulingId;

    /**
     * pid二维码url
     */
    @ApiModelProperty(value = "pid二维码url")
    private String pidQrcodeUrl;

    /**
     * 就诊院区
     */
    @ApiModelProperty(value = "就诊院区")
    private String branchHospital;

    /**
     * 就诊时间段
     */
    @ApiModelProperty(value = "就诊时间段")
    private String visitTimeSlot;

    /**
     * 就诊院区id
     */
    @ApiModelProperty(value = "就诊院区id")
    private String branchHospitalId;


    /**
     *  创建时间
     */
    @ApiModelProperty("创建时间")
    private Date createdAt;

    /**
     *  创建人
     */
    @ApiModelProperty("创建人")
    private Long createdBy;

    /**
     *  修改时间
     */
    @ApiModelProperty("修改时间")
    private Date changedAt;

    /**
     *  修改人
     */
    @ApiModelProperty("修改人")
    private Long changedBy;

    /**
     *  删除标记：0未删除，1已删除
     */
    @ApiModelProperty("删除标记：0未删除，1已删除")
    @TableLogic
    private Integer deleteFlag;



}
