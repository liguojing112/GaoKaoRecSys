import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { VolunteerRecommendVo, AdmissionTrendVo, VolunteerRecommendBo } from '@/api/gaokao/analytics/types';

interface R<T> {
  code: number;
  msg: string;
  data: T;
}

export const getAdmissionTrend = (
  universityCode: string,
  majorGroupCode?: string,
  category: string
): AxiosPromise<R<AdmissionTrendVo[]>> => {
  const params: any = { universityCode, category };
  if (majorGroupCode) {
    params.majorGroupCode = majorGroupCode;
  }
  return request({
    url: '/gaokao/analytics/trend',
    method: 'get',
    params
  });
};

export const getVolunteerRecommend = (data: VolunteerRecommendBo): AxiosPromise<R<Record<string, VolunteerRecommendVo[]>>> => {
  return request({
    url: '/gaokao/analytics/recommend',
    method: 'post',
    data
  });
};

export const getUniversityRanking = (
  category: string,
  year: number,
  limit?: number
): AxiosPromise<R<Record<string, any>[]>> => {
  const params: any = { category, year };
  if (limit) {
    params.limit = limit;
  }
  return request({
    url: '/gaokao/analytics/ranking',
    method: 'get',
    params
  });
};

export const getMajorHotspot = (
  category: string,
  year: number
): AxiosPromise<R<Record<string, any>[]>> => {
  return request({
    url: '/gaokao/analytics/hotspot',
    method: 'get',
    params: { category, year }
  });
};

export const getScoreDistribution = (
  year: number,
  category: string
): AxiosPromise<R<Record<string, any>[]>> => {
  return request({
    url: '/gaokao/analytics/distribution',
    method: 'get',
    params: { year, category }
  });
};

export const getScoreRank = (
  year: number,
  category: string,
  score: number
): AxiosPromise<R<Record<string, any>>> => {
  return request({
    url: '/gaokao/analytics/scorerank',
    method: 'get',
    params: { year, category, score }
  });
};
