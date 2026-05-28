package cn.cloudtuku.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@TableName("t_favorite")
public class Favorite {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long itineraryId;

    @TableField(fill = FieldFill.INSERT)
    private OffsetDateTime createdAt;
}
