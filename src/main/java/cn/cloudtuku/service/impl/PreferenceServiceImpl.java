package cn.cloudtuku.service.impl;

import cn.cloudtuku.model.dto.GenerationRequest;
import cn.cloudtuku.model.entity.Preference;
import cn.cloudtuku.repository.PreferenceMapper;
import cn.cloudtuku.service.PreferenceService;
import cn.dev33.satoken.stp.StpUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PreferenceServiceImpl implements PreferenceService {

    private final PreferenceMapper preferenceMapper;

    @Override
    public Preference saveFromRequest(GenerationRequest request) {
        Preference preference = new Preference();
        // Get current user from Sa-Token, fallback to test user
        Long userId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : 1L;
        preference.setUserId(userId);
        preference.setDestination(request.getDestination());
        preference.setCityCode(request.getCityCode());
        preference.setStartDate(request.getStartDate());
        preference.setEndDate(request.getEndDate());
        preference.setBudgetLevel(request.getBudgetLevel());
        preference.setPace(request.getPace());
        preference.setCompanions(request.getCompanions());
        preference.setTransport(request.getTransport());
        preference.setSpecialReqs(request.getSpecialReqs());
        preference.setStatus("SUBMITTED");

        Map<String, Object> travelStyle = new HashMap<>();
        travelStyle.put("interests", request.getInterests() != null
                ? request.getInterests() : List.of());
        travelStyle.put("avoid", request.getAvoid() != null
                ? request.getAvoid() : List.of());
        travelStyle.put("mustSee", request.getMustSee() != null
                ? request.getMustSee() : List.of());
        preference.setTravelStyle(JSON.toJSONString(travelStyle));

        preferenceMapper.insert(preference);
        return preference;
    }
}
