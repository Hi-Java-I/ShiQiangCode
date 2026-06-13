package com.drstrong.health.order.dao.mongodb;

import cn.strong.common.base.Page;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.dto.OrderStatusDTO;
import com.drstrong.health.order.model.entity.WholeOrderInfoMongoDO;
import com.drstrong.health.order.model.request.OrderAgreementDetailRequest;
import com.drstrong.health.order.model.request.OrderAgreementInvoiceRequest;
import com.drstrong.health.order.model.request.OrderSearchRequest;
import com.drstrong.health.order.model.request.financial.FinancialRequest;
import com.drstrong.health.order.model.response.financial.FinancialBuyItemResponse;
import com.drstrong.health.order.model.vo.OrderAgreementDetailVO;
import com.drstrong.health.order.model.vo.OrderAgreementInvoiceVO;
import org.apache.commons.lang3.tuple.Pair;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * @ClassName: WholeOrderInfoMongoDAO
 * @Author:fant
 * @Description: TODO
 * @Date:Create in 16:41 2021/12/19
 * @version: TODO
 */
public interface WholeOrderInfoMongoDAO {

    void save(WholeOrderInfoMongoDO wholeOrderInfoMongoDO);

    Page<WholeOrderInfoMongoDO> cmsPageQueryByCondition(OrderSearchRequest orderSearchRequest);

    List<WholeOrderInfoMongoDO> cmsQueryByCondition(OrderSearchRequest orderSearchRequest);


    WholeOrderInfoMongoDO findByOrderSn(String orderSn);

    List<WholeOrderInfoMongoDO> listByBusinessIds(Set<Long> businessIds);

    Long updateByOrderStatusDTO(OrderStatusDTO source);

    Long updateByLogisticsOrderMongoDO(WholeOrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderMongoDO);

    Long updateByOrderInvoiceMongoDO(WholeOrderInfoMongoDO.OrderInvoiceMongoDO orderInvoiceMongoDO);

    Long updateByOrderAddressMongoDO(WholeOrderInfoMongoDO.OrderReceiverMongoDO orderReceiverMongoDO);

    Long updatePostsaleMongoDOByOrderSn(WholeOrderInfoMongoDO.PostsaleMongoDO postsaleMongoDO, String orderSn);

    Long updatePostsaleItemMongoDOByOrderSn(List<WholeOrderInfoMongoDO.PostsaleItemMongoDO> itemMongoDOS, String orderSn);

    PageResult<WholeOrderInfoMongoDO> buyItemPage(@Valid FinancialRequest request);

    /**
     *
     * @author liuqiuyi
     * @date 2022/10/26 09:35
     */
    @Deprecated
    List<WholeOrderInfoMongoDO> queryDeliveryTimeIsNull();

    @Deprecated
    Long updateDeliveryTime(String orderSn, LocalDateTime deliveryTime);

    Pair<List<OrderAgreementDetailVO>, Long> queryOrderAgreement(OrderAgreementDetailRequest orderAgreementDetailRequest, List<String> prescriptionSnList, Boolean isPage);

    Pair<List<OrderAgreementInvoiceVO>, Long> queryOrderAgreementInvoice(OrderAgreementInvoiceRequest orderAgreementInvoiceRequest, List<String> prescriptionSnList, Boolean isPage);
}
