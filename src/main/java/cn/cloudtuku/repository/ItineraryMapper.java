package cn.cloudtuku.repository;

import cn.cloudtuku.model.entity.Itinerary;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ItineraryMapper extends BaseMapper<Itinerary> {

    @Select("SELECT * FROM t_itinerary WHERE is_public = true AND deleted = false ORDER BY view_count DESC")
    IPage<Itinerary> findPublicItineraries(Page<Itinerary> page);

    @Select("SELECT * FROM t_itinerary WHERE user_id = #{userId} AND deleted = false ORDER BY created_at DESC")
    IPage<Itinerary> findByUserId(Page<Itinerary> page, @Param("userId") Long userId);

    @Select("SELECT * FROM t_itinerary WHERE destination = #{destination} AND is_public = true AND deleted = false ORDER BY rating DESC NULLS LAST LIMIT #{limit}")
    java.util.List<Itinerary> findTopByDestination(@Param("destination") String destination, @Param("limit") int limit);
}
