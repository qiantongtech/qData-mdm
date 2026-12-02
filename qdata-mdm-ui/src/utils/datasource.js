/*
 * This file is part of qData-mdm.
 *
 * Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData-mdm logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

import { getDatasourceIcon as getConfiguredDatasourceIcon } from '@/components/Datasource/config';

// Resolve datasource icons through the project asset alias.
const datasourceIconModules = import.meta.glob(
  [
    '@/assets/common/images/datasource/db/type/*.{png,jpg,jpeg,svg,webp,gif}',
    '@/assets/common/icons/datasource/db/type/*.svg',
    '@/assets/common/icons/icon-flink-one.svg',
    '@/assets/common/icons/icon-spark-one.svg'
  ],
  { eager: true, import: 'default' }
);
const datasourceIcons = Object.fromEntries(
  Object.entries(datasourceIconModules).map(([path, url]) => [
    path.split('/assets/common/')[1],
    url
  ])
);

// Data source configuration table (icon + label type)
const DATASOURCE_CONFIG = {
  DM: { icon: 'images/datasource/db/type/img-dm.png' },
  DM8: { icon: 'images/datasource/db/type/img-dm.png' },
  ORACLE: { icon: 'images/datasource/db/type/img-oracle.png' },
  ORACLE11: { icon: 'images/datasource/db/type/img-oracle.png' },
  MYSQL: { icon: 'images/datasource/db/type/img-mysql.png' },
  HIVE: { icon: 'images/datasource/db/type/img-hive.png', tagType: 'warning' },
  SQLERVER: { icon: 'images/datasource/db/type/img-sql-server.png', tagType: 'warning' },
  SQLSERVER: { icon: 'images/datasource/db/type/img-sql-server.png', tagType: 'warning' },
  KAFKA: { icon: 'images/datasource/db/type/img-kafka.png' },
  HDFS: { icon: 'images/datasource/db/type/img-hdfs.png' },
  SHELL: { icon: 'images/datasource/db/type/img-shell.png' },
  KINGBASE: { icon: 'images/datasource/db/type/img-kingbase.png', tagType: 'info' },
  KINGBASE8: { icon: 'images/datasource/db/type/img-kingbase.png', tagType: 'info' },
  POSTGRESQL: { icon: 'icons/datasource/db/type/icon-postgresql.svg', tagType: 'info' },
  SQL_SERVER: { icon: 'icons/datasource/db/type/icon-sql-server.svg' },
  SQL_SERVER2008: { icon: 'icons/datasource/db/type/icon-sql-server.svg' },
  DORIS: { icon: 'icons/datasource/db/type/icon-doris.svg' },
  CLICKHOUSE: { icon: 'icons/datasource/db/type/icon-clickhouse.svg' },
  FLINK: { icon: 'icons/icon-flink-one.svg', tagType: 'success' },
  SPARK: { icon: 'icons/icon-spark-one.svg' },
  SPARKSQL: { icon: 'icons/icon-spark-one.svg' },
  FLINKBATCH: { icon: 'icons/icon-flink-one.svg', tagType: 'success' },
  FLINKSTREAM: { icon: 'icons/icon-flink-one.svg', tagType: 'success' }
};

/**
 * Get data source icon
 * @param {string} type data source type
 * @returns {string} Icon URL
 */
export const getDatasourceIcon = (type) => {
  if (!type) return '';
  const configuredIcon = getConfiguredDatasourceIcon(type);
  if (configuredIcon) return configuredIcon;
  const key = type.toUpperCase();
  const config = DATASOURCE_CONFIG[key];
  if (!config || !config.icon) return '';

  return datasourceIcons[config.icon] || '';
};

/**
 * Get data source label type
 * @param {string} type data source type
 * @returns {string} tag type (info, warning, success, etc.)
 */
export const getDatasourceTagType = (type) => {
  if (!type) return 'success'; // Returns success by default
  const key = type.toUpperCase();
  const config = DATASOURCE_CONFIG[key];
  return (config && config.tagType) || 'success';
};
