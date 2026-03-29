/**
 * API响应类型定义
 * 与后端统一响应格式保持一致
 */

// 统一响应格式（与后端一致）
export interface ApiResponse<T = any> {
  code: number;
  message: string;
  data: T;
  timestamp: string;
}

// 分页响应
export interface PageResult<T = any> {
  records: T[];
  total: number;
  size: number;
  current: number;
  pages: number;
}

// 分页请求参数
export interface PageParams {
  page?: number;
  size?: number;
  sort?: string;
}

// 通用列表响应
export type ListResult<T = any> = T[];
