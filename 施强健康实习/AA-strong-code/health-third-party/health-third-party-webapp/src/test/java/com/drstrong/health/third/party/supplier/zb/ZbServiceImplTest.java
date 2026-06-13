package com.drstrong.health.third.party.supplier.zb;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.third.party.model.deposit.OrderFeedbackBody;
import com.drstrong.health.third.party.model.deposit.ZbCancelOrderDetailVo;
import com.drstrong.health.third.party.model.deposit.ZbMedicineListBody;
import com.drstrong.health.third.party.model.deposit.ZbOrderDetailFeedbackBody;
import com.drstrong.health.third.party.model.supplier.zb.enums.ZbEnum;
import com.drstrong.health.third.party.supplier.zb.dto.response.ZbResult;
import com.drstrong.health.third.party.supplier.zb.service.IZbService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/13 17:24
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class ZbServiceImplTest {
    @Resource
    private IZbService zbService;

    @Test
    public void testGetMedicalDetail() {
        // Act
        ZbResult<ZbMedicineListBody> m = zbService.getMedicalDetail("M", ZbEnum.GSP.getValue());

        // Assert
        assertTrue(m.isSuccess());
        System.out.println(m.getBody());
    }


    @Test
    public void testGetMedicineListRequest() {
        // Act
        ZbResult<ZbMedicineListBody> m = zbService.getMedicineListRequest(Collections.singletonList("03030012"),3);

        // Assert
        assertTrue(m.isSuccess());
    }


    @Test
    public void testGetOrderState() {
        // Act
        ZbResult<OrderFeedbackBody> orderState = zbService.getOrderState("23062109264306001", 3);

        // Assert
        assertTrue(orderState.isSuccess());
    }

    @Test
    public void cancelOrderDetailRequest() {
        List<ZbCancelOrderDetailVo> list=new ArrayList<>();
        ZbCancelOrderDetailVo zbCancelOrderDetailVo = new ZbCancelOrderDetailVo();
        zbCancelOrderDetailVo.setCount(new BigDecimal(1));
        zbCancelOrderDetailVo.setMedicine_id("2020041");
        list.add(zbCancelOrderDetailVo);
        // Act

        ZbResult<ZbOrderDetailFeedbackBody> zbOrderDetailFeedbackBodyZbResult = zbService.cancelOrderDetailRequest(list, "23062920413106006", 3);

        // Assert
        assertTrue(zbOrderDetailFeedbackBodyZbResult.isSuccess());
    }

    public static void main(String[] args) {
        System.out.println(CollUtil.intersection(Arrays.asList("1", "2", "3"), Arrays.asList("1", "5")));
    }
}
