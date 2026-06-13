package com.drstrong.health.datasync.dao.mybatis.mall.order.mongo;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.datasync.model.mall.order.entity.LogisticsRouteOrderDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

/**
 * @author lsx
 * @projectName order
 * @createTime 2022/03/15 09:55
 */
@Slf4j
@Repository
public class LogisticsRouteOrderMongoMapper {

	@Autowired
	@Qualifier("mongoMallOrderTemplate")
	private MongoTemplate mongoTemplate;

	public LogisticsRouteOrderDO getByOrderSn(String orderSn) {
		if (StrUtil.isBlank(orderSn)) {
			return null;
		}
		Query query = new Query();
		query.addCriteria(Criteria.where("orderSn").is(orderSn));
		return mongoTemplate.findOne(query, LogisticsRouteOrderDO.class);
	}
}
