package org.dromara.gaokao.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;

/**
 * 高校信息对象 gaokao_university_info
 *
 * @author Lion Li
 * @date 2026-04-04
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("gaokao_university_info")
public class GaokaoUniversityInfo extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 院校代码
     */
    @TableField("university_code")
    private String universityCode;

    /**
     * 院校名称
     */
    @TableField("university_name")
    private String universityName;

    /**
     * 所在省
     */
    @TableField("province")
    private String province;

    /**
     * 所在城市
     */
    @TableField("city")
    private String city;

    /**
     * 办学层次
     */
    @TableField("level")
    private String level;

    /**
     * 办学类型
     */
    @TableField("type")
    private String type;

    /**
     * 是否985
     */
    @TableField("is_985")
    private Boolean is985;

    /**
     * 是否211
     */
    @TableField("is_211")
    private Boolean is211;

    /**
     * 是否双一流
     */
    @TableField("is_double_first_class")
    private Boolean isDoubleFirstClass;

    /**
     * 官网
     */
    @TableField("website")
    private String website;

    /**
     * 地址
     */
    @TableField("address")
    private String address;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
