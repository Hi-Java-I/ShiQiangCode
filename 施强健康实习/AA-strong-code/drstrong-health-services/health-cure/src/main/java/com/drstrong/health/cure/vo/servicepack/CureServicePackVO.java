package com.drstrong.health.cure.vo.servicepack;


import com.drstrong.health.common.annotation.Fen2Yuan;
import com.drstrong.health.cure.vo.doctor.CureDoctorVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 服务包详情
 * @author xialiang
 * @Description
 * @date Created in 10:34 2021/9/7
 */
@Data
@Builder
@ApiModel
public class CureServicePackVO {

    /**
     * 医生信息
     */
    @ApiModelProperty("医生信息")
    private CureDoctorVO doctorVO;
    /**
     * 服务包字典表id
     */
    @ApiModelProperty("服务包id")
    private Long id;
    /**
     * 服务包名称
     */
    @ApiModelProperty("服务包名称")
    private String name;
    /**
     * 服务包购买时的价格
     */
    @ApiModelProperty("服务包购买时的价格")
    @Fen2Yuan
    private Integer price;
    /**
     * 医院id
     */
    @ApiModelProperty("医院id")
    private Long hospitalId;
    /**
     * 医院名称
     */
    @ApiModelProperty("医院名称")
    private String hospitalName;
    /**
     * 患者id
     */
    @ApiModelProperty("患者id")
    private Long patientId;
    /**
     * 患者用户中心id
     */
    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;
    /**
     * 服务包过期时间
     */
    @ApiModelProperty("服务包过期时间")
    private Date expiredTime;
    /**
     * 服务包状态 1：有效 2：已过期 3： 待支付
     */
    @ApiModelProperty("服务包状态 1：有效 2：已过期 3： 待支付")
    private Integer packageStatus;

    /**
     * 服务类型
     */
    @ApiModelProperty("服务类型")
    private List<CureServiceVO> serviceList;
}
