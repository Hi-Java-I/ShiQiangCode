package com.drstrong.health.im.service.mongo;

import com.drstrong.health.im.domain.mongo.ImMultMsg;

public interface ImMultMsgMongoService {

    void save(ImMultMsg multMsg);

    ImMultMsg get(String multMsgId);
}
