package com.oj.problem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * å­ä»»åŠ¡é€»è¾‘è¡¨(OIèµ›åˆ¶æ ¸å¿ƒ)
 * </p>
 *
 * @author DrLan
 * @since 2026-02-28
 */
@Getter
@Setter
@TableName("biz_subtask")
@ApiModel(value = "Subtask对象", description = "å­ä»»åŠ¡é€»è¾‘è¡¨(OIèµ›åˆ¶æ ¸å¿ƒ)")
public class Subtask implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("å­ä»»åŠ¡ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("å…³è”çš„é¢˜ç›®ID")
    @TableField("problem_id")
    private Long problemId;

    @ApiModelProperty("è¯¥å­ä»»åŠ¡åœ¨é¢˜ç›®ä¸­å çš„åˆ†å€¼")
    @TableField("score_weight")
    private Integer scoreWeight;

    @ApiModelProperty("ä¾èµ–çš„å‰ç½®å­ä»»åŠ¡IDï¼ˆè‹¥å¤±è´¥åˆ™è·³è¿‡ï¼‰")
    @TableField("dependency_id")
    private Long dependencyId;
}
