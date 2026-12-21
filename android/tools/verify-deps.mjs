#!/usr/bin/env node
// 依赖审查 CI 脚本（tasks 1.6）：
// 运行 `gradlew :app:dependencies`，若依赖报告里出现 Google Play 服务 / Firebase /
// 广告 / 埋点 / 崩溃上报 SDK 则失败退出（grep 命中数必须为 0）。
//
// 用法（在 android/ 目录下，先准备好 JAVA_HOME 与 Android SDK）：
//   node tools/verify-deps.mjs
//
// 备注：Gradle 任务 `:app:verifyBannedDependencies` 用已解析依赖图做同样的检查，
// 本脚本是其面向 CI 日志的补充（直接 grep 依赖报告文本）。

import { spawnSync } from 'node:child_process';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const projectRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const gradlew = process.platform === 'win32' ? 'gradlew.bat' : './gradlew';

const bannedPatterns = [
  /com\.google\.android\.gms/,
  /com\.google\.firebase/,
  /com\.google\.android\.play/,
  /com\.google\.android\.ump/,
  /com\.google\.ads/,
  /com\.google\.analytics/,
  /com\.google\.android\.datatransport/,
  /com\.applovin/,
  /com\.unity3d\.ads/,
  /com\.facebook\.ads/,
  /com\.facebook\.appevents/,
  /com\.crashlytics/,
  /io\.sentry/,
  /com\.bugsnag/,
  /com\.microsoft\.appcenter/,
  /com\.tencent\.bugly/,
  /com\.umeng/,
  /com\.bytedance\.applog/,
  /com\.ca\.android/,
  /com\.adjust\.sdk/,
  /com\.appsflyer/,
  /com\.mopub/,
  /com\.vungle/,
  /com\.ironsource/,
  /com\.inmobi/,
  /com\.startapp\.sdk/,
  /com\.chartboost/,
];

const result = spawnSync(gradlew, [':app:dependencies', '--console=plain'], {
  cwd: projectRoot,
  encoding: 'utf8',
  shell: process.platform === 'win32',
  maxBuffer: 64 * 1024 * 1024,
});

if (result.error) {
  console.error(`无法启动 Gradle：${result.error.message}`);
  process.exit(1);
}
if (result.status !== 0) {
  console.error(result.stderr || result.stdout);
  process.exit(result.status ?? 1);
}

const hits = (result.stdout || '')
  .split(/\r?\n/)
  .filter((line) => bannedPatterns.some((pattern) => pattern.test(line)));

if (hits.length > 0) {
  console.error('verify-deps FAILED：依赖报告中出现禁止的坐标：');
  for (const hit of hits) {
    console.error(`  ${hit.trim()}`);
  }
  process.exit(1);
}

console.log('verify-deps OK：依赖报告无禁止依赖（0 命中）。');
