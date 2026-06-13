package com.naiterui.ehp.bs.recommend.vo;

import com.naiterui.ehp.bp.bo.doctor.RecomDoctorBO;
import com.naiterui.ehp.bp.support.bean.annotation.Fen2Yuan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Id;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author xialiang
 * @Description
 * @date Created in 9:22 2021/8/23
 */
@Data
@ApiModel(value = "ConsultDetailVO", description = "问诊详情VO")

public class ConsultDetailVO {



    public static final Map<Integer, String> SERVICE_TYPE_MAP = new HashMap<Integer, String>(){{
        put(1, "线上诊室咨询");
    }};

    /**
     * 问诊状态 0：待支付 1：进行中 2:已结束 3：已取消 4：已删除
     */

    public static final Map<Integer, String> ORDER_STATUS = new HashMap<Integer, String>(){{
        put(0, "待支付");
        put(1,"进行中");
        put(2,"已结束");
        put(3,"已取消");
        put(4,"已删除");
    }};



    public ConsultDetailVO updateDoctor(RecomDoctorBO doctorBO) {
        this.doctorBO = doctorBO;
        return this;
    }
    RecomDoctorBO doctorBO;
    /**
     * 应付金额 分
     */
    @Fen2Yuan
    @ApiModelProperty(value = "金额")
    private Integer price;
    /**
     * 当订单未未支付时的剩余时间
     */
    private Long timeLeft;
    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * consult_room_order id
     */
    @Id
    private Long id;
    /**
     *问诊类型
     */
    private Integer serviceTypeCode;
    /**
     *问诊类型
     */
    @ApiModelProperty(value = "问诊类型")
    private String serviceType;
    /**
     *订单号
     */
    @ApiModelProperty(value = "订单号")
    private String orderSN;
    /**
     *下单时间
     */
    @ApiModelProperty(value = "下单时间")
    private Date createdAt;
    /**
     *金额(分)
     */
    @ApiModelProperty(value = "金额")
    @Fen2Yuan
    private Integer amount;
    /**
     *支付方式
     */
    @ApiModelProperty(value = "支付方式")
    private String payType;
    /**
     *支付时间
     */
    @ApiModelProperty(value = "支付时间")
    private Date payTime;
    /**
     *取消时间
     */
    @ApiModelProperty(value = "取消时间")
    private Date canceledAt;
    /**
     * 订单状态
     */
    private Integer statusCode;
    /**
     * 订单状态
     */
    @ApiModelProperty(value = "问诊状态 0：待支付 1：进行中 2:已结束 3：已取消 4：已删除")
    private String status;

    public ConsultDetailVO updateStatus(){
        if (statusCode != null){
            status = ORDER_STATUS.get(statusCode);
            if (statusCode == 0){
                timeLeft = (30 * 60) - (System.currentTimeMillis() - createdAt.getTime()) / 1000;
            }
        }
        return this;
    }
    public ConsultDetailVO updateServiceType(){
        if (serviceTypeCode != null){
            serviceType = SERVICE_TYPE_MAP.get(serviceTypeCode);
        }
        return this;
    }
}
