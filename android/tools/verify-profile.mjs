#!/usr/bin/env node
// 设备档案内容校验脚本（tasks 3.1）：
// 校验 assets/content/oneplus11.json 字段完整、每条事实带可解析的 source、
// 关键规格与 design.md 决策 3 表格逐行一致，且不含未核实的 OEM 固定数值。
//
// 用法（在 android/ 目录下）：
//   node tools/verify-profile.mjs
//
// 退出码：0 通过；1 校验失败（逐条打印 JSON 路径与原因）。

import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const projectRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const profilePath = path.join(projectRoot, 'app/src/main/assets/content/oneplus11.json');

const errors = [];
const fail = (where, message) => errors.push(`${where}: ${message}`);

let profile;
try {
  profile = JSON.parse(fs.readFileSync(profilePath, 'utf8'));
} catch (error) {
  console.error(`无法读取或解析 ${profilePath}：${error.message}`);
  process.exit(1);
}

// ── 1. source 引用完整性 ──────────────────────────────────────────────
const sources = profile.sources;
if (!sources || typeof sources !== 'object' || Array.isArray(sources) || Object.keys(sources).length === 0) {
  fail('sources', '缺少 sources 表');
} else {
  for (const [id, source] of Object.entries(sources)) {
    if (!source || typeof source !== 'object') {
      fail(`sources.${id}`, '应为对象');
      continue;
    }
    for (const key of ['label', 'url']) {
      if (typeof source[key] !== 'string' || source[key].trim() === '') {
        fail(`sources.${id}.${key}`, '缺少非空字符串');
      }
    }
    if (typeof source.url === 'string' && !/^https?:\/\//.test(source.url)) {
      fail(`sources.${id}.url`, '必须是 http(s) 链接');
    }
    if (typeof source.verified !== 'boolean') {
      fail(`sources.${id}.verified`, '必须是布尔值（无法从官方资料确认时为 false）');
    }
  }
}

const checkSource = (where, value) => {
  if (typeof value !== 'string' || value === '') {
    fail(`${where}.source`, '缺少 source 字段');
    return;
  }
  if (sources && !Object.prototype.hasOwnProperty.call(sources, value)) {
    fail(`${where}.source`, `引用了不存在的来源 "${value}"`);
  }
};

// ── 2. 顶层字段 ───────────────────────────────────────────────────────
for (const key of ['id', 'brand', 'marketingName', 'tagline']) {
  if (typeof profile[key] !== 'string' || profile[key].trim() === '') {
    fail(key, '缺少非空字符串');
  }
}
if (profile.id !== 'oneplus11') fail('id', `期望 "oneplus11"，实际 "${profile.id}"`);
if (profile.curated !== true) fail('curated', '一加 11 精编档案必须 curated=true');
if (profile.schemaVersion !== 1) fail('schemaVersion', '当前 schema 版本为 1');

const expectedModels = ['PHB110', 'CPH2447', 'CPH2449', 'CPH2451'];
for (const code of expectedModels) {
  if (!Array.isArray(profile.modelCodes) || !profile.modelCodes.includes(code)) {
    fail('modelCodes', `缺少型号代号 ${code}`);
  }
}
if (!Array.isArray(profile.deviceCodes) || profile.deviceCodes.length === 0) {
  fail('deviceCodes', '至少应包含一个 Build.DEVICE 代号（如 PHB110 国行的 OP591BL1）');
}

if (!profile.chipset || typeof profile.chipset.value !== 'string') {
  fail('chipset', '缺少芯片 / 内存说明');
} else {
  checkSource('chipset', profile.chipset.source);
}

// ── 3. 镜头（决策 3 表格逐行）────────────────────────────────────────
const lenses = Array.isArray(profile.lenses) ? profile.lenses : [];
if (lenses.length !== 3) fail('lenses', `应有 3 颗后置镜头，实际 ${lenses.length}`);

const lensByRole = new Map(lenses.map((lens) => [lens.role, lens]));
const lensExpectations = [
  {
    role: 'MAIN',
    roleLabel: '主摄',
    sensor: '索尼 IMX890',
    megapixels: 50,
    sensorSize: '1/1.56"',
    aperture: 1.8,
    focalLengthEquivalentMm: 24,
    focalLengthEquivalentRangeMm: null,
    fieldOfViewDegrees: 84,
    lensElements: '6P',
    hasOis: true,
    hasAutofocus: true,
    sensorType: 'RGB',
    opticalZoom: 1,
    supportsHighRes: true,
  },
  {
    role: 'ULTRA_WIDE',
    roleLabel: '超广角',
    sensor: '索尼 IMX581',
    megapixels: 48,
    sensorSize: '1/2"',
    aperture: 2.2,
    focalLengthEquivalentMm: 14,
    focalLengthEquivalentRangeMm: null,
    fieldOfViewDegrees: 115,
    lensElements: '6P',
    hasOis: null,
    hasAutofocus: true,
    sensorType: 'RGB',
    opticalZoom: 1,
    supportsHighRes: false,
    macroMinDistanceCm: 3.5,
  },
  {
    role: 'TELEPHOTO',
    roleLabel: '人像长焦',
    sensor: '索尼 IMX709',
    megapixels: 32,
    sensorSize: '1/2.74"',
    aperture: 2.0,
    focalLengthEquivalentMm: null,
    focalLengthEquivalentRangeMm: [46, 48],
    fieldOfViewDegrees: 49,
    lensElements: '6P',
    hasOis: null,
    hasAutofocus: true,
    sensorType: 'RGBW',
    opticalZoom: 2,
    supportsHighRes: false,
  },
];

for (const expected of lensExpectations) {
  const where = `lenses[${expected.role}]`;
  const lens = lensByRole.get(expected.role);
  if (!lens) {
    fail('lenses', `缺少镜头角色 ${expected.role}`);
    continue;
  }
  for (const [field, want] of Object.entries(expected)) {
    const got = lens[field];
    const same = Array.isArray(want) ? Array.isArray(got) && want.length === got.length && want.every((v, i) => v === got[i]) : got === want;
    if (!same) fail(`${where}.${field}`, `期望 ${JSON.stringify(want)}，实际 ${JSON.stringify(got)}`);
  }
  for (const field of ['roleLabel', 'sensor', 'focalLengthLabel']) {
    if (typeof lens[field] !== 'string' || lens[field].trim() === '') fail(`${where}.${field}`, '缺少非空字符串');
  }
  for (const field of ['hasOis', 'hasAutofocus']) {
    if (!(field in lens)) fail(`${where}.${field}`, '字段缺失（未知时写 null，不要省略）');
    else if (lens[field] !== null && typeof lens[field] !== 'boolean') fail(`${where}.${field}`, '必须是布尔值或 null');
  }
  for (const field of ['zoomType']) {
    if (!['FIXED', 'OPTICAL'].includes(lens[field])) fail(`${where}.${field}`, '必须是 FIXED 或 OPTICAL');
  }
  if (typeof lens.fieldOfViewDegrees !== 'number' || !(lens.fieldOfViewDegrees > 0)) fail(`${where}.fieldOfViewDegrees`, '必须是正数');
  if (typeof lens.aperture !== 'number' || !(lens.aperture > 0)) fail(`${where}.aperture`, '必须是正数');
  if (typeof lens.opticalZoom !== 'number' || !(lens.opticalZoom > 0)) fail(`${where}.opticalZoom`, '必须是正数');
  const single = lens.focalLengthEquivalentMm;
  const range = lens.focalLengthEquivalentRangeMm;
  const hasSingle = typeof single === 'number' && single > 0;
  const hasRange = Array.isArray(range) && range.length === 2 && range.every((v) => typeof v === 'number' && v > 0 && range[0] <= range[1]);
  if (!hasSingle && !hasRange) fail(where, '等效焦距必须有正值：单值 focalLengthEquivalentMm 或区间 focalLengthEquivalentRangeMm');
  if (single !== null && single !== undefined && !hasSingle) fail(`${where}.focalLengthEquivalentMm`, '必须是正数或 null');
  if (typeof lens.focalLengthVerified !== 'boolean') fail(`${where}.focalLengthVerified`, '必须是布尔值');
  checkSource(where, lens.source);
}

// 冲突处理：超广角 115°、长焦写区间；超广角等效焦距标注为未验证的换算值
const ultraWide = lensByRole.get('ULTRA_WIDE');
if (ultraWide && ultraWide.focalLengthVerified !== false) {
  fail('lenses[ULTRA_WIDE].focalLengthVerified', '超广角等效焦距为换算参考值，必须标 false');
}
const telephoto = lensByRole.get('TELEPHOTO');
if (telephoto && telephoto.focalLengthVerified !== true) {
  fail('lenses[TELEPHOTO].focalLengthVerified', '长焦等效焦距区间（约 46–48mm）应为已核实');
}

// ── 4. 变焦 / 视频 / 系统 ────────────────────────────────────────────
if (!profile.zoom || profile.zoom.opticalZoom !== 2 || profile.zoom.maxDigitalZoom !== 20) {
  fail('zoom', '应为 2 倍光学、最高 20 倍数码变焦');
} else {
  checkSource('zoom', profile.zoom.source);
}

const video = profile.video || {};
const checkVideoList = (key, expected) => {
  const list = Array.isArray(video[key]) ? video[key] : [];
  if (list.length === 0) {
    fail(`video.${key}`, '不能为空');
    return;
  }
  list.forEach((item, index) => {
    if (typeof item.resolution !== 'string' || item.resolution.trim() === '') {
      fail(`video.${key}[${index}].resolution`, '缺少分辨率');
    }
    if (!Array.isArray(item.fps) || item.fps.length === 0 || item.fps.some((f) => !Number.isInteger(f))) {
      fail(`video.${key}[${index}].fps`, '帧率应为非空整数数组');
    }
    checkSource(`video.${key}[${index}]`, item.source);
  });
  for (const [resolution, fps] of expected) {
    const hit = list.some((item) => item.resolution === resolution && Array.isArray(item.fps) && fps.every((f) => item.fps.includes(f)));
    if (!hit) fail(`video.${key}`, `缺少 ${resolution}@${fps.join('/')}`);
  }
};
checkVideoList('recording', [['8K', [24]], ['4K', [30, 60]], ['1080p', [30, 60]], ['720p', [30, 60]]]);
checkVideoList('slowMotion', [['1080p', [240]], ['720p', [240, 480]]]);
checkVideoList('movieMode', [['4K', [30]]]);
checkVideoList('timeLapse', [['4K', [30]], ['1080p', [30]]]);
checkVideoList('multiView', [['1080p', [30]]]);
if (video.stabilization !== 'EIS / OIS') fail('video.stabilization', '应为 EIS / OIS');
checkSource('video', video.source);

if (!profile.system || typeof profile.system.launch !== 'string' || typeof profile.system.maxSupported !== 'string') {
  fail('system', '缺少首发与最高支持系统版本');
} else {
  if (!profile.system.launch.includes('ColorOS 13') || !profile.system.launch.includes('Android 13')) {
    fail('system.launch', '应为国行首发 ColorOS 13（Android 13）');
  }
  if (!profile.system.maxSupported.includes('ColorOS 16') || !profile.system.maxSupported.includes('Android 16')) {
    fail('system.maxSupported', '应为官方支持升级至 ColorOS 16（Android 16）');
  }
  checkSource('system', profile.system.source);
}

// ── 5. 模式与影像特性 ────────────────────────────────────────────────
const expectedModes = [
  ['photo', '照片'], ['video', '视频'], ['night', '夜景'], ['pro', '专业'], ['panorama', '全景'],
  ['portrait', '人像'], ['time_lapse', '延时摄影'], ['slow_motion', '慢动作'], ['text', '超级文本'],
  ['movie', '电影'], ['long_exposure', '长曝光'], ['multi_view', '多景录像'], ['tilt_shift', '移轴'],
  ['xpan', 'XPAN'], ['scan', '扫一扫'], ['sticker', '萌拍'], ['id_photo', 'AI 证件照'], ['macro', '自动微距'],
];
const modes = Array.isArray(profile.modes) ? profile.modes : [];
if (modes.length !== expectedModes.length) fail('modes', `应有 ${expectedModes.length} 项，实际 ${modes.length}`);
modes.forEach((mode, index) => {
  if (typeof mode.id !== 'string' || typeof mode.label !== 'string') fail(`modes[${index}]`, '缺少 id 或 label');
  checkSource(`modes[${index}]`, mode.source);
});
for (const [id, label] of expectedModes) {
  if (!modes.some((mode) => mode.id === id && mode.label === label)) fail('modes', `缺少模式 ${id}（${label}）`);
}

const expectedFeatures = ['raw', 'high_res', 'xpan_style', 'long_exposure', 'tilt_shift', 'macro_3_5cm'];
const features = Array.isArray(profile.features) ? profile.features : [];
features.forEach((feature, index) => {
  if (typeof feature.id !== 'string' || typeof feature.label !== 'string') fail(`features[${index}]`, '缺少 id 或 label');
  checkSource(`features[${index}]`, feature.source);
});
for (const id of expectedFeatures) {
  if (!features.some((feature) => feature.id === id)) fail('features', `缺少影像特性 ${id}`);
}

// ── 6. 不写任何未核实的 ISO / 快门 / 白平衡 OEM 数值 ────────────────
const forbiddenKeys = /^(isoRange|shutterRange|exposureRange|exposureTimeRange|wbKelvinRange|whiteBalanceRange|professionalIsoRange|proModeRanges?)$/i;
const walk = (node, where) => {
  if (Array.isArray(node)) {
    node.forEach((item, index) => walk(item, `${where}[${index}]`));
    return;
  }
  if (!node || typeof node !== 'object') {
    if (typeof node === 'string') {
      if (/\bISO\s*\d{2,}/.test(node) || /50\s*[–\-~～]\s*3200/.test(node)) {
        fail(where, '出现未核实的 ISO 固定数值写法');
      }
      if (/\b(快门|曝光时间|白平衡)\s*[0-9]/.test(node)) {
        fail(where, '出现未核实的快门 / 白平衡固定数值写法');
      }
      if (/150\s*[°度]/.test(node) && !/不采用|rejected/.test(node) && !where.includes('disputes')) {
        fail(where, '超广角视场角应取官方 115°，不采用 150° 说法');
      }
    }
    return;
  }
  for (const [key, value] of Object.entries(node)) {
    const next = where ? `${where}.${key}` : key;
    if (forbiddenKeys.test(key)) {
      fail(next, '禁止写入未核实的 OEM 范围字段（数值范围一律运行时探测）');
      continue;
    }
    walk(value, next);
  }
};
walk(profile, '');

// ── 7. 冲突记录 ─────────────────────────────────────────────────────
const disputes = Array.isArray(profile.disputes) ? profile.disputes : [];
if (disputes.length < 2) fail('disputes', '至少记录超广角视场角与长焦等效焦距两处冲突处理');
disputes.forEach((dispute, index) => {
  for (const key of ['field', 'adopted', 'reason']) {
    if (typeof dispute[key] !== 'string' || dispute[key].trim() === '') fail(`disputes[${index}].${key}`, '缺少非空字符串');
  }
  checkSource(`disputes[${index}]`, dispute.source);
});
if (!disputes.some((d) => String(d.adopted).includes('115'))) fail('disputes', '应记录超广角采用 115°');
if (!disputes.some((d) => String(d.adopted).includes('46–48'))) fail('disputes', '应记录长焦采用约 46–48mm 区间');

// ── 输出 ─────────────────────────────────────────────────────────────
if (errors.length > 0) {
  console.error(`oneplus11.json 校验失败（${errors.length} 处）：`);
  for (const error of errors) console.error(`  - ${error}`);
  process.exit(1);
}
console.log(
  `verify-profile OK: ${lenses.length} 颗镜头、${modes.length} 个后置模式、${features.length} 项影像特性、${video.recording.length + video.slowMotion.length + video.movieMode.length + video.timeLapse.length + video.multiView.length} 条视频规格，来源齐全、无未核实 OEM 数值。`,
);
