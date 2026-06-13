package com.naiterui.ehp.bs.recommend.repository.mongo;



import com.naiterui.common.repository.core.BaseMongoRepository;
import com.naiterui.ehp.bs.recommend.bean.mongo.DrugRemindTrigger;

/**
 * @author gaoliangliang
 * @date 2019-06-20 21:31
 * @since 1.0.0
 */
public interface IDrugRemindTriggerRepository extends BaseMongoRepository<DrugRemindTrigger, String> {

    DrugRemindTrigger findFirstByRecomId(Long recomId);


    DrugRemindTrigger findFirstByOrderItemId(Long orderItemId);

}
