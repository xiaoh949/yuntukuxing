package cn.cloudtuku.repository;

import cn.cloudtuku.model.entity.Preference;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PreferenceMapper extends BaseMapper<Preference> {
}
