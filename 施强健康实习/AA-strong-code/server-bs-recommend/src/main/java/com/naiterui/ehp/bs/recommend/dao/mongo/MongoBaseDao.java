package com.naiterui.ehp.bs.recommend.dao.mongo;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import com.naiterui.common.repository.page.Page;

/**
 * 基于Spring MongoTemplate的MongoDB操作封装 <P>File name : MongoBaseDao.java </P>
 * <P>Author : zhouyanxin </P> <P>Date : 2015年6月28日 </P>
 */
public abstract class MongoBaseDao {

    /**
     * mongodb template
     */
    protected abstract MongoTemplate getMongoTemplate();

    /**
     * 保存 MongoBaseDao.save()<BR> <P>Author : zhouyanxin </P> <P>Date :
     * 2014-10-20 </P>
     *
     * @param save
     * @param collectionName
     *
     * @return
     */
    protected <T> void save(T t, String collectionName) {
        this.getMongoTemplate().save(t, collectionName);
    }

    /**
     * 删除对象 MongoBaseDao.remove()<BR> <P>Author : zhouyanxin </P> <P>Date :
     * 2014-12-01 </P>
     *
     * @param t
     * @param collectionName
     *
     * @return
     */
    protected <T> void remove(T t, String collectionName) {
        this.getMongoTemplate().remove(t, collectionName);
    }

    /**
     * @param query
     * @param collectionName
     *
     * @Author He Qiang
     * @Date 2015年12月1日
     * @since 1.0.0
     */
    protected void remove(Query query, String collectionName) {
        this.getMongoTemplate().remove(query, collectionName);
    }

    /**
     * 更新对象 MongoBaseDao.update()<BR> <P>Author : zhouyanxin </P> <P>Date :
     * 2014-12-20 </P>
     *
     * @param update
     *
     * @return
     */
    protected <T> void updateFirst(Query query, Update update, Class<T> entityClass, String collectionName) {
        this.getMongoTemplate().updateFirst(query, update, entityClass, collectionName);
    }

    /**
     * @param query
     * @param update
     * @param collectionName
     *
     * @Author He Qiang
     * @Date 2015年12月1日
     * @since 1.0.0
     */
    protected <T> void updateFirst(Query query, Update update, String collectionName) {
        this.getMongoTemplate().updateFirst(query, update, collectionName);
    }

    /**
     * 分页查询 MongoBaseDao.find()<BR> <P>Author : zhouyanxin </P> <P>Date :
     * 2014-10-11 </P>
     *
     * @param query
     * @param entityClass
     * @param collectionName
     * @param page
     * @param num
     *
     * @return
     */

    protected <T> List<T> find(Query query, Class<T> entityClass, String collectionName) {
        return this.getMongoTemplate().find(query, entityClass, collectionName);
    }

    /**
     * 查询单条记录
     *
     * @param query
     * @param entityClass
     * @param collectionName
     *
     * @return
     *
     * @Author He Qiang
     * @Date 2015年12月1日
     * @since 1.0.0
     */

    protected <T> T findOne(Query query, Class<T> entityClass, String collectionName) {
        return this.getMongoTemplate().findOne(query, entityClass, collectionName);
    }

    /**
     * @param query
     * @param update
     * @param entityClass
     * @param collectionName
     *
     * @return
     *
     * @Author He Qiang
     * @Date 2015年12月1日
     * @since 1.0.0
     */

    protected <T> T findAndModify(Query query, Update update, Class<T> entityClass, String collectionName) {
        return this.getMongoTemplate().findAndModify(query, update, entityClass, collectionName);
    }

    /**
     * @param query
     * @param update
     * @param entityClass
     * @param collectionName
     *
     * @Author He Qiang
     * @Date 2015年12月1日
     * @since 1.0.0
     */
    protected <T> void updateMulti(Query query, Update update, Class<T> entityClass, String collectionName) {
        this.getMongoTemplate().updateMulti(query, update, entityClass, collectionName);
    }

    protected <T> void updateMulti(Query query, Update update, String collectionName) {
        this.getMongoTemplate().updateMulti(query, update, collectionName);
    }

    /**
     * @param query
     * @param update
     * @param collectionName
     *
     * @Author He Qiang
     * @Date 2015年12月1日
     * @since 1.0.0
     */
    protected <T> void upsert(Query query, Update update, String collectionName) {
        this.getMongoTemplate().upsert(query, update, collectionName);
    }

    /**
     * @param query
     * @param collectionName
     *
     * @return
     *
     * @Author He Qiang
     * @Date 2015年12月1日
     * @since 1.0.0
     */
    protected <T> long count(Query query, String collectionName) {
        return this.getMongoTemplate().count(query, collectionName);
    }

    /**
     * 查找全部 MongoBaseDao.findAll()<BR> <P>Author : zhouyanxin </P> <P>Date :
     * 2014-10-20 </P>
     *
     * @param save
     * @param collectionName
     *
     * @return
     */

    protected <T> List<T> findAll(Class<T> entityClass, String collectionName) {
        return this.getMongoTemplate().findAll(entityClass, collectionName);
    }

    /**
     * 查询总数量 MongoBaseDao.queryCount()<BR> <P>Author : zhouyanxin </P> <P>Date :
     * 2014-10-11 </P>
     *
     * @param query
     * @param collectionName
     *
     * @return
     */
    protected long queryCount(Query query, String collectionName) {
        return this.getMongoTemplate().count(query, collectionName);
    }

    /**
     * 分页查询 MongoBaseDao.queryByPage()<BR> <P>Author : zhouyanxin </P> <P>Date :
     * 2015年7月4日 </P>
     *
     * @param collectioinName
     * @param clazz
     * @param criteria
     * @param page
     * @param num
     * @param orderBy
     * @param orderByItem
     *
     * @return
     */

    protected <T> List<T> queryByPage(String collectionName, Class<T> entityClass, Criteria criteria, int pageNo, int pageSize, String orderBy,
                                      String orderByItem) {
        int skipNum = (pageNo - 1) * pageSize;
        Query query;
        if (Page.ASC.equals(orderBy)) {
            query = Query.query(criteria).skip(skipNum).limit(pageSize).with(new Sort(new Sort.Order(Direction.ASC, orderByItem)));
        } else {
            query = Query.query(criteria).skip(skipNum).limit(pageSize).with(new Sort(new Sort.Order(Direction.DESC, orderByItem)));
        }

        return this.find(query, entityClass, collectionName);
    }

    /**
     * 获取并删除满足条件的记录 MongoBaseDao.findAndRemove()<BR> <P>Author : zhouyanxin </P>
     * <P>Date : 2015年7月4日 </P>
     *
     * @param collectionName
     * @param entityClass
     * @param criteria
     *
     * @return
     */

    protected <T> List<T> findAndRemove(String collectionName, Class<T> entityClass, Query query) {
        return this.getMongoTemplate().findAllAndRemove(query, entityClass, collectionName);
        // return mongoTemplate.find(Query.query(criteria), entityClass,
        // collectionName);
    }
}