package cn.cloudtuku.repository;

import cn.cloudtuku.model.entity.Attraction;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AttractionMapper extends BaseMapper<Attraction> {

    @Select("""
        SELECT * FROM t_attraction
        WHERE ST_DWithin(
            ST_SetSRID(ST_MakePoint(longitude, latitude), 4326),
            ST_SetSRID(ST_MakePoint(#{lng}, #{lat}), 4326),
            #{radiusMeters} / 1609.344 / 69.0
        )
        AND deleted = false
        ORDER BY level DESC
        LIMIT #{limit}
    """)
    List<Attraction> findNearby(@Param("lng") double lng,
                                 @Param("lat") double lat,
                                 @Param("radiusMeters") int radiusMeters,
                                 @Param("limit") int limit);

    @Select("""
        SELECT * FROM t_attraction
        WHERE city = #{city} AND deleted = false
        ORDER BY level DESC, suggested_duration DESC
        LIMIT #{limit}
    """)
    List<Attraction> findByCity(@Param("city") String city, @Param("limit") int limit);
}
