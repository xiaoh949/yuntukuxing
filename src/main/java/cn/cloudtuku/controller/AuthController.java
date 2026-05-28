package cn.cloudtuku.controller;

import cn.cloudtuku.common.result.R;
import cn.dev33.satoken.stp.StpUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.web.bind.annotation.*;

import java.sql.Statement;
import java.util.Map;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JdbcTemplate jdbcTemplate;

    @PostMapping("/register")
    public R<Map<String, Object>> register(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String smsCode = body.get("smsCode");
        if (phone == null || phone.isEmpty()) return R.fail(400, "手机号不能为空");
        if (!phone.matches("^1[3-9]\\d{9}$")) return R.fail(400, "手机号格式不正确");

        // Check if already registered
        Long existing = jdbcTemplate.query(
                "SELECT id FROM t_user WHERE phone = ? AND deleted = false",
                rs -> rs.next() ? rs.getLong("id") : null, phone);
        if (existing != null) return R.fail(400, "该手机号已注册，请直接登录");

        var keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            var ps = con.prepareStatement(
                    "INSERT INTO t_user (phone, nickname, created_at, updated_at) VALUES (?, ?, now(), now())",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, phone);
            ps.setString(2, "用户" + phone.substring(7));
            return ps;
        }, keyHolder);
        long userId = keyHolder.getKey().longValue();

        StpUtil.login(userId);
        return R.ok(Map.of("token", StpUtil.getTokenValue(), "userId", userId));
    }

    @PostMapping("/phone-login")
    public R<Map<String, Object>> phoneLogin(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String smsCode = body.get("smsCode");
        if (phone == null || phone.isEmpty()) return R.fail(400, "手机号不能为空");

        Long userId = jdbcTemplate.query(
                "SELECT id FROM t_user WHERE phone = ? AND deleted = false",
                rs -> rs.next() ? rs.getLong("id") : null, phone);

        if (userId == null) return R.fail(404, "该手机号未注册，请先注册");

        StpUtil.login(userId);
        return R.ok(Map.of("token", StpUtil.getTokenValue(), "userId", userId));
    }

    @GetMapping("/me")
    public R<Map<String, Object>> me() {
        long userId = StpUtil.getLoginIdAsLong();
        String nickname = jdbcTemplate.query(
                "SELECT nickname FROM t_user WHERE id = ? AND deleted = false",
                rs -> rs.next() ? rs.getString("nickname") : null, userId);
        return R.ok(Map.of("userId", userId, "nickname", nickname != null ? nickname : "",
                "isLogin", StpUtil.isLogin()));
    }

    @GetMapping("/status")
    public R<Map<String, Boolean>> status() {
        return R.ok(Map.of("isLogin", StpUtil.isLogin()));
    }

    @PostMapping("/logout")
    public R<?> logout() {
        StpUtil.logout();
        return R.ok();
    }
}
