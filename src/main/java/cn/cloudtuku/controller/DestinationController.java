package cn.cloudtuku.controller;

import cn.cloudtuku.common.result.R;
import cn.cloudtuku.model.entity.Attraction;
import cn.cloudtuku.repository.AttractionMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/destinations")
@RequiredArgsConstructor
public class DestinationController {

    private final AttractionMapper attractionMapper;

    @GetMapping
    public R<IPage<Attraction>> list(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "20") int size,
                                      @RequestParam(required = false) String city) {
        Page<Attraction> p = Page.of(page, size);
        if (city != null) {
            return R.ok(attractionMapper.selectPage(p,
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Attraction>()
                            .eq(Attraction::getCity, city)
                            .orderByDesc(Attraction::getLevel)));
        }
        return R.ok(attractionMapper.selectPage(p,
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Attraction>()
                        .orderByDesc(Attraction::getLevel)));
    }

    @GetMapping("/{id}")
    public R<Attraction> getById(@PathVariable Long id) {
        return R.ok(attractionMapper.selectById(id));
    }

    @GetMapping("/nearby")
    public R<List<Attraction>> nearby(@RequestParam double lng,
                                       @RequestParam double lat,
                                       @RequestParam(defaultValue = "5000") int radius,
                                       @RequestParam(defaultValue = "20") int limit) {
        return R.ok(attractionMapper.findNearby(lng, lat, radius, limit));
    }

    @GetMapping("/search")
    public R<IPage<Attraction>> search(@RequestParam String q,
                                        @RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "20") int size) {
        return R.ok(attractionMapper.selectPage(Page.of(page, size),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Attraction>()
                        .like(Attraction::getName, q)
                        .or()
                        .like(Attraction::getCity, q)));
    }
}
