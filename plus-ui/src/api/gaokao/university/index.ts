import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { UniversityInfoVO, UniversityInfoForm, UniversityInfoQuery } from '@/api/gaokao/university/types';

/**
 * 查询高校信息列表
 * @param query
 * @returns {*}
 */
export const listUniversity = (query?: UniversityInfoQuery): AxiosPromise<UniversityInfoVO[]> => {
  return request({
    url: '/gaokao/university/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询高校信息详细
 * @param id
 */
export const getUniversity = (id: string | number): AxiosPromise<UniversityInfoVO> => {
  return request({
    url: '/gaokao/university/' + id,
    method: 'get'
  });
};

/**
 * 新增高校信息
 * @param data
 */
export const addUniversity = (data: UniversityInfoForm) => {
  return request({
    url: '/gaokao/university',
    method: 'post',
    data: data
  });
};

/**
 * 修改高校信息
 * @param data
 */
export const updateUniversity = (data: UniversityInfoForm) => {
  return request({
    url: '/gaokao/university',
    method: 'put',
    data: data
  });
};

/**
 * 删除高校信息
 * @param id
 */
export const delUniversity = (id: string | number | Array<string | number>) => {
  return request({
    url: '/gaokao/university/' + id,
    method: 'delete'
  });
};
