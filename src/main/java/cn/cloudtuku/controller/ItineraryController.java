package cn.cloudtuku.controller;

import cn.cloudtuku.common.result.R;
import cn.cloudtuku.model.dto.GenerationRequest;
import cn.cloudtuku.model.entity.Favorite;
import cn.cloudtuku.model.entity.Itinerary;
import cn.cloudtuku.model.entity.Preference;
import cn.cloudtuku.orchestrator.ItineraryGenerationOrchestrator;
import cn.cloudtuku.orchestrator.ItineraryGenerationOrchestrator.GenerationStatus;
import cn.cloudtuku.repository.FavoriteMapper;
import cn.cloudtuku.repository.ItineraryMapper;
import cn.cloudtuku.service.PreferenceService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/itineraries")
@RequiredArgsConstructor
public class ItineraryController {

    private final PreferenceService preferenceService;
    private final ItineraryGenerationOrchestrator orchestrator;
    private final ItineraryMapper itineraryMapper;
    private final FavoriteMapper favoriteMapper;
    private final JdbcTemplate jdbcTemplate;
    private final io.minio.MinioClient minioClient;

    @PostMapping("/generate")
    public R<Itinerary> generate(@Valid @RequestBody GenerationRequest request) {
        // Save user preference from request
        Preference preference = preferenceService.saveFromRequest(request);

        // Trigger async generation
        Itinerary itinerary = orchestrator.startGeneration(preference);
        return R.ok(itinerary);
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        Itinerary itinerary = itineraryMapper.selectById(id);
        if (itinerary == null) return R.fail(404, "行程不存在");
        long userId = StpUtil.getLoginIdAsLong();
        if (userId != itinerary.getUserId()) return R.fail(403, "无权删除");
        itineraryMapper.deleteById(id); // MyBatis-Plus soft delete
        return R.ok();
    }

    // Check if current user owns this itinerary (requires login)
    private boolean isOwner(Itinerary it) {
        if (!StpUtil.isLogin()) return false;
        return StpUtil.getLoginIdAsLong() == it.getUserId();
    }

    @GetMapping("/{id}")
    public R<Itinerary> getById(@PathVariable Long id) {
        Itinerary itinerary = itineraryMapper.selectById(id);
        if (itinerary == null) return R.fail(404, "行程不存在");
        // Public itineraries: anyone can view. Private: only owner.
        if (!Boolean.TRUE.equals(itinerary.getIsPublic()) && !isOwner(itinerary)) {
            return R.fail(403, "无权查看此行程");
        }
        return R.ok(itinerary);
    }

    @GetMapping("/{id}/status")
    public R<GenerationStatus> getStatus(@PathVariable Long id) {
        GenerationStatus status = orchestrator.getStatus(id);
        if (status == null) {
            // Check DB status
            Itinerary itinerary = itineraryMapper.selectById(id);
            if (itinerary != null) {
                GenerationStatus dbStatus = new GenerationStatus();
                dbStatus.setStatus(itinerary.getStatus());
                dbStatus.setProgressPercent("COMPLETED".equals(itinerary.getStatus()) ? 100 : 0);
                return R.ok(dbStatus);
            }
            return R.fail(404, "行程不存在");
        }
        return R.ok(status);
    }

    @GetMapping("/public")
    public R<IPage<Itinerary>> publicItineraries(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        return R.ok(itineraryMapper.findPublicItineraries(Page.of(page, size)));
    }

    @GetMapping("/mine")
    public R<IPage<Itinerary>> myItineraries(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = StpUtil.getLoginIdAsLong();
        return R.ok(itineraryMapper.findByUserId(Page.of(page, size), userId));
    }

    @PutMapping("/{id}/public")
    public R<?> setPublic(@PathVariable Long id, @RequestParam boolean isPublic) {
        Itinerary itinerary = itineraryMapper.selectById(id);
        if (itinerary == null) return R.fail(404, "行程不存在");
        if (!isOwner(itinerary)) return R.fail(403, "无权操作");
        // Use targeted SQL to avoid corrupting JSONB fields
        jdbcTemplate.update("UPDATE t_itinerary SET is_public = ? WHERE id = ?", isPublic, id);
        return R.ok();
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<?> downloadPdf(@PathVariable Long id) {
        Itinerary itinerary = itineraryMapper.selectById(id);
        if (itinerary == null || itinerary.getPdfUrl() == null) {
            return ResponseEntity.notFound().build();
        }
        String url = itinerary.getPdfUrl();
        try {
            byte[] bytes;
            if (url.startsWith("http")) {
                // MinIO URL: http://host:9000/bucket/objectKey
                // Parse bucket and objectKey from URL
                String path = url.replaceFirst("https?://[^/]+/", "");
                String[] parts = path.split("/", 2);
                String bucket = parts[0];
                String objectKey = parts.length > 1 ? parts[1] : "";
                var stream = minioClient.getObject(
                    io.minio.GetObjectArgs.builder().bucket(bucket).object(objectKey).build());
                bytes = stream.readAllBytes();
                stream.close();
            } else {
                Path file = Path.of("data", "storage", url.replace("/storage/", ""));
                if (!Files.exists(file)) return ResponseEntity.notFound().build();
                bytes = Files.readAllBytes(file);
            }
            return ResponseEntity.ok()
                    .header("Content-Type", "application/pdf")
                    .header("Content-Disposition", "attachment; filename=itinerary-" + id + ".pdf")
                    .body(bytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{id}/stops")
    public R<?> updateStops(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Itinerary itinerary = itineraryMapper.selectById(id);
        if (itinerary == null) return R.fail(404, "行程不存在");
        if (!isOwner(itinerary)) return R.fail(403, "无权操作");
        // Update only plan_json using PostgreSQL jsonb_set to avoid corrupting other fields
        String daysJson = com.alibaba.fastjson2.JSON.toJSONString(body.get("days"));
        jdbcTemplate.update(
            "UPDATE t_itinerary SET plan_json = jsonb_set(plan_json, '{days}', ?::jsonb) WHERE id = ?",
            daysJson, id);
        return R.ok();
    }

    @GetMapping("/{id}/html")
    public ResponseEntity<?> viewHtml(@PathVariable Long id) {
        Itinerary itinerary = itineraryMapper.selectById(id);
        if (itinerary == null || itinerary.getHtmlUrl() == null) {
            return ResponseEntity.notFound().build();
        }
        String url = itinerary.getHtmlUrl();
        if (url.startsWith("http")) {
            return ResponseEntity.status(302).header("Location", url).build();
        }
        try {
            Path file = Path.of("data", "storage",
                    url.replace("/storage/", ""));
            if (!Files.exists(file)) return ResponseEntity.notFound().build();
            String html = Files.readString(file);
            return ResponseEntity.ok()
                    .header("Content-Type", "text/html; charset=utf-8")
                    .body(html);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/{id}/retry")
    public R<?> retry(@PathVariable Long id) {
        Itinerary old = itineraryMapper.selectById(id);
        if (old == null) return R.fail(404, "行程不存在");
        if (!isOwner(old)) return R.fail(403, "无权操作");
        // Reset old itinerary and re-generate in-place
        jdbcTemplate.update(
            "UPDATE t_itinerary SET status = 'GENERATING', plan_json = '{}', error_message = null WHERE id = ?", id);
        // Re-trigger generation on the existing preference with defaults
        Preference pref = new Preference();
        pref.setUserId(old.getUserId());
        pref.setId(old.getPreferenceId());
        pref.setDestination(old.getDestination());
        pref.setStartDate(old.getStartDate());
        pref.setEndDate(old.getEndDate());
        pref.setBudgetLevel("STANDARD");
        pref.setPace("MODERATE");
        pref.setCompanions("SOLO");
        pref.setTransport("MIXED");
        pref.setStatus("SUBMITTED");
        // Orchestrator creates a new itinerary - soft-delete the old one after
        Itinerary result = orchestrator.startGeneration(pref);
        itineraryMapper.deleteById(id);
        return R.ok(result);
    }

    @PostMapping("/{id}/favorite")
    public R<?> favorite(@PathVariable Long id) {
        long userId = StpUtil.getLoginIdAsLong();
        Itinerary itinerary = itineraryMapper.selectById(id);
        if (itinerary == null) return R.fail(404, "行程不存在");
        // Check if already favorited (UNIQUE constraint)
        if (favoriteMapper.exists(userId, id)) return R.fail(400, "已收藏");
        Favorite fav = new Favorite();
        fav.setUserId(userId);
        fav.setItineraryId(id);
        favoriteMapper.insert(fav);
        return R.ok(Map.of("favorited", true));
    }

    @DeleteMapping("/{id}/favorite")
    public R<?> unfavorite(@PathVariable Long id) {
        long userId = StpUtil.getLoginIdAsLong();
        favoriteMapper.deleteByUserAndItinerary(userId, id);
        return R.ok(Map.of("favorited", false));
    }

    @GetMapping("/favorites")
    public R<?> myFavorites() {
        long userId = StpUtil.getLoginIdAsLong();
        List<Long> ids = favoriteMapper.findItineraryIdsByUserId(userId);
        if (ids.isEmpty()) return R.ok(List.of());
        List<Itinerary> list = itineraryMapper.selectBatchIds(ids);
        // Filter out soft-deleted
        list.removeIf(it -> it.getDeleted() != null && it.getDeleted());
        return R.ok(list);
    }

    @GetMapping("/{id}/favorite/status")
    public R<?> favoriteStatus(@PathVariable Long id) {
        boolean fav = false;
        if (StpUtil.isLogin()) {
            long userId = StpUtil.getLoginIdAsLong();
            fav = favoriteMapper.exists(userId, id);
        }
        return R.ok(Map.of("favorited", fav));
    }
}