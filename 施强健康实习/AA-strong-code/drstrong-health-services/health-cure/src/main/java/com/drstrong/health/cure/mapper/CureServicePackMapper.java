package com.drstrong.health.cure.mapper;

import com.drstrong.health.cure.entity.servicepack.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @author xialiang
 * @Description
 * @date Created in 14:02 2021/9/7
 */
@Mapper
public interface CureServicePackMapper{
    CureServicePackOrder getOrderByOrderSn(@Param(value = "orderSn") String orderSn);
    /**
     * 定时任务每小时调用本接口：查询数据库中过期时间小于1小时的向rocketMq发送延时消息
     *
     */
    List<CureServiceBought> getExpiresInOneHourService(@Param(value = "expiredDate") Date expiredDate);
    /**
     * 服务包过期，重置current_status
     */
    Integer updatePackStatusExpired(@Param(value = "packId") Long packId, @Param(value = "ucPatientId")  Long ucPatientId);
    /**
     * 查询医院开启的服务包
     * @param hospitalIdList
     * @return
     */
    List<CureServicePack> findServicePacks(@Param(value = "hospitalIdList") List<Integer> hospitalIdList);

    /**
     * 查询患者已购买的服务
     * @param hospitalIdList
     * @param patientUserId
     * @return
     */
    List<CureServiceBought> findMyPacksByHospitalsAndPatientId(@Param(value = "hospitalIdList") List<Integer> hospitalIdList, @Param(value = "patientUserId") Long patientUserId);

    /**
     * 查询服务包价格
     * @param packId
     * @return
     */
    CureServicePack getPriceOfServicePack(@Param(value = "packId") Long packId);

    /**
     * 查询服务包中包含的服务列表
     * @param packId
     * @return
     */
    List<CureService> serviceDetail(@Param(value = "packId") Long packId);

    /**
     * 查询已购买的服务
     * @param packId
     * @param ucPatientId
     * @return
     */
    List<CureServiceBought> findMyPacksByPackIdAndPatientId(@Param(value = "packId") Long packId, @Param(value = "ucPatientId")  Long ucPatientId);

    /**
     * 保存预约信息
     * @param cureReserveOrder
     * @return
     */
    Integer saveReserveInfo(CureReserveOrder cureReserveOrder);

    /**
     * 服务预约
     * @return
     */
    CureServiceBought getSvcIdAndPackId(@Param(value = "id") Long id);

    Integer updateNumberOfTimesLeft(@Param(value = "cureServiceBought") CureServiceBought cureServiceBought);
    /**
     * 患者是否存在服务
     * @param ucPatientId
     * @param serviceName
     * @return
     */
    List<CureServiceBought> serviceIsAvailable(@Param(value = "ucPatientId") Long ucPatientId, @Param(value = "hospitalId") Integer hospitalId, @Param(value = "serviceName") String serviceName);

    CureServiceBought serviceIsAvailableById(@Param(value = "id") Long id);

    /**
     * 保存服务使用信息
     * @param cureServiceUsageRecord
     * @return
     */
    Integer saveServiceUsageRecord(CureServiceUsageRecord cureServiceUsageRecord);
    /**
     * 保存服务包订单
     * @param servicePackOrder
     * @return
     */
    Integer saveServicePackOrder(CureServicePackOrder servicePackOrder);
    /**
     *
     */
    String getOrderSnByUserAndPack(@Param(value = "packId") Long packId, @Param(value = "ucPatientId")  Long ucPatientId);
    /**
     * 根据订单号查询服务包订单
     * @param orderSn
     * @return
     */
    CureServicePackOrder getCureServicePackOrderByOrderSn(String orderSn);

    /**
     * 24小时订单失效时更新服务包订单状态
     * @param cureServicePackOrder
     * @return
     */
    Integer updateOrderStatus(CureServicePackOrder cureServicePackOrder);

    /**
     * 支付后更新服务包订单
     * @param cureServicePackOrder
     * @return
     */
    Integer updateCureServicePackOrder(CureServicePackOrder cureServicePackOrder);

    /**
     * 已购买服务包的情况下再次续费服务包时查询已购买服务包信息
     * @param packId
     * @param ucPatientId
     * @return
     */
    List<CureServiceBought> cureServicePackPreBuy(@Param(value = "packId") Long packId, @Param(value = "ucPatientId") Long ucPatientId);

    /**
     * 已购买服务包的情况下再次续费服务包时更新已购买服务包信息 过期时间、服务剩余次数等
     * @param cureServiceBoughtList
     * @return
     */
    Integer updateSvcPackPackBought(@Param(value = "cureServiceBoughtList") List<CureServiceBought> cureServiceBoughtList);

    /**
     * 查询是否已购买服务包
     * @param packId
     * @return
     */
    Integer getNumOfServiceBought(@Param(value = "packId") Long packId, @Param(value = "ucPatientId") Long ucPatientId);

    /**
     * 获取服务包的有效期
     * @param packId
     * @return
     */
    Integer getDaysOfServicePack(@Param(value = "packId") Long packId);
    /**
     * 查询服务包中包含的默认服务
     * @param packId
     * @return
     */
    List<CureServiceBought> getServiceModel(@Param(value = "packId")Long packId);

    /**
     * 新购买服务包 插入购买表中
     * @param cureServiceBoughtList
     * @return
     */
    Integer insertIntoServiceBought(@Param(value = "cureServiceBoughtList") List<CureServiceBought> cureServiceBoughtList);

    CureServiceBought getServiceForReserve(@Param(value = "id") Long id,
                                           @Param(value = "serviceName") String serviceName,
                                           @Param(value = "ucPatientId") Long ucPatientId);

    Integer getNumOfServiceBoughtNoExpired(@Param(value = "packId") Long packId, @Param(value = "ucPatientId") Long ucPatientId);

    /**
     *
     */
    CureServicePackOrder getOrderByUserAndPack(@Param(value = "packId") Long packId, @Param(value = "ucPatientId")  Long ucPatientId);
}
