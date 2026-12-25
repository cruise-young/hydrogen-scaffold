package com.hydrogen.core.infrastructure.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public abstract class BaseEntity {

    /** 主键ID。 */
    @TableId(type = IdType.INPUT)
    private String id;

    /** 删除标记：0-未删除，1-已删除。 */
    @TableLogic(value = "0", delval = "1")
    private Integer deleteFlag;

    /** 创建时间。 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 创建人ID。 */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /** 更新时间。 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 更新人ID。 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;
}
