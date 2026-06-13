package com.naiterui.ehp.bs.doctor.dao.mongo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bs.doctor.vo.PushBatch;

@Repository
public class PushBatchDao extends MongoBaseDao {

    /**
     * 消息记录的collectionName
     */
    private static final String COLLECTION_NAME = "m_push_batch";

    private static final Integer READ_SIZE = 5000;

    /**
     * IM相关数据库持久化模板对象
     */
    @Autowired
    @Qualifier("pushMongoTemplate")
    private MongoTemplate pushMongoTemplate;

    /**
     * 重写父类方法
     * 返回IM相关数据库持久化模板对象
     * @Author zhouyanxin
     * @Date 2015年12月4日
     * @since 1.0.0
     * @return
     * @see MongoBaseDao#getMongoTemplate()
     */
    @Override
    protected MongoTemplate getMongoTemplate() {
        return pushMongoTemplate;
    }

    /**
     * <批量录入mongo发送任务>
     * PushBatchDao.saveMessage()
     * @Author fangguanhong
     * @Date 2016-5-11
     * @since 1.0.0
     * @param message
     */
    public void saveMessage(List<PushBatch> message) {
        super.saveBatch(message, COLLECTION_NAME);
    }

}
