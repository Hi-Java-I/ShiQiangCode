package com.naiterui.ehp.bs.doctor.dao.mongo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bs.doctor.prodocl.Message;

/**
 * 负责消息数据的持久化和消息数据的获取
 * <P>
 * File name : MessageDao.java
 * </P>
 * <P>
 * Author : zhouyanxin
 * </P>
 * <P>
 * Date : 2015年6月28日
 * </P>
 */
@Repository
public class MessageDao extends MongoBaseDao {

    /**
     * 消息记录的collectionName
     */
    private static final String COLLECTION_NAME = "m_message";

    /**
     * 最新咨询记录的collectionName
     */
    private static final String COLLECTION_NAME_LATELY_MESSAGE = "m_message2";

    @Autowired
    @Qualifier("imMongoTemplate")
    private MongoTemplate imMongoTemplate;

    @Override
    protected MongoTemplate getMongoTemplate() {
        return imMongoTemplate;
    }

    /**
     * 医生和患者聊天记录
     * @Title MessageDao.getMessageList
     * @Description 获取最新咨询，医生和患者聊天列表
     * @param doctorId
     * @param patientId
     * @return List<Message>
     * @History 2016年7月30日 下午2:06:37 by wangchuan
     */
    public List<Message> getMessageList(Long doctorId, Long patientId) {
        // 查询条件
        Criteria c1 = Criteria.where("from.id").is(doctorId).and("to.id").is(patientId).and("relation").is(1);// 医生to患者
        Criteria c2 = Criteria.where("from.id").is(patientId).and("to.id").is(doctorId).and("relation").is(0);// 患者to医生
        Criteria criteria = new Criteria().orOperator(c1, c2);

        // 分页查询
        return super.queryByPage(COLLECTION_NAME, Message.class, criteria, 1, Integer.MAX_VALUE, "asc", "sendTime");
    }

}
