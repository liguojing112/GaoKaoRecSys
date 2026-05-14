package org.dromara.gaokao.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.gaokao.domain.GaokaoScoreDistribution;

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = GaokaoScoreDistribution.class, reverseConvertGenerate = false)
public class GaokaoScoreDistributionBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "年份不能为空", groups = {AddGroup.class, EditGroup.class})
    private Integer year;

    @NotBlank(message = "科类不能为空", groups = {AddGroup.class, EditGroup.class})
    private String category;

    @NotNull(message = "分数不能为空", groups = {AddGroup.class, EditGroup.class})
    private Integer score;

    private Integer bachelorCount;

    private Integer bachelorCumulative;

    private Integer collegeCount;

    private Integer collegeCumulative;
}
