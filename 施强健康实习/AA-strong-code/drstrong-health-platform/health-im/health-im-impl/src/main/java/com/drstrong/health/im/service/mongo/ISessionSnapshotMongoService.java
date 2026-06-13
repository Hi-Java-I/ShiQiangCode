package com.drstrong.health.im.service.mongo;

import com.drstrong.health.imapi.domain.dto.SessionSnapshotInfo;
import com.drstrong.health.imapi.domain.dto.SessionSnapshotsDTO;

import java.util.List;

/**
 * @description: 会话快照信息
 * @author: xushaohua
 * @date: 2021-11-8
 */
public interface ISessionSnapshotMongoService {

    void saveOrUpdateSessionSnapshots(SessionSnapshotsDTO groupInfoDTO);

    List<SessionSnapshotInfo> getSessionSnapshotInfo(Integer identityType, Long userId);
}
