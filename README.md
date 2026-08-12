# Stock Assistant｜股票研究与决策辅助平台

一个可运行的全栈原型：后端用 Java 21 + Spring Boot，前端用 Vue 3 + TypeScript + Vite。系统将行情、基本面、技术面与风险指标转成**可解释、可回测、可审计**的研究信号，而不是直接承诺“必买/必卖”。

> **重要声明**：本项目及其输出仅用于学习、研究与决策辅助，不构成证券投资建议、要约、收益承诺或适当性判断。市场可能造成本金全部损失；真实交易前请结合自身财务状况咨询持牌专业人士。

## 技术栈

- 后端：Java 21、Spring Boot 3、Bean Validation、Actuator、JUnit 5
- 前端：Vue 3、TypeScript、Vite、Pinia、Vue Router、Axios、Apache ECharts
- 数据：PostgreSQL（历史行情、财务快照、信号与审计）、Redis（缓存/限流）
- 推荐演进：Flyway、Spring Security/OIDC、Resilience4j、OpenTelemetry、Prometheus/Grafana、Testcontainers

## 快速启动

要求：JDK 21、Maven 3.9+、Node 20+、pnpm 9+（数据库是后续扩展依赖，当前评分示例无需数据库）。

```bash
# 后端
mvn -pl backend spring-boot:run

# 新终端：前端
cd frontend
pnpm install
pnpm dev
```

打开 `http://localhost:5173`。也可启动基础设施：`docker compose up -d`。测试与构建：

```bash
mvn -pl backend test
cd frontend && pnpm build
```

## 全 A 股每日行情模块

行情页展示当日开盘、最高、最低、最新/收盘价、涨跌幅、成交量、成交额和采集时间，支持代码/名称搜索、分页及手动刷新；交易日 15:05（Asia/Shanghai）自动采集一次并按股票代码与交易日幂等更新。

默认 `MARKET_DATA_PROVIDER=demo`，只生成三条明确标记的演示数据，**不冒充真实行情**。要获得当天真实全市场数据，请向具备沪深北行情授权的供应商购买 Level-1 服务，并实现/适配其契约，然后配置：

```bash
set MARKET_DATA_PROVIDER=licensed-http
set MARKET_DATA_ENDPOINT=https://your-licensed-provider.example/api/a-share/quotes
set MARKET_DATA_API_KEY=your-secret
```

供应商响应需映射为 `MarketQuote` 字段；真实接口通常各不相同，生产接入时应为具体供应商实现独立适配器，并把密钥放入密钥管理服务。这里的“交易记录”指当日累计成交量、成交额和 OHLC 行情，不包含逐笔成交；逐笔数据通常属于 Level-2，数据量和授权成本明显更高。

示例接口：

```bash
curl -X POST http://localhost:8080/api/v1/analysis -H "Content-Type: application/json" -d '{"symbol":"AAPL","momentum":0.4,"quality":0.75,"value":0.55,"risk":0.25}'
```

## 专业的产品与投资研究建议

### 1. 不预测单一价格，构建“证据链”

建议把输出设计成 `WATCH_BUY / HOLD / WATCH_SELL` 研究状态，并展示分项得分、数据时间、模型版本、置信区间与反例。买入候选至少同时满足：趋势/动量未恶化、盈利质量可接受、估值相对自身历史或同业不极端、流动性合格、组合风险预算允许。卖出候选应区分：投资逻辑失效、估值过热、风险止损、组合再平衡，不能只因短期下跌机械卖出。

当前接口的公式只是工程演示，**不可用于实盘**。生产评分建议先做横截面排序与行业中性化，而非宣称绝对价格预测。

### 2. 数据和回测比模型复杂度更重要

- 使用 point-in-time 数据，处理复权、停牌、退市、财报披露滞后，避免未来函数、幸存者偏差和数据泄漏。
- 训练、验证、测试按时间切分；采用 walk-forward 检验，保留从未参与调参的最终样本。
- 回测必须纳入佣金、滑点、冲击成本、涨跌停/成交量约束和税费，并与简单基准比较。
- 不只看收益率：同时报告最大回撤、波动率、Sharpe/Sortino、换手率、胜率、盈亏比、行业/风格暴露和不同市场阶段表现。

### 3. 风险控制先于买卖评分

建议将单股仓位、行业集中度、组合波动、最大回撤阈值、流动性和相关性作为硬约束。任何信号都应有失效条件、最大持有期、再评估频率与人工复核入口。置信度低或数据过期时默认不行动；不要用加仓摊薄替代风险管理。

### 4. 上线门槛

依次采用：离线数据审计 → 回测 → 纸面交易 → 小范围影子模式 → 限额实盘。只有在多市场阶段稳定、成本后显著优于基准、风险指标达标且可复现时才扩大范围。模型和规则变更必须版本化，并保留输入快照与决策原因用于审计。

## 推荐路线图

1. 接入合规数据源，建立标的、K 线、公司行动和财务快照表。
2. 实现因子流水线、数据质量规则与基准回测器。
3. 增加自选股、组合风险、信号解释与历史信号页面。
4. 接入认证、权限、审计日志、监控告警与模型注册表。
5. 通过纸面交易验证后，再评估券商连接；默认不提供自动下单。

完整架构设计见 [`docs/Stock-Assistant-System-Design.docx`](docs/Stock-Assistant-System-Design.docx)。
