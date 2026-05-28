package cn.cloudtuku.repository;

import cn.cloudtuku.model.entity.Favorite;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {

    @Select("SELECT * FROM t_favorite WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<Favorite> findByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) > 0 FROM t_favorite WHERE user_id = #{userId} AND itinerary_id = #{itineraryId}")
    boolean exists(@Param("userId") Long userId, @Param("itineraryId") Long itineraryId);

    @Delete("DELETE FROM t_favorite WHERE user_id = #{userId} AND itinerary_id = #{itineraryId}")
    int deleteByUserAndItinerary(@Param("userId") Long userId, @Param("itineraryId") Long itineraryId);

    @Select("SELECT itinerary_id FROM t_favorite WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<Long> findItineraryIdsByUserId(@Param("userId") Long userId);
}
