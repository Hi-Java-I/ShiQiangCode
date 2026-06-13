package com.naiterui.ehp.bs.recommend.service.job;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.order.constants.enums.QyWeixinUserEnum;
import com.naiterui.ehp.bs.recommend.dto.RequireMedicineStockDTO;
import com.naiterui.ehp.bs.recommend.service.IMedicationRequireService;
import com.naiterui.ehp.bs.recommend.util.QiWeiMessageUtil;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class StockNotEnoughJob {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private IMedicationRequireService medicationRequireService;

    @Value("${recommend.require.stock.warning.robot:https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=77c1ed96-fbfd-4742-aa37-f7c07d670d55}")
    private String recommendRequireStockWarningRobot;

    @Value("${recommend.require.stock.warning.env:apitest4.drstrong.cn/health-recommend}")
    private String env;


    @XxlJob("dealStockNotEnoughWarning")
    public ReturnT<String> dealStockNotEnoughWarning() {
        log.info("xxl-job, dealStockNotEnoughWarning start.");
        String dateKey = LocalDate.now().toString();

        List<RequireMedicineStockDTO> redisStockNotEnoughList = medicationRequireService.getRedisStockNotEnoughList(dateKey);

        List<RequireMedicineStockDTO> notEnoughMedicines = medicationRequireService.getRequireMedicineStockDTOS(redisStockNotEnoughList);

        if (CollUtil.isEmpty(notEnoughMedicines)) {
            log.info("dealStockNotEnoughWarning 库存不足药品已补足");
            return ReturnT.SUCCESS;
        }
        //按照requireId和skucode去重
        notEnoughMedicines = notEnoughMedicines.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(() ->
                                new TreeSet<>(Comparator
                                        .comparing(RequireMedicineStockDTO::getRequireId)
                                        .thenComparing(RequireMedicineStockDTO::getSkuCode)
                                )
                        ),
                        ArrayList::new
                ));
        notEnoughMedicines.sort(Comparator.comparing(RequireMedicineStockDTO::getApplyTime));

        //发送微信群聊报警信息
        sendStockNotEnoughWarning(notEnoughMedicines.size());

        //删除七天前的缓存
        LocalDate sevenDaysAgo = LocalDate.now().minusDays(7);
        String sevenDaysAgoKey = RedisKeyGenerator.XUFANG_INVENTORY_NOT_ENOUGH + ":" + sevenDaysAgo.toString();
        redisTemplate.delete(sevenDaysAgoKey);
        log.info("xxl-job, dealStockNotEnoughWarning end.");
        return ReturnT.SUCCESS;
    }

    private void sendStockNotEnoughWarning(Integer size) {
        String title = "库存预警(中西药)";
        String exportUrl = env + "/inner/medication/require/qiwei/alert/export";
        String content = "<font size = \"20\">**" + title + "**</font>\n" +
                "今日有" + size + "个续方申请存在药品库存不足,需要重点关注。\n\n\n" +
                "[查看明细](" + exportUrl + "?date=" + LocalDate.now().toString() + ")" +
                "<font color=\"comment\">(有效期为七天)</font>";
        QiWeiMessageUtil.sendWithUrlMarkDown(Collections.singletonList(QyWeixinUserEnum.ALL.getCode()), content, recommendRequireStockWarningRobot);
    }

}
