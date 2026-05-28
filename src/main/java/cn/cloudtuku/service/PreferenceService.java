package cn.cloudtuku.service;

import cn.cloudtuku.model.dto.GenerationRequest;
import cn.cloudtuku.model.entity.Preference;

public interface PreferenceService {
    Preference saveFromRequest(GenerationRequest request);
}
