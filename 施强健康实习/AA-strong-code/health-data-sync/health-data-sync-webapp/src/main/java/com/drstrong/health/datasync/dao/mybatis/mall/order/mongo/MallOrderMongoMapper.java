package com.drstrong.health.datasync.dao.mybatis.mall.order.mongo;

import com.drstrong.health.datasync.model.mall.order.dto.OrderDataCheckResultDTO;
import com.drstrong.health.datasync.model.mall.order.entity.MallOrderDataCheckResultMongoDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2022/11/21 14:16
 */
@Slf4j
@Component
public class MallOrderMongoMapper {
	@Autowired
	@Qualifier("mongoMallOrderTemplate")
	private MongoTemplate mongoTemplate;

	public void saveTask(MallOrderDataCheckResultMongoDO mallOrderDataCheckResultMongoDO) {
		mongoTemplate.save(mallOrderDataCheckResultMongoDO);
	}

	public void updateById(String id, List<OrderDataCheckResultDTO> dataCheckResultDTOList, Integer taskStatus) {
		Criteria queryFilter = Criteria.where("_id").is(id).and("delFlag").is(Boolean.FALSE);
		Update update = Update
				.update("dataCheckResultDTOList", dataCheckResultDTOList)
				.set("changedAt", LocalDateTime.now())
				.set("taskStatus", taskStatus);
		mongoTemplate.updateMulti(Query.query(queryFilter), update, MallOrderDataCheckResultMongoDO.class);
	}
}
