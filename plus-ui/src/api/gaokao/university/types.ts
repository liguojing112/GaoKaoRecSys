export interface UniversityInfoVO {
  id: string | number;
  universityCode: string;
  universityName: string;
  province: string;
  city: string;
  level: string;
  type: string;
  isDoubleFirstClass: boolean;
  is211: boolean;
  is985: boolean;
  website: string;
  address: string;
  createTime: string;
  updateTime: string;
  remark: string;
}

export interface UniversityInfoForm {
  id: string | number | undefined;
  universityCode: string | undefined;
  universityName: string | undefined;
  province: string | undefined;
  city: string | undefined;
  level: string | undefined;
  type: string | undefined;
  isDoubleFirstClass: boolean | undefined;
  is211: boolean | undefined;
  is985: boolean | undefined;
  website: string | undefined;
  address: string | undefined;
  remark: string | undefined;
}

export interface UniversityInfoQuery {
  pageNum: number;
  pageSize: number;
  universityCode: string | undefined;
  universityName: string | undefined;
  province: string | undefined;
  city: string | undefined;
  level: string | undefined;
  type: string | undefined;
}
