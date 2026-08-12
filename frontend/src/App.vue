<script setup lang="ts">
import axios from 'axios';
import { computed, onMounted, ref } from 'vue';

type Quote = {
  symbol: string;
  name: string;
  exchange: string;
  tradeDate: string;
  open: number;
  high: number;
  low: number;
  close: number;
  changePercent: number;
  volume: number;
  turnover: number;
  capturedAt: string;
  source: string;
  realTime: boolean;
};

type QuotePage = {
  content: Quote[];
  number: number;
  totalPages: number;
  totalElements: number;
};

const quotes = ref<Quote[]>([]);
const keyword = ref('');
const loading = ref(false);
const refreshing = ref(false);
const error = ref('');
const page = ref(0);
const totalPages = ref(0);
const total = ref(0);

const isDemo = computed(() => quotes.value.length === 0 || !quotes.value[0].realTime);
const dataMode = computed(() => (isDemo.value ? '演示数据' : '授权实时数据'));

async function load(targetPage = 0): Promise<void> {
  loading.value = true;
  error.value = '';

  try {
    const { data } = await axios.get<QuotePage>('/api/v1/market/quotes', {
      params: {
        keyword: keyword.value,
        page: targetPage,
        size: 50,
      },
    });

    quotes.value = data.content;
    page.value = data.number;
    totalPages.value = data.totalPages;
    total.value = data.totalElements;
  } catch {
    error.value = '行情服务不可用，请确认后端和数据库已经启动。';
  } finally {
    loading.value = false;
  }
}

async function refresh(): Promise<void> {
  refreshing.value = true;
  error.value = '';

  try {
    await axios.post('/api/v1/market/refresh');
    await load(0);
  } catch {
    error.value = '行情采集失败，请检查行情数据源配置。';
  } finally {
    refreshing.value = false;
  }
}

function formatLargeNumber(value: number): string {
  if (value >= 100_000_000) {
    return `${(value / 100_000_000).toFixed(2)}亿`;
  }

  return `${(value / 10_000).toFixed(0)}万`;
}

onMounted(async () => {
  await load();

  if (quotes.value.length === 0) {
    await refresh();
  }
});
</script>

<template>
  <main>
    <header>
      <div>
        <span>CHINA A-SHARE MARKET</span>
        <h1>全市场行情</h1>
        <p>沪深 A 股当日价格、成交量与成交额统一视图</p>
      </div>

      <button class="refresh" :disabled="refreshing" @click="refresh">
        {{ refreshing ? '采集中…' : '刷新行情' }}
      </button>
    </header>

    <div class="notice" :class="{ demo: isDemo }">
      <b>{{ dataMode }}</b>
      <span v-if="isDemo">当前未配置授权数据源，页面数值仅用于开发验证，绝非真实行情。</span>
      <span v-else>数据来自已配置的授权供应商，请以交易所时间戳为准。</span>
    </div>

    <section class="toolbar">
      <div>
        <strong>{{ total.toLocaleString() }}</strong>
        <small>今日股票记录</small>
      </div>

      <form @submit.prevent="load(0)">
        <input v-model.trim="keyword" placeholder="输入代码或名称" />
        <button>搜索</button>
      </form>
    </section>

    <section class="market">
      <div v-if="loading" class="state">正在加载行情…</div>
      <div v-else-if="error" class="state error">{{ error }}</div>
      <div v-else-if="quotes.length === 0" class="state">
        今天还没有行情数据，请点击“刷新行情”开始采集。
      </div>

      <div v-else class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>股票</th>
              <th>最新价</th>
              <th>涨跌幅</th>
              <th>开盘</th>
              <th>最高</th>
              <th>最低</th>
              <th>成交量</th>
              <th>成交额</th>
              <th>更新时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="quote in quotes" :key="quote.symbol">
              <td>
                <b>{{ quote.name }}</b>
                <small>{{ quote.symbol }} · {{ quote.exchange }}</small>
              </td>
              <td class="price">{{ quote.close.toFixed(2) }}</td>
              <td :class="quote.changePercent >= 0 ? 'up' : 'down'">
                {{ quote.changePercent >= 0 ? '+' : '' }}{{ quote.changePercent.toFixed(2) }}%
              </td>
              <td>{{ quote.open.toFixed(2) }}</td>
              <td>{{ quote.high.toFixed(2) }}</td>
              <td>{{ quote.low.toFixed(2) }}</td>
              <td>{{ formatLargeNumber(quote.volume) }}</td>
              <td>{{ formatLargeNumber(quote.turnover) }}</td>
              <td>
                <small>{{ new Date(quote.capturedAt).toLocaleTimeString('zh-CN') }}</small>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <footer>
      <button :disabled="page === 0" @click="load(page - 1)">上一页</button>
      <span>第 {{ page + 1 }} / {{ Math.max(totalPages, 1) }} 页</span>
      <button :disabled="page + 1 >= totalPages" @click="load(page + 1)">下一页</button>
    </footer>
  </main>
</template>
