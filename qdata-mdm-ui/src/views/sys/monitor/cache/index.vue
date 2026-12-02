<!--
  This file is part of qData-mdm.

  Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qData-mdm logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
-->

<template>
  <div class="app-container">
    <el-row :gutter="15">
      <el-col :span="24" class="card-box">
        <qt-wrap :config="{ fullContent: false, actions: { show: false } }">
          <section class="sys-panel">
            <div class="sys-panel-heading">
              <monitor style="width: 1em; height: 1em; vertical-align: middle" />
              <span style="vertical-align: middle">{{ td('sys.monitor.cache.basicInfo') }}</span>
            </div>
            <div class="el-table el-table--enable-row-hover el-table--medium">
              <table cellspacing="0" style="width: 100%">
                <tbody>
                  <tr>
                    <td class="el-table__cell is-leaf">
                      <div class="cell">{{ td('sys.monitor.cache.redisVersion') }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell" v-if="cache.info">{{ cache.info.redis_version }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell">{{ td('sys.monitor.cache.runMode') }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell" v-if="cache.info">
                        {{
                          cache.info.redis_mode == 'standalone'
                            ? td('sys.monitor.cache.standalone')
                            : td('sys.monitor.cache.cluster')
                        }}
                      </div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell">{{ td('sys.monitor.cache.port') }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell" v-if="cache.info">{{ cache.info.tcp_port }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell">{{ td('sys.monitor.cache.clientCount') }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell" v-if="cache.info">{{ cache.info.connected_clients }}</div>
                    </td>
                  </tr>
                  <tr>
                    <td class="el-table__cell is-leaf">
                      <div class="cell">{{ td('sys.monitor.cache.runDays') }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell" v-if="cache.info">{{ cache.info.uptime_in_days }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell">{{ td('sys.monitor.cache.usedMemory') }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell" v-if="cache.info">{{ cache.info.used_memory_human }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell">{{ td('sys.monitor.cache.usedCpu') }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell" v-if="cache.info">
                        {{ parseFloat(cache.info.used_cpu_user_children).toFixed(2) }}
                      </div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell">{{ td('sys.monitor.cache.memoryConfig') }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell" v-if="cache.info">{{ cache.info.maxmemory_human }}</div>
                    </td>
                  </tr>
                  <tr>
                    <td class="el-table__cell is-leaf">
                      <div class="cell">{{ td('sys.monitor.cache.aofEnabled') }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell" v-if="cache.info">
                        {{
                          cache.info.aof_enabled == '0'
                            ? td('sys.monitor.cache.no')
                            : td('sys.monitor.cache.yes')
                        }}
                      </div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell">{{ td('sys.monitor.cache.rdbSuccess') }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell" v-if="cache.info">
                        {{ cache.info.rdb_last_bgsave_status }}
                      </div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell">{{ td('sys.monitor.cache.keyCount') }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell" v-if="cache.dbSize">{{ cache.dbSize }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell">{{ td('sys.monitor.cache.network') }}</div>
                    </td>
                    <td class="el-table__cell is-leaf">
                      <div class="cell" v-if="cache.info">
                        {{ cache.info.instantaneous_input_kbps }}
                        kps/
                        {{ cache.info.instantaneous_output_kbps }}
                        kps
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </section>
        </qt-wrap>
      </el-col>
      <el-col :span="12" class="card-box bottom">
        <qt-wrap :config="{ fullContent: false, actions: { show: false } }">
          <section class="sys-panel">
            <div class="sys-panel-heading">
              <pie-chart style="width: 1em; height: 1em; vertical-align: middle" />
              <span style="vertical-align: middle">{{ td('sys.monitor.cache.commandStats') }}</span>
            </div>
            <div class="el-table el-table--enable-row-hover el-table--medium">
              <div ref="commandstats" style="height: 420px" />
            </div>
          </section>
        </qt-wrap>
      </el-col>
      <el-col :span="12" class="card-box bottom">
        <qt-wrap :config="{ fullContent: false, actions: { show: false } }">
          <section class="sys-panel">
            <div class="sys-panel-heading">
              <odometer style="width: 1em; height: 1em; vertical-align: middle" />
              <span style="vertical-align: middle">{{ td('sys.monitor.cache.memoryInfo') }}</span>
            </div>
            <div class="el-table el-table--enable-row-hover el-table--medium">
              <div ref="usedmemory" style="height: 420px" />
            </div>
          </section>
        </qt-wrap>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="Cache">
import { ref, onMounted, onBeforeUnmount, watch } from 'vue';
import { getCache } from '@/api/system/monitor/cache.js';
import * as echarts from 'echarts';
import useDefaultLang from '@/composables/useDefaultLang';

const { td, locale } = useDefaultLang();

const cache = ref([]);
const commandstats = ref(null);
const usedmemory = ref(null);
const { proxy } = getCurrentInstance();

let commandstatsIntance = null;
let usedmemoryInstance = null;

function getList() {
  proxy.$modal.loading(td('sys.monitor.cache.loadingMsg'));
  getCache().then((response) => {
    proxy.$modal.closeLoading();
    cache.value = response.data;

    initCharts(response.data);

    window.addEventListener('resize', () => {
      commandstatsIntance?.resize();
      usedmemoryInstance?.resize();
    });
  });
}

function initCharts(data) {
  // Destroy old instance
  if (commandstatsIntance) {
    commandstatsIntance.dispose();
    commandstatsIntance = null;
  }
  if (usedmemoryInstance) {
    usedmemoryInstance.dispose();
    usedmemoryInstance = null;
  }

  commandstatsIntance = echarts.init(commandstats.value, 'macarons');
  commandstatsIntance.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b} : {c} ({d}%)'
    },
    series: [
      {
        name: td('sys.monitor.cache.echarts.command'),
        type: 'pie',
        roseType: 'radius',
        radius: [15, 95],
        center: ['50%', '38%'],
        data: data.commandStats,
        animationEasing: 'cubicInOut',
        animationDuration: 1000
      }
    ]
  });

  usedmemoryInstance = echarts.init(usedmemory.value, 'macarons');
  usedmemoryInstance.setOption({
    tooltip: {
      formatter: '{b} <br/>{a} : ' + cache.value.info.used_memory_human
    },
    series: [
      {
        name: td('sys.monitor.cache.echarts.peak'),
        type: 'gauge',
        min: 0,
        max: 1000,
        detail: {
          formatter: cache.value.info.used_memory_human
        },
        data: [
          {
            value: parseFloat(cache.value.info.used_memory_human),
            name: td('sys.monitor.cache.echarts.memoryConsumption')
          }
        ]
      }
    ]
  });
}

// Monitor language changes and re-render charts
watch(locale, () => {
  if (cache.value && cache.value.info) {
    initCharts(cache.value);
  }
});

getList();
</script>
<style lang="scss" scoped>
.bottom {
  margin-bottom: 0;
}
</style>

<style scoped lang="scss">
.sys-dialog-host {
  margin: 0;
  padding: 0;
  min-height: 0;
}
.column-form {
  display: flex;
  flex-direction: column;
}
.row-full {
  width: 100%;
  margin-right: 0;
}
.sys-panel {
  padding: 15px;
  background: var(--qt-surface-background);
  border-radius: var(--qt-radius-small);
}
.sys-panel-heading {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 15px;
}
</style>
