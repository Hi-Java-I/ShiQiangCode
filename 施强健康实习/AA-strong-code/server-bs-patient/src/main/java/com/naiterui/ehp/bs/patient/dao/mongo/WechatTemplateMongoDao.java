package com.naiterui.ehp.bs.patient.dao.mongo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bs.patient.prodocl.wechat.Template;

/**
 * @author zhoupeipei
 * @date 2019/4/8 下午6:18
 * @since 1.0.0
 */
@Repository
public class WechatTemplateMongoDao extends MongoBaseDao {

    private static final String COLLECTION_NAME = "m_wechat_template";

    @Autowired
    @Qualifier("patientMongoTemplate")
    private MongoTemplate patientTemplate;

    public void save(Template template) {
        super.save(template, COLLECTION_NAME);
    }

    @Override
    protected MongoTemplate getMongoTemplate() {
        return this.patientTemplate;
    }

    /**
     * 查询指定业务场景模板消息
     * @param sn
     *
     * @return
     */
    public Template findTemplateBySn(String sn) {
        Criteria criteria = Criteria.where("sn").is(sn);
        Query query = Query.query(criteria);
        List<Template> list = super.find(query, Template.class, COLLECTION_NAME);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }
}
