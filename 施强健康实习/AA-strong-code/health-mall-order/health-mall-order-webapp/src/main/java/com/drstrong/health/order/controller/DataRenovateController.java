package com.drstrong.health.order.controller;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.order.dao.mongodb.WholeOrderInfoMongoDAO;
import com.drstrong.health.order.model.entity.WholeOrderInfoMongoDO;
import com.drstrong.health.order.mq.model.event.OrderHealthBdInfoEvent;
import com.drstrong.health.order.service.IDataRenovateService;
import com.drstrong.health.postsale.remote.api.Postsale2OrderRemoteApi;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * 数据修复使用
 *
 * @author liuqiuyi
 * @date 2022/9/21 15:58
 */
@Slf4j
@RestController
@RequestMapping("/inner/order/renovate")
public class DataRenovateController {

    @Resource
    private IDataRenovateService dataRenovateService;

    @Resource
    private Postsale2OrderRemoteApi postsale2OrderRemoteApi;

    @Resource
    private WholeOrderInfoMongoDAO wholeOrderInfoMongoDAO;

    /**
     * 用于 erp 组织架构变动后,重新跑尾表的数据使用
     *
     * @author liuqiuyi
     * @date 2022/9/23 16:48
     */
    @PostMapping("/dept/update")
    public ResultVO<Object> updateDept(@RequestBody List<String> subOrderSnList) {
        log.info("开始进行尾表数据修复!!请求参数为:{}", JSONUtil.toJsonStr(subOrderSnList));
        Integer size = dataRenovateService.updateDept(subOrderSnList);
        log.info("尾表数据修复完成,总共修复 {} 条数据!", size);
        return ResultVO.success(size);
    }

    /**
     * 用于出现数据缺失的场景下,手动从 order 表中补充数据
     *
     * @param subOrderSnList 子订单编号集合
     * @author liuqiuyi
     * @date 2022/9/27 10:11
     */
    @PostMapping("/dept/add")
    public ResultVO<Object> addDept(@RequestBody List<String> subOrderSnList) {
        log.info("开始手动添加尾表数据!!请求参数为:{}", JSONUtil.toJsonStr(subOrderSnList));
        Integer size = dataRenovateService.addDept(subOrderSnList);
        log.info("完成手动添加尾表数据,总共修复 {} 条数据!", size);
        return ResultVO.success(size);
    }

    /**
     * 在已知消息体的情况下,手动重发尾表 MQ 消息
     *
     * @author liuqiuyi
     * @date 2022/9/27 19:30
     */
    @PostMapping("/dept/mq/resend")
    public ResultVO<Object> mqReSend(@RequestBody List<OrderHealthBdInfoEvent> orderHealthBdInfoEvents) {
        log.info("开始手动重发尾表的MQ消息!!请求参数为:{}", JSONUtil.toJsonStr(orderHealthBdInfoEvents));
        Integer size = dataRenovateService.mqReSend(orderHealthBdInfoEvents);
        log.info("完成手动重发尾表的MQ消息!!总共修复 {} 条数据!", size);
        return ResultVO.success(size);
    }

    @RequestMapping("/postsale/update")
    public ResultVO<Object> updatePostsale() {
        log.info("---------------------------开始处理售后订单信息---------------------------");
        List<WholeOrderInfoMongoDO> postsaleInfoToOrderDTOList = postsale2OrderRemoteApi.getAllPostsaleInfoToOrderDTO().getData();
        if (CollectionUtil.isEmpty(postsaleInfoToOrderDTOList)) {
            return ResultVO.failed("没找到售后单");
        }
        log.info("共需要处理{}条", postsaleInfoToOrderDTOList.size());
        int i = 0;
        for (WholeOrderInfoMongoDO wholeOrderInfoMongoDO : postsaleInfoToOrderDTOList) {
            if (wholeOrderInfoMongoDO.getPostsaleMongoDO() == null || StringUtils.isBlank(wholeOrderInfoMongoDO.getPostsaleMongoDO().getOrderSn())) {
                continue;
            }
            wholeOrderInfoMongoDAO.updatePostsaleMongoDOByOrderSn(wholeOrderInfoMongoDO.getPostsaleMongoDO(), wholeOrderInfoMongoDO.getPostsaleMongoDO().getOrderSn());
            wholeOrderInfoMongoDAO.updatePostsaleItemMongoDOByOrderSn(wholeOrderInfoMongoDO.getPostsaleItemMongoDOList(), wholeOrderInfoMongoDO.getPostsaleMongoDO().getOrderSn());
            log.info("第{}条，处理成功", ++i);
        }
        log.info("---------------------------开始处理售后订单信息成功啦！---------------------------");
        return ResultVO.success();
    }

    /**
     * 手动生成订单 mongo 表的数据
     *
     * @author liuqiuyi
     * @date 2022/12/2 11:59
     */
    @PostMapping("/add/order/mongo")
    public ResultVO<Object> addOrderMongo(@RequestBody Set<String> orderSnList) {
        dataRenovateService.addOrderMongo(orderSnList);
        return ResultVO.success();
    }

    /**
     * 手动更新mongo 表数据,需要和上面的接口配合使用(因为上面的接口是异步处理,所以需要执行完成后调用这个接口)  ↑↑↑
     *
     * @author liuqiuyi
     * @date 2022/12/2 11:59
     */
    @PostMapping("/update/mongo/other")
    public ResultVO<Object> updateMongoOtherInfo(@RequestBody Set<String> orderSnList) {
        dataRenovateService.updateMongoOtherInfo(orderSnList);
        return ResultVO.success();
    }

    /**
     * 数据修复：供应链四期上线完成后，将老系统中未购买的购物车数据同步到新的商城购物车中
     * <p/> 一次性接口，调用后可删除
     * <p/> 数据同步范围：西药处方-近24h  健康辅助方-近6个月
     *
     * @author liuqiuyi
     * @date 2023/10/24 14:13
     */
    @GetMapping("/old/cart/sync")
    public ResultVO<Void> oldCartSync() {
        dataRenovateService.oldCartSync();
        return ResultVO.success();
    }

    @RequestMapping("/repairOrderDeptData")
    protected ReturnT<String> repairOrderDeptData(@RequestParam(value = "date", required = false) String date,
                                                  @RequestParam(value = "orderSnList", required = false) Set<String> orderSnList,
                                                  @RequestParam(value = "currentTime", required = false, defaultValue = "false") Boolean currentTime) {
        XxlJobHelper.log("xxl-job, repairOrderDeptData start.");
        log.info("orderInvoiceFailAlarmJob---start---->修复订单维度表数据");
        try {
            dataRenovateService.repairOrderDeptData(date, orderSnList, currentTime);
        } catch (Exception e) {
            log.error("invoke xxljob repairOrderDeptData fail !!", e);
            XxlJobHelper.log("xxl-job, repairOrderDeptData fail !!!,erorrMessage:{}", e.getMessage());
        }
        log.info("repairOrderDeptData---end---->修复订单维度表数据");
        XxlJobHelper.log("xxl-job, repairOrderDeptData end.");
        return ReturnT.SUCCESS;
    }

    /**
     * 重新推送订单到供应商,无视订单状态,用于极端场景数据推送
     *
     * @author liuqiuyi
     * @date 2025/2/3 15:34
     */
    @PostMapping("/re-push-order")
    public ResultVO<Void> rePushOrder(@RequestBody List<String> orderSnList) {
        dataRenovateService.rePushOrder(orderSnList);
        return ResultVO.success();
    }

}
