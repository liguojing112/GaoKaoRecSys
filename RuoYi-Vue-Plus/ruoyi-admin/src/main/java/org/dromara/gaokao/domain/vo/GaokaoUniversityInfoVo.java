package org.dromara.gaokao.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.gaokao.domain.GaokaoUniversityInfo;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 高校信息视图对象 gaokao_university_info
 *
 * @author Lion Li
 * @date 2026-04-04
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = GaokaoUniversityInfo.class)
public class GaokaoUniversityInfoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 院校代码
     */
    @ExcelProperty(value = "院校代码")
    private String universityCode;

    /**
     * 院校名称
     */
    @ExcelProperty(value = "院校名称")
    private String universityName;

    /**
     * 所在省
     */
    @ExcelProperty(value = "所在省")
    private String province;

    /**
     * 所在城市
     */
    @ExcelProperty(value = "所在城市")
    private String city;

    /**
     * 办学层次
     */
    @ExcelProperty(value = "办学层次")
    private String level;

    /**
     * 办学类型
     */
    @ExcelProperty(value = "办学类型")
    private String type;

    /**
     * 是否985
     */
    @ExcelProperty(value = "是否985")
    private Boolean is985;

    /**
     * 是否211
     */
    @ExcelProperty(value = "是否211")
    private Boolean is211;

    /**
     * 是否双一流
     */
    @ExcelProperty(value = "是否双一流")
    private Boolean isDoubleFirstClass;

    /**
     * 官网
     */
    @ExcelProperty(value = "官网")
    private String website;

    /**
     * 地址
     */
    @ExcelProperty(value = "地址")
    private String address;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "更新时间")
    private Date updateTime;
}
