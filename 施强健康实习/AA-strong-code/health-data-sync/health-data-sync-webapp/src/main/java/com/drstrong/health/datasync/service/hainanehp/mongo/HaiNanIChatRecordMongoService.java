package com.drstrong.health.datasync.service.hainanehp.mongo;

import com.drstrong.health.datasync.model.ehp.mongo.ChatRecord;
import com.drstrong.health.datasync.model.hainanehp.mongo.HaiNanChatRecord;
import java.util.List;

public interface HaiNanIChatRecordMongoService {

    void saveOrUpdateChatRecord(List<ChatRecord> chatRecords);
}
