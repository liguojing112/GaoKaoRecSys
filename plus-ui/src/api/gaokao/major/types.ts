export interface MajorInfoVO {
  /**
   * 主键ID
   */
  id?: string | number;

  /**
   * 专业代码
   */
  majorCode?: string;

  /**
   * 专业名称
   */
  majorName?: string;

  /**
   * 门类
   */
  category?: string;

  /**
   * 专业类
   */
  majorClass?: string;

  /**
   * 学制（年）
   */
  duration?: number;

  /**
   * 授予学位
   */
  degreeType?: string;

  /**
   * 备注
   */
  remark?: string;

  /**
   * 创建时间
   */
  createTime?: string;
}

export interface MajorInfoQuery extends PageQuery {
  /**
   * 专业代码
   */
  majorCode?: string;

  /**
   * 专业名称
   */
  majorName?: string;

  /**
   * 门类
   */
  category?: string;
}

export interface MajorInfoForm {
  /**
   * 主键ID
   */
  id?: string | number;

  /**
   * 专业代码
   */
  majorCode?: string;

  /**
   * 专业名称
   */
  majorName?: string;

  /**
   * 门类
   */
  category?: string;

  /**
   * 专业类
   */
  majorClass?: string;

  /**
   * 学制（年）
   */
  duration?: number;

  /**
   * 授予学位
   */
  degreeType?: string;

  /**
   * 备注
   */
  remark?: string;
}
