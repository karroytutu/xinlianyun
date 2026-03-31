/**
 * 环境配置
 * 区分开发（dev）和生产（prod）环境
 */

/** 当前运行环境 */
const ENV = __wxConfig.envVersion || 'develop';

/** API 基础地址配置 */
const API_BASE_URL_MAP: Record<string, string> = {
  /** 开发版 — 对应开发环境网关 9001 端口 */
  develop: 'http://localhost:9001/app',
  /** 体验版 — 对应开发环境网关 9001 端口（可改为测试域名） */
  trial: 'http://localhost:9001/app',
  /** 正式版 — 对应生产环境网关 8001 端口 */
  release: 'https://erp.example.com/api/app',
};

export const config = {
  /** 当前环境 */
  env: ENV,

  /** API 基础地址 */
  apiBaseUrl: API_BASE_URL_MAP[ENV] || API_BASE_URL_MAP['develop'],

  /** 请求超时时间（毫秒） */
  requestTimeout: 30000,

  /** Token 存储 Key */
  tokenKey: 'erp_token',
  refreshTokenKey: 'erp_refresh_token',
  customerInfoKey: 'erp_customer_info',
  cartDataKey: 'erp_cart_data',
  cartUpdateTimeKey: 'erp_cart_update_time',
  searchHistoryKey: 'erp_search_history',

  /** 每页默认条数 */
  defaultPageSize: 10,

  /** 购物车单品最大数量 */
  maxCartItemQty: 9999,

  /** 搜索历史最大保存条数 */
  maxSearchHistory: 20,
};

export default config;
