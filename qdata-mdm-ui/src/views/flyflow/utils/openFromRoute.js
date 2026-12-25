import { onActivated, onMounted, watch } from 'vue';
import { useRoute } from 'vue-router';

/**
 * “我的任务”页的地址带任务参数进入时（如点击待办提醒），在待办任务页签直接打开办理窗口。
 * 同一次进入只打开一次，切换页签再切回来不会重复打开；再次点击提醒（地址上的 _t 不同）会重新打开。
 *
 * @param {string} tab 所在页签
 * @param {(query: Record<string, string>) => void} open 打开详情
 */
export function useOpenFromRoute(tab, open) {
  const route = useRoute();
  const pagePath = route.path;
  let handled = '';
  const run = () => {
    if (route.path !== pagePath) return;
    const query = route.query;
    if ((query.tab || 'pending') !== tab || typeof query.processInstanceId !== 'string') return;
    const key = [query.processInstanceId, query.taskId, query.ccId, query._t].join('|');
    if (key === handled) return;
    handled = key;
    open(query);
  };
  onMounted(run);
  onActivated(run);
  watch(() => route.fullPath, run);
}
