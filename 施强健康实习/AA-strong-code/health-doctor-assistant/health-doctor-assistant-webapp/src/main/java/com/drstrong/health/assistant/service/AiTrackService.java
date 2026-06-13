package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.model.request.ai.track.AiTrackVO;

import java.util.List;

public interface AiTrackService {
    List<AiTrackVO> list(Long workOrderId);
}
