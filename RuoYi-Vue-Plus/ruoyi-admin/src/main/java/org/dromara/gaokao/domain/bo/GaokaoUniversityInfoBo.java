package org.dromara.gaokao.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.gaokao.domain.GaokaoUniversityInfo;

/**
 * 高校信息业务对象 gaokao_university_info
 *
 * @author Lion Li
 * @date 2026-04-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = GaokaoUniversityInfo.class, reverseConvertGenerate = false)
public class GaokaoUniversityInfoBo extends BaseEntity {

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 院校代码
     */
    @NotBlank(message = "院校代码不能为空", groups = { AddGroup.class, EditGroup.class })
    private String universityCode;

    /**
     * 院校名称
     */
    @NotBlank(message = "院校名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String universityName;

    /**
     * 所在省
     */
    @NotBlank(message = "所在省不能为空", groups = { AddGroup.class, EditGroup.class })
    private String province;

    /**
     * 所在城市
     */
    private String city;

    /**
     * 办学层次
     */
    @NotBlank(message = "办学层次不能为空", groups = { AddGroup.class, EditGroup.class })
    private String level;

    /**
     * 办学类型
     */
    private String type;

    /**
     * 是否985
     */
    private Boolean is985;

    /**
     * 是否211
     */
    private Boolean is211;

    /**
     * 是否双一流
     */
    private Boolean isDoubleFirstClass;

    /**
     * 官网
     */
    private String website;

    /**
     * 地址
     */
    private String address;

    /**
     * 备注
     */
    private String remark;
}
