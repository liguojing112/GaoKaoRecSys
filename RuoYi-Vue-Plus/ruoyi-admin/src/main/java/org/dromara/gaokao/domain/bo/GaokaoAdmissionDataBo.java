package org.dromara.gaokao.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.gaokao.domain.GaokaoAdmissionData;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = GaokaoAdmissionData.class, reverseConvertGenerate = false)
public class GaokaoAdmissionDataBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "年份不能为空", groups = {AddGroup.class, EditGroup.class})
    private Integer year;

    @NotBlank(message = "批次不能为空", groups = {AddGroup.class, EditGroup.class})
    private String batch;

    @NotBlank(message = "科类不能为空", groups = {AddGroup.class, EditGroup.class})
    private String category;

    @NotBlank(message = "院校代码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String universityCode;

    @NotBlank(message = "院校名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String universityName;

    private String majorGroupCode;

    private String majorCode;

    private String majorName;

    private Integer planCount;

    private Integer minScore;

    private Integer maxScore;

    private BigDecimal avgScore;

    private Integer minRanking;

    private Integer maxRanking;

    private String remark;
}
