export interface FeaturedMajorVO {
  /**
   * 主键ID
   */
  id?: string | number;

  /**
   * 院校代码
   */
  universityCode?: string;

  /**
   * 院校名称
   */
  universityName?: string;

  /**
   * 专业代码
   */
  majorCode?: string;

  /**
   * 专业名称
   */
  majorName?: string;

  /**
   * 是否国家特色
   */
  isNationalFeature?: boolean;

  /**
   * 备注
   */
  remark?: string;

  /**
   * 创建时间
   */
  createTime?: string;
}

export interface FeaturedMajorQuery extends PageQuery {
  /**
   * 院校名称
   */
  universityName?: string;

  /**
   * 专业名称
   */
  majorName?: string;

  /**
   * 是否国家特色
   */
  isNationalFeature?: boolean;
}

export interface FeaturedMajorForm {
  /**
   * 主键ID
   */
  id?: string | number;

  /**
   * 院校代码
   */
  universityCode?: string;

  /**
   * 院校名称
   */
  universityName?: string;

  /**
   * 专业代码
   */
  majorCode?: string;

  /**
   * 专业名称
   */
  majorName?: string;

  /**
   * 是否国家特色
   */
  isNationalFeature?: boolean;

  /**
   * 备注
   */
  remark?: string;
}
