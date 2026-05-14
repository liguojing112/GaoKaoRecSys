import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { ScoreDistributionVO, ScoreDistributionQuery } from './types';

/**
 * 查询一分一段表列表
 */
export function listScore(query: ScoreDistributionQuery): AxiosPromise<ScoreDistributionVO[]> {
  return request({
    url: '/gaokao/score/list',
    method: 'get',
    params: query
  });
}

/**
 * 查询一分一段表详细
 */
export function getScore(id: string | number): AxiosPromise<ScoreDistributionVO> {
  return request({
    url: '/gaokao/score/' + id,
    method: 'get'
  });
}

/**
 * 新增一分一段表
 */
export function addScore(data: ScoreDistributionVO) {
  return request({
    url: '/gaokao/score',
    method: 'post',
    data: data
  });
}

/**
 * 修改一分一段表
 */
export function updateScore(data: ScoreDistributionVO) {
  return request({
    url: '/gaokao/score',
    method: 'put',
    data: data
  });
}

/**
 * 删除一分一段表
 */
export function delScore(id: string | number | Array<string | number>) {
  return request({
    url: '/gaokao/score/' + id,
    method: 'delete'
  });
}
