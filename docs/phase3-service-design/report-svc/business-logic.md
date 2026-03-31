# report-svc 业务逻辑设计

> **文档版本**：V1.0
> **编制日期**：2026-03-31
> **适用范围**：快消品供应链ERP系统报表服务

---

## 1. 业务概述

report-svc 作为ERP系统的**数据聚合服务**，承担以下职责：

- **数据聚合**：从各业务服务聚合数据，生成多维度统计报表
- **报表生成**：支持实时查询和定时预计算两种模式
- **缓存管理**：二级缓存架构，优化查询性能
- **决策支持**：为管理层提供经营分析数据支撑

### 1.1 服务定位

```
┌─────────────────────────────────────────────────────────────────┐
│                      服务架构层次图                              │
│                                                                 │
│   ┌─────────────────────────────────────────────────────────┐   │
│   │                     report-svc                           │   │
│   │                   (数据聚合层)                            │   │
│   │                                                         │   │
│   │  职责：聚合各服务数据，生成统计报表，提供决策支持         │   │
│   └────────────────────────┬────────────────────────────────┘   │
│                            │                                    │
│   ┌────────────────────────┼────────────────────────────────┐   │
│   │                        │                                │   │
│   │   ┌──────────┐  ┌──────┴──────┐  ┌──────────┐         │   │
│   │   │order-svc │  │   wms-svc   │  │finance-svc│         │   │
│   │   │ 订单服务  │  │  仓储服务   │  │ 财务服务  │         │   │
│   │   └──────────┘  └─────────────┘  └──────────┘         │   │
│   │                                                         │   │
│   │   ┌──────────┐  ┌──────────┐  ┌──────────┐             │   │
│   │   │ crm-svc  │  │basics-svc │  │marketing-│             │   │
│   │   │ 客户服务  │  │ 基础服务  │  │   svc    │             │   │
│   │   └──────────┘  └──────────┘  └──────────┘             │   │
│   │                     业务服务层                           │   │
│   └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

### 1.2 核心原则

| 原则 | 说明 |
|------|------|
| 数据只读 | 报表服务不产生业务数据，只读取和聚合 |
| 最终一致性 | 接受分钟级数据延迟，换取查询性能 |
| 缓存优先 | 优先使用缓存数据，减少实时查询压力 |
| 按需聚合 | 根据报表类型选择合适的聚合策略 |

---

## 2. 核心业务流程

### 2.1 报表数据查询流程

```mermaid
flowchart TD
    A[用户请求报表数据] --> B[解析请求参数]
    B --> C{检查缓存策略}
    
    C -->|实时查询| D[调用各服务接口]
    C -->|定时预计算| E{检查Redis缓存}
    C -->|手动刷新| F[触发缓存刷新]
    
    E -->|缓存命中| G[返回缓存数据]
    E -->|缓存未命中| H{检查DB缓存表}
    
    H -->|缓存命中| I[写入Redis缓存]
    I --> G
    H -->|缓存未命中| J[调用各服务接口]
    
    D --> K[聚合数据]
    J --> K
    F --> K
    
    K --> L[计算统计指标]
    L --> M{是否需要缓存}
    
    M -->|是| N[写入缓存表]
    N --> O[写入Redis缓存]
    M -->|否| P[直接返回]
    
    O --> P
    G --> P
```

**业务规则**：

1. **缓存策略判断**：
   - 根据报表模板的 `cache_strategy` 字段决定查询策略
   - `REALTIME`：每次实时查询
   - `SCHEDULED`：优先使用缓存
   - `MANUAL`：手动触发刷新

2. **缓存键生成**：
   - 格式：`{template_code}:{param_hash}`
   - 示例：`SALES_DAILY:20260331`

---

### 2.2 数据聚合流程

```mermaid
flowchart TD
    A[开始数据聚合] --> B[获取报表模板]
    B --> C[解析数据源配置]
    C --> D[并行调用服务接口]
    
    D --> E1[调用 order-svc]
    D --> E2[调用 wms-svc]
    D --> E3[调用 finance-svc]
    D --> E4[调用 crm-svc]
    D --> E5[调用 basics-svc]
    
    E1 --> F{聚合方式}
    E2 --> F
    E3 --> F
    E4 --> F
    E5 --> F
    
    F -->|单源| G[直接使用数据]
    F -->|合并| H[按维度合并数据]
    F -->|关联| I[关联多源数据]
    
    G --> J[计算统计指标]
    H --> J
    I --> J
    
    J --> K[生成报表数据]
    K --> L[写入缓存]
    L --> M[返回结果]
```

**聚合策略说明**：

| 聚合方式 | 说明 | 适用场景 |
|----------|------|----------|
| single | 单一数据源 | 简单统计报表 |
| merge | 按维度合并 | 多服务同维度数据 |
| join | 关联查询 | 需要关联多源数据 |

---

### 2.3 缓存刷新流程

```mermaid
flowchart TD
    A[触发缓存刷新] --> B{触发方式}
    
    B -->|定时任务| C[扫描待执行任务]
    B -->|手动触发| D[获取模板信息]
    B -->|事件驱动| E[解析事件消息]
    
    C --> F[获取任务列表]
    F --> G[遍历执行任务]
    G --> D
    
    D --> H[调用数据聚合]
    E --> H
    
    H --> I[获取新数据]
    I --> J[计算对比差异]
    J --> K{数据是否变化}
    
    K -->|是| L[更新DB缓存表]
    K -->|否| M[跳过更新]
    
    L --> N[更新Redis缓存]
    M --> N
    
    N --> O[记录执行日志]
    O --> P[更新任务状态]
```

**代码示例**：

```java
@Service
public class ReportCacheServiceImpl implements IReportCacheService {

    @Autowired
    private ReportTemplateMapper templateMapper;
    
    @Autowired
    private ReportDataCacheMapper cacheMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private List<DataSourceClient> dataSourceClients;

    @Async
    @Override
    public void refreshCache(Long templateId, String cacheKey) {
        // 1. 获取模板信息
        ReportTemplateEntity template = templateMapper.selectById(templateId);
        if (template == null || template.getIsActive() != 1) {
            log.warn("模板不存在或已禁用: {}", templateId);
            return;
        }
        
        // 2. 解析数据源配置
        DataSourceConfig config = JSON.parseObject(
            template.getDataSource(), DataSourceConfig.class);
        
        // 3. 并行调用服务接口
        List<CompletableFuture<DataSourceResult>> futures = new ArrayList<>();
        for (DataSourceConfig.Service service : config.getServices()) {
            CompletableFuture<DataSourceResult> future = CompletableFuture.supplyAsync(() -> {
                DataSourceClient client = getClient(service.getName());
                return client.fetchData(service.getEndpoint(), buildParams(cacheKey));
            });
            futures.add(future);
        }
        
        // 4. 等待所有结果
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        
        // 5. 聚合数据
        List<DataSourceResult> results = futures.stream()
            .map(CompletableFuture::join)
            .collect(Collectors.toList());
        
        Object aggregatedData = aggregateData(results, config.getAggregation());
        
        // 6. 写入缓存表
        ReportDataCacheEntity cache = new ReportDataCacheEntity();
        cache.setTemplateId(templateId);
        cache.setCacheKey(cacheKey);
        cache.setCacheData(aggregatedData);
        cache.setCacheTime(LocalDateTime.now());
        cache.setExpireTime(LocalDateTime.now().plusMinutes(template.getCacheExpireMinutes()));
        cache.setIsValid(1);
        
        cacheMapper.insertOrUpdate(cache);
        
        // 7. 写入Redis
        String redisKey = buildRedisKey(template.getTemplateCode(), cacheKey);
        redisTemplate.opsForValue().set(redisKey, aggregatedData, 
            template.getCacheExpireMinutes(), TimeUnit.MINUTES);
        
        log.info("缓存刷新成功: template={}, key={}", template.getTemplateCode(), cacheKey);
    }
}
```

---

### 2.4 运营Dashboard聚合流程

```mermaid
flowchart TD
    A[Dashboard请求] --> B[并行获取数据]
    
    B --> C1[获取销售数据]
    B --> C2[获取库存数据]
    B --> C3[获取财务数据]
    B --> C4[获取配送数据]
    
    C1 --> D1[调用 order-svc]
    D1 --> E1[今日销售额/订单数]
    
    C2 --> D2[调用 wms-svc]
    D2 --> E2[库存总额/预警数]
    
    C3 --> D3[调用 finance-svc]
    D3 --> E3[应收应付统计]
    
    C4 --> D4[调用 wms-svc]
    D4 --> E4[待配送/配送中订单]
    
    E1 --> F[组装Dashboard数据]
    E2 --> F
    E3 --> F
    E4 --> F
    
    F --> G[计算趋势数据]
    G --> H[返回完整Dashboard]
```

**Dashboard聚合代码示例**：

```java
@Service
public class DashboardServiceImpl implements IDashboardService {

    @Autowired
    private OrderInternalClient orderClient;
    
    @Autowired
    private WmsInternalClient wmsClient;
    
    @Autowired
    private FinanceInternalClient financeClient;
    
    @Override
    public DashboardDTO getDashboard(LocalDate date) {
        // 并行获取各维度数据
        CompletableFuture<SalesMetricsDTO> salesFuture = CompletableFuture.supplyAsync(() -> 
            getSalesMetrics(date));
        CompletableFuture<InventoryMetricsDTO> inventoryFuture = CompletableFuture.supplyAsync(() -> 
            getInventoryMetrics());
        CompletableFuture<FinanceMetricsDTO> financeFuture = CompletableFuture.supplyAsync(() -> 
            getFinanceMetrics());
        CompletableFuture<DeliveryMetricsDTO> deliveryFuture = CompletableFuture.supplyAsync(() -> 
            getDeliveryMetrics(date));
        
        // 等待所有结果
        CompletableFuture.allOf(salesFuture, inventoryFuture, financeFuture, deliveryFuture).join();
        
        // 组装Dashboard数据
        DashboardDTO dashboard = new DashboardDTO();
        dashboard.setReportDate(date);
        dashboard.setSales(salesFuture.join());
        dashboard.setInventory(inventoryFuture.join());
        dashboard.setFinance(financeFuture.join());
        dashboard.setDelivery(deliveryFuture.join());
        dashboard.setGeneratedAt(LocalDateTime.now());
        
        // 获取趋势数据
        dashboard.setTrends(getTrends(date));
        
        return dashboard;
    }
    
    private SalesMetricsDTO getSalesMetrics(LocalDate date) {
        try {
            Result<SalesStatisticsDTO> result = orderClient.getDailyStatistics(date);
            if (result.isSuccess()) {
                SalesStatisticsDTO stats = result.getData();
                SalesMetricsDTO metrics = new SalesMetricsDTO();
                metrics.setTodayAmount(stats.getTotalAmount());
                metrics.setTodayOrders(stats.getOrderCount());
                metrics.setMonthAmount(stats.getMonthAmount());
                metrics.setMonthGrowth(stats.getMonthGrowth());
                metrics.setTargetCompletion(stats.getTargetCompletion());
                return metrics;
            }
        } catch (Exception e) {
            log.error("获取销售指标失败", e);
        }
        return new SalesMetricsDTO(); // 返回空对象，不影响其他指标
    }
}
```

---

## 3. 数据聚合策略

### 3.1 聚合策略分类

| 策略类型 | 说明 | 数据来源 | 延迟 | 适用场景 |
|----------|------|----------|------|----------|
| 实时聚合 | 每次请求实时查询 | 各服务接口 | 低 | 实时性要求高 |
| 缓存聚合 | 使用预计算缓存 | DB缓存表 | 高 | 复杂统计报表 |
| 混合聚合 | 缓存+实时补充 | 混合 | 中 | Dashboard类 |

### 3.2 各报表类型聚合策略

| 报表类型 | 聚合策略 | 数据来源 | 缓存TTL | 刷新周期 |
|----------|----------|----------|---------|----------|
| 销售日报 | 缓存聚合 | order-svc | 60分钟 | 每日6:00 |
| 销售月报 | 缓存聚合 | order-svc | 120分钟 | 每月1日6:00 |
| 销售排行 | 实时聚合 | order-svc | 无 | 无 |
| 库存统计 | 缓存聚合 | wms-svc | 30分钟 | 每30分钟 |
| 库存预警 | 实时聚合 | wms-svc | 无 | 无 |
| 库存周转 | 缓存聚合 | wms-svc | 1天 | 每日5:00 |
| 财务收支 | 缓存聚合 | finance-svc | 60分钟 | 每日6:00 |
| 账龄分析 | 实时聚合 | finance-svc | 无 | 无 |
| Dashboard | 混合聚合 | 多服务 | 5分钟 | 每5分钟 |

### 3.3 数据源服务映射

```
报表类型          数据来源服务
─────────────────────────────────────────
销售报表     →    order-svc
库存报表     →    wms-svc
财务报表     →    finance-svc
运营报表     →    order-svc + wms-svc + finance-svc
采购报表     →    order-svc
客户分析     →    crm-svc + order-svc
供应商分析   →    basics-svc + order-svc
车辆配送     →    wms-svc
```

---

## 4. 缓存策略

### 4.1 二级缓存架构

```
┌─────────────────────────────────────────────────────────────────┐
│                        二级缓存架构                              │
│                                                                 │
│   ┌─────────────────────────────────────────────────────────┐   │
│   │                      请求入口                            │   │
│   └────────────────────────┬────────────────────────────────┘   │
│                            │                                    │
│                            ▼                                    │
│   ┌─────────────────────────────────────────────────────────┐   │
│   │                     L1: Redis 缓存                       │   │
│   │                                                         │   │
│   │  TTL: 5分钟 - 2小时                                      │   │
│   │  特点: 高性能，支持过期                                  │   │
│   │  Key: erp:{env}:report:{template}:{key}                 │   │
│   └────────────────────────┬────────────────────────────────┘   │
│                            │ Miss                               │
│                            ▼                                    │
│   ┌─────────────────────────────────────────────────────────┐   │
│   │                     L2: DB 缓存表                        │   │
│   │                                                         │   │
│   │  表: rpt_data_cache                                     │   │
│   │  特点: 持久化，支持历史查询                              │   │
│   │  刷新: 定时任务 / 手动触发                               │   │
│   └────────────────────────┬────────────────────────────────┘   │
│                            │ Miss                               │
│                            ▼                                    │
│   ┌─────────────────────────────────────────────────────────┐   │
│   │                     实时查询                             │   │
│   │                                                         │   │
│   │  调用各业务服务接口，实时聚合数据                         │   │
│   │  结果写入L2和L1缓存                                      │   │
│   └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

### 4.2 Redis Key 规范

| Key格式 | 数据类型 | TTL | 说明 |
|---------|----------|-----|------|
| `erp:{env}:report:sales_daily:{date}` | String(JSON) | 60分钟 | 销售日报 |
| `erp:{env}:report:sales_monthly:{month}` | String(JSON) | 120分钟 | 销售月报 |
| `erp:{env}:report:inventory_stat:{warehouse}` | String(JSON) | 30分钟 | 库存统计 |
| `erp:{env}:report:operation_dashboard:latest` | String(JSON) | 5分钟 | Dashboard |
| `erp:{env}:report:inventory_alert:{warehouse}` | String(JSON) | 5分钟 | 库存预警 |

### 4.3 缓存更新策略

**Cache-Aside Pattern + 定时刷新**：

1. **读操作**：
   - 先查Redis缓存
   - 缓存命中则直接返回
   - 缓存未命中则查DB缓存表
   - DB缓存命中则写入Redis并返回
   - DB缓存未命中则实时查询并写入缓存

2. **定时刷新**：
   - 根据报表模板的 `schedule_cron` 定时刷新
   - 刷新完成后更新缓存表和Redis

3. **手动刷新**：
   - 用户触发手动刷新
   - 异步执行刷新任务
   - 返回任务ID供查询状态

**缓存操作代码示例**：

```java
@Service
public class ReportQueryServiceImpl implements IReportQueryService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private ReportDataCacheMapper cacheMapper;
    
    @Autowired
    private ReportTemplateMapper templateMapper;

    @Override
    public Object queryReport(String templateCode, Map<String, Object> params) {
        // 1. 获取模板信息
        ReportTemplateEntity template = templateMapper.selectByCode(templateCode);
        if (template == null) {
            throw new BusinessException(800101, "报表模板不存在");
        }
        
        String cacheKey = buildCacheKey(params);
        String redisKey = buildRedisKey(templateCode, cacheKey);
        
        // 2. 实时查询模式
        if ("REALTIME".equals(template.getCacheStrategy())) {
            return fetchAndAggregate(template, params);
        }
        
        // 3. 查询Redis缓存
        Object cached = redisTemplate.opsForValue().get(redisKey);
        if (cached != null) {
            return cached;
        }
        
        // 4. 查询DB缓存表
        ReportDataCacheEntity dbCache = cacheMapper.selectByTemplateAndKey(
            template.getId(), cacheKey);
        
        if (dbCache != null && dbCache.getIsValid() == 1 
            && dbCache.getExpireTime().isAfter(LocalDateTime.now())) {
            // 写入Redis
            redisTemplate.opsForValue().set(redisKey, dbCache.getCacheData(),
                template.getCacheExpireMinutes(), TimeUnit.MINUTES);
            return dbCache.getCacheData();
        }
        
        // 5. 实时查询并写入缓存
        Object data = fetchAndAggregate(template, params);
        
        // 写入缓存表
        saveCache(template.getId(), cacheKey, data, template.getCacheExpireMinutes());
        
        // 写入Redis
        redisTemplate.opsForValue().set(redisKey, data,
            template.getCacheExpireMinutes(), TimeUnit.MINUTES);
        
        return data;
    }
}
```

---

## 5. 定时任务设计

### 5.1 任务类型

| 任务类型 | 说明 | 执行方式 |
|----------|------|----------|
| 全量刷新 | 删除旧数据，重新计算 | 适合数据变化大的报表 |
| 增量更新 | 基于上次数据增量更新 | 适合数据增量变化的报表 |
| 历史归档 | 将过期数据归档 | 适合历史数据管理 |

### 5.2 任务配置

| 任务名称 | 报表类型 | Cron表达式 | 说明 |
|----------|----------|------------|------|
| sales_daily_refresh | 销售日报 | 0 6 * * * | 每日6点刷新 |
| sales_monthly_refresh | 销售月报 | 0 6 1 * * | 每月1日6点刷新 |
| inventory_stat_refresh | 库存统计 | 0 */30 * * * ? | 每30分钟刷新 |
| dashboard_refresh | Dashboard | 0 */5 * * * ? | 每5分钟刷新 |
| cache_cleanup | 缓存清理 | 0 2 * * * | 每日2点清理过期缓存 |
| history_archive | 历史归档 | 0 3 1 * * | 每月1日3点归档 |

### 5.3 任务执行流程

```java
@Component
@Slf4j
public class ReportRefreshJob {

    @Autowired
    private ReportTaskMapper taskMapper;
    
    @Autowired
    private IReportCacheService cacheService;

    @XxlJob("reportCacheRefreshJob")
    public void refreshReportCache() {
        // 1. 查询待执行任务
        List<ReportTaskEntity> tasks = taskMapper.selectPendingTasks(LocalDateTime.now());
        
        for (ReportTaskEntity task : tasks) {
            try {
                // 2. 更新任务状态为执行中
                task.setExecuteStatus("RUNNING");
                task.setLastExecuteTime(LocalDateTime.now());
                taskMapper.updateById(task);
                
                long startTime = System.currentTimeMillis();
                
                // 3. 执行缓存刷新
                cacheService.refreshCache(task.getTemplateId(), buildCacheKey(task));
                
                // 4. 更新任务状态为成功
                long duration = System.currentTimeMillis() - startTime;
                task.setExecuteStatus("SUCCESS");
                task.setLastExecuteDuration((int) duration);
                task.setSuccessCount(task.getSuccessCount() + 1);
                task.setNextExecuteTime(calculateNextTime(task.getScheduleCron()));
                
            } catch (Exception e) {
                // 5. 更新任务状态为失败
                log.error("报表刷新失败: taskId={}", task.getId(), e);
                task.setExecuteStatus("FAILED");
                task.setFailCount(task.getFailCount() + 1);
                task.setErrorMessage(e.getMessage());
            } finally {
                task.setExecuteCount(task.getExecuteCount() + 1);
                taskMapper.updateById(task);
            }
        }
    }
}
```

---

## 6. 跨服务调用

### 6.1 调用其他服务

| 服务 | 接口 | 用途 | 调用时机 |
|------|------|------|----------|
| order-svc | `GET /order/internal/v1/sales-orders/statistics` | 销售统计数据 | 销售报表 |
| order-svc | `GET /order/internal/v1/purchase-orders/statistics` | 采购统计数据 | 采购报表 |
| wms-svc | `GET /wms/internal/v1/inventory/statistics` | 库存统计数据 | 库存报表 |
| wms-svc | `GET /wms/internal/v1/inventory/alerts` | 库存预警数据 | 库存预警报表 |
| wms-svc | `GET /wms/internal/v1/delivery/statistics` | 配送统计数据 | 配送报表 |
| finance-svc | `GET /finance/internal/v1/receivables/statistics` | 应收统计 | 财务报表 |
| finance-svc | `GET /finance/internal/v1/payables/statistics` | 应付统计 | 财务报表 |
| crm-svc | `GET /crm/internal/v1/customers/statistics` | 客户统计数据 | 客户分析 |
| basics-svc | `GET /basics/internal/v1/suppliers/statistics` | 供应商统计 | 供应商分析 |

### 6.2 Feign Client 定义

```java
// Order服务内部客户端
@FeignClient(name = "order-svc", contextId = "reportOrderClient")
public interface ReportOrderClient {

    @GetMapping("/order/internal/v1/sales-orders/statistics")
    Result<SalesStatisticsDTO> getSalesStatistics(
        @RequestParam("startDate") String startDate,
        @RequestParam("endDate") String endDate,
        @RequestParam(value = "warehouseId", required = false) Long warehouseId
    );
    
    @GetMapping("/order/internal/v1/purchase-orders/statistics")
    Result<PurchaseStatisticsDTO> getPurchaseStatistics(
        @RequestParam("startDate") String startDate,
        @RequestParam("endDate") String endDate
    );
}

// WMS服务内部客户端
@FeignClient(name = "wms-svc", contextId = "reportWmsClient")
public interface ReportWmsClient {

    @GetMapping("/wms/internal/v1/inventory/statistics")
    Result<InventoryStatisticsDTO> getInventoryStatistics(
        @RequestParam(value = "warehouseId", required = false) Long warehouseId
    );
    
    @GetMapping("/wms/internal/v1/inventory/alerts")
    Result<List<InventoryAlertDTO>> getInventoryAlerts(
        @RequestParam(value = "warehouseId", required = false) Long warehouseId
    );
    
    @GetMapping("/wms/internal/v1/delivery/statistics")
    Result<DeliveryStatisticsDTO> getDeliveryStatistics(
        @RequestParam("startDate") String startDate,
        @RequestParam("endDate") String endDate
    );
}

// Finance服务内部客户端
@FeignClient(name = "finance-svc", contextId = "reportFinanceClient")
public interface ReportFinanceClient {

    @GetMapping("/finance/internal/v1/receivables/statistics")
    Result<ReceivableStatisticsDTO> getReceivableStatistics(
        @RequestParam(value = "asOfDate", required = false) String asOfDate
    );
    
    @GetMapping("/finance/internal/v1/payables/statistics")
    Result<PayableStatisticsDTO> getPayableStatistics(
        @RequestParam(value = "asOfDate", required = false) String asOfDate
    );
    
    @GetMapping("/finance/internal/v1/cashflow")
    Result<CashflowDTO> getCashflow(
        @RequestParam("startDate") String startDate,
        @RequestParam("endDate") String endDate
    );
}
```

### 6.3 服务降级处理

```java
@Component
public class ReportOrderClientFallback implements ReportOrderClient {

    @Override
    public Result<SalesStatisticsDTO> getSalesStatistics(String startDate, String endDate, Long warehouseId) {
        log.warn("order-svc 服务不可用，返回空数据");
        return Result.success(new SalesStatisticsDTO());
    }
    
    @Override
    public Result<PurchaseStatisticsDTO> getPurchaseStatistics(String startDate, String endDate) {
        log.warn("order-svc 服务不可用，返回空数据");
        return Result.success(new PurchaseStatisticsDTO());
    }
}
```

---

## 7. 计算公式

### 7.1 销售指标计算

```
销售额 = Σ 订单金额
订单数 = COUNT(订单)
客单价 = 销售额 / 订单数
同比增长率 = (本期销售额 - 去年同期销售额) / 去年同期销售额 × 100%
环比增长率 = (本期销售额 - 上期销售额) / 上期销售额 × 100%
目标完成率 = 实际销售额 / 目标销售额 × 100%
```

### 7.2 库存指标计算

```
库存周转率 = 销售成本 / 平均库存金额
库存周转天数 = 365 / 库存周转率
库存预警率 = 预警SKU数 / 总SKU数 × 100%
呆滞库存率 = 呆滞库存金额 / 总库存金额 × 100%
```

### 7.3 财务指标计算

```
应收账款周转率 = 销售收入 / 平均应收账款
应收账款周转天数 = 365 / 应收账款周转率
应付账款周转率 = 采购成本 / 平均应付账款
现金流量 = 现金流入 - 现金流出
```

### 7.4 运营指标计算

```
订单完成率 = 已完成订单数 / 总订单数 × 100%
准时交付率 = 准时送达订单数 / 总配送订单数 × 100%
平均配送时长 = Σ 配送时长 / 配送订单数
库存准确率 = 盘点准确SKU数 / 总盘点SKU数 × 100%
```

---

## 8. 异常处理

### 8.1 业务异常定义

```java
public enum ReportErrorCode {

    // 报表模板相关 800101-800106
    TEMPLATE_NOT_FOUND(800101, "报表模板不存在"),
    TEMPLATE_CODE_EXISTS(800102, "报表模板编码已存在"),
    INVALID_QUERY_PARAMS(800103, "报表查询参数无效"),
    CACHE_NOT_FOUND(800104, "报表数据缓存不存在"),
    TASK_EXECUTE_FAILED(800105, "报表任务执行失败"),
    SERVICE_UNAVAILABLE(800106, "数据源服务不可用"),
    
    // 库存报表相关 800201-800203
    INVENTORY_QUERY_FAILED(800201, "库存报表查询失败"),
    INVENTORY_ALERT_FAILED(800202, "库存预警数据获取失败"),
    INVENTORY_TURNOVER_FAILED(800203, "库存周转数据计算失败"),
    
    // 财务报表相关 800301-800303
    FINANCE_QUERY_FAILED(800301, "财务报表查询失败"),
    RECEIVABLE_AGING_FAILED(800302, "应收账龄数据获取失败"),
    PAYABLE_AGING_FAILED(800303, "应付账龄数据获取失败"),
    
    // 运营报表相关 800401-800402
    OPERATION_AGGREGATION_FAILED(800401, "运营数据聚合失败"),
    DASHBOARD_QUERY_FAILED(800402, "Dashboard数据获取失败"),
    
    // 数据聚合相关 800501-800502
    AGGREGATION_TIMEOUT(800501, "数据聚合超时"),
    CACHE_REFRESH_FAILED(800502, "缓存刷新失败");

    private final int code;
    private final String message;
}
```

### 8.2 全局异常处理

```java
@RestControllerAdvice
public class ReportExceptionHandler {

    @ExceptionHandler(ReportException.class)
    public Result<Void> handleReportException(ReportException e) {
        log.error("报表业务异常: code={}, message={}", e.getCode(), e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }
    
    @ExceptionHandler(FeignException.class)
    public Result<Void> handleFeignException(FeignException e) {
        log.error("服务调用异常: status={}, message={}", e.status(), e.getMessage());
        return Result.fail(800106, "数据源服务不可用，请稍后重试");
    }
    
    @ExceptionHandler(TimeoutException.class)
    public Result<Void> handleTimeoutException(TimeoutException e) {
        log.error("请求超时", e);
        return Result.fail(800501, "数据聚合超时，请稍后重试");
    }
}
```

### 8.3 服务降级策略

| 场景 | 降级策略 | 说明 |
|------|----------|------|
| 单服务不可用 | 跳过该维度 | Dashboard类报表跳过不可用维度 |
| 多服务不可用 | 返回缓存 | 返回最近的缓存数据 |
| 所有服务不可用 | 返回空数据 | 返回空数据结构，提示用户稍后重试 |
| 聚合超时 | 返回部分数据 | 返回已获取的数据，标记数据不完整 |

---

## 9. 性能优化

### 9.1 并行查询优化

```java
@Service
public class ParallelQueryService {

    @Autowired
    private List<DataSourceClient> clients;
    
    private static final ExecutorService executor = Executors.newFixedThreadPool(10);

    public Map<String, Object> parallelQuery(List<QueryTask> tasks) {
        Map<String, Object> results = new ConcurrentHashMap<>();
        
        List<CompletableFuture<Void>> futures = tasks.stream()
            .map(task -> CompletableFuture.runAsync(() -> {
                try {
                    Object data = task.getClient().fetchData(task.getEndpoint(), task.getParams());
                    results.put(task.getName(), data);
                } catch (Exception e) {
                    log.error("查询失败: {}", task.getName(), e);
                    results.put(task.getName(), null);
                }
            }, executor))
            .collect(Collectors.toList());
        
        // 设置超时
        try {
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .get(30, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            log.warn("部分查询超时");
        }
        
        return results;
    }
}
```

### 9.2 查询性能指标

| 指标 | 目标值 | 说明 |
|------|--------|------|
| 单表查询 | < 100ms | 使用索引 |
| 聚合查询 | < 500ms | 并行查询 |
| Dashboard | < 2s | 多服务并行 |
| 缓存命中 | < 50ms | Redis查询 |

---

## 10. 监控与告警

### 10.1 监控指标

| 指标名称 | 说明 | 告警阈值 |
|----------|------|----------|
| report_query_duration | 报表查询耗时 | > 5s |
| report_cache_hit_rate | 缓存命中率 | < 80% |
| report_task_fail_count | 任务失败次数 | > 3次 |
| report_service_call_error | 服务调用错误率 | > 5% |

### 10.2 告警规则

```yaml
# Prometheus 告警规则示例
groups:
  - name: report_service
    rules:
      - alert: ReportQuerySlow
        expr: histogram_quantile(0.95, report_query_duration_seconds_bucket) > 5
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "报表查询响应缓慢"
          
      - alert: CacheHitRateLow
        expr: report_cache_hit_rate < 0.8
        for: 10m
        labels:
          severity: warning
        annotations:
          summary: "报表缓存命中率低"
          
      - alert: TaskExecuteFailed
        expr: increase(report_task_fail_count[1h]) > 3
        for: 5m
        labels:
          severity: critical
        annotations:
          summary: "报表任务多次执行失败"
```

---

## 11. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)
- [业务流程总览](../01-business-process-overview.md)
- [数据模型设计](./data-model.md)
- [API接口规范](./api-spec.md)
- [订单服务设计](../order-svc/README.md)
- [财务服务设计](../finance-svc/README.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-31 | Qoder | 初始版本 |
