package org.dromara.gaokao.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.gaokao.domain.GaokaoUserPreference;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = GaokaoUserPreference.class)
public class GaokaoUserPreferenceVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "主键")
    private Long id;

    @ExcelProperty(value = "用户ID")
    private Long userId;

    @ExcelProperty(value = "科类")
    private String category;

    @ExcelProperty(value = "分数")
    private Integer score;

    @ExcelProperty(value = "偏好省份")
    private String preferProvince;

    @ExcelProperty(value = "偏好高校")
    private String preferUniversity;

    @ExcelProperty(value = "偏好专业")
    private String preferMajor;

    @ExcelProperty(value = "偏好985")
    private Boolean prefer985;

    @ExcelProperty(value = "偏好211")
    private Boolean prefer211;

    @ExcelProperty(value = "偏好双一流")
    private Boolean preferDoubleFirstClass;

    @ExcelProperty(value = "备注")
    private String remark;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "更新时间")
    private Date updateTime;
}
