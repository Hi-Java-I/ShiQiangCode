package com.drstrong.health.im.service.mongo.impl;

import com.drstrong.health.im.domain.mongo.SessionSnapshot;
import com.drstrong.health.im.service.mongo.ISessionSnapshotMongoService;
import com.drstrong.health.imapi.domain.dto.SessionSnapshotInfo;
import com.drstrong.health.imapi.domain.dto.SessionSnapshotsDTO;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @description: mongo相关操作实现类
 * @author: xushaohua
 * @date: 2021-11-8
 */
@Service
@Slf4j
public class SessionSnapshotMongoServiceImpl implements ISessionSnapshotMongoService {

    private static final String COLLECTION_IM_SESSION_SNAPSHOT = "im_session_snapshot";

    @Autowired
    private MongoTemplate mongoTemplate;


    @Override
    public void saveOrUpdateSessionSnapshots(SessionSnapshotsDTO groupInfoDTO) {
        // 查询是否有记录  有则更新  无则插入
        Query query = Query.query(Criteria.where("identityType").is(groupInfoDTO.getIdentityType())
                .and("ucUserId").is(groupInfoDTO.getUcUserId()));
        query.fields().include("_id");
        SessionSnapshot snapshot = mongoTemplate.findOne(query, SessionSnapshot.class);
        if (snapshot == null) {
            SessionSnapshot sessionSnapshot = new SessionSnapshot()
                    .setIdentityType(groupInfoDTO.getIdentityType())
                    .setUcUserId(groupInfoDTO.getUcUserId())
                    .setSessionSnapshotInfoList(groupInfoDTO.getSessionRecords())
                    .setTime(new Date());
            mongoTemplate.save(sessionSnapshot);
        } else {
            UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("_id")
                    .is(new ObjectId(snapshot.getId()))), new Update()
                    .set("sessionSnapshotInfoList", groupInfoDTO.getSessionRecords())
                    .set("time", new Date()), SessionSnapshot.class);
            log.info("saveOrUpdateSessionSnapshots updateFirst result: matchedCount={}, modifiedCount={}, groupInfoDTO={}"
                    , result.getMatchedCount(), result.getModifiedCount(), groupInfoDTO);
        }
    }

    @Override
    public List<SessionSnapshotInfo> getSessionSnapshotInfo(Integer identityType, Long userId) {
        if (identityType == null || userId == null) {
            return new ArrayList<>();
        }
        SessionSnapshot snapshot = mongoTemplate.findOne(Query.query(Criteria.where("identityType")
                .is(identityType).and("ucUserId").is(userId)), SessionSnapshot.class);
        return snapshot == null ? new ArrayList<>(): snapshot.getSessionSnapshotInfoList();
    }
}
