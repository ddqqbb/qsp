#!/usr/bin/env node
import fs from 'node:fs';
import path from 'node:path';

const arg = process.argv.indexOf('--root');
if (arg < 0 || !process.argv[arg + 1] || process.argv.length !== 4) {
  console.error('Usage: check-project-tracking.mjs --root <repo-or-fixture-root>');
  process.exit(2);
}
const root = path.resolve(process.argv[arg + 1]);
const failures = [];
const fail = (id, detail) => failures.push(`[TRACKING:${id}] ${detail}`);
const read = (file) => {
  try { return fs.readFileSync(path.join(root, file), 'utf8'); }
  catch { fail('INPUT', `missing ${file}`); return ''; }
};
const status = read('PROJECT_STATUS.md');
const plan = read('docs/implementation/MILESTONE-PLAN.md');
const queue = read('docs/implementation/WORK-QUEUE.md');
const risks = read('docs/implementation/RISK-REGISTER.md');
const log = read('docs/implementation/WORK-UNIT-LOG.md');
const state = (s) => (s.match(/^\s*(ACCEPTED|IN_PROGRESS|NOT_STARTED|COMPLETED_READY_FOR_REVIEW|REWORK_REQUIRED|BLOCKED|FAILED|DONE|OPEN|CLOSED|MITIGATED|PARTIALLY MITIGATED)\b/) || [,''])[1];
const rows = (s) => s.split('\n').filter(line => /^\|[^-].*\|$/.test(line)).map(line => line.split('|').slice(1,-1).map(c => c.trim()));
const unique = (items, id, label) => { if (items.length !== 1) fail(id, `${label}: expected one row, found ${items.length}`); return items[0]; };
const milestone = (status.match(/^Current Milestone:\s*(M\d+)\b/m) || [,''])[1];
const batch = (status.match(/^Current Batch:\s*([A-Z0-9-]+)\b/m) || [,''])[1];
const statusMilestoneState = state((status.match(/^State:\s*(.*)$/m) || [,''])[1]);
const statusBatchState = state((status.match(/^Batch Status:\s*(.*)$/m) || [,''])[1]);
const milestoneRows = rows(plan).filter(r => /^M\d+$/.test(r[0]));
const mainRows = rows(queue).filter(r => /^M\d+-(?:W\d+-B\d+|EXIT-B\d+|REWORK-B\d+)$/.test(r[0]));
const devxRows = rows(queue).filter(r => /^DEVX-/.test(r[0]));
const currentMilestone = unique(milestoneRows.filter(r => r[0] === milestone), 'T01', `milestone ${milestone}`);
if (currentMilestone && statusMilestoneState !== state(currentMilestone[3])) fail('T02', `${milestone}: status ${statusMilestoneState} vs plan ${state(currentMilestone[3])}`);
const allBatchRows = [...mainRows, ...devxRows];
const currentBatch = unique(allBatchRows.filter(r => r[0] === batch), 'T03', `batch ${batch}`);
// Review-ready DEVX work may coexist with an accepted or not-started mainline batch.
const compatible = {
  ACCEPTED: ['ACCEPTED'], IN_PROGRESS: ['IN_PROGRESS'], NOT_STARTED: ['NOT_STARTED'],
  COMPLETED_READY_FOR_REVIEW: ['COMPLETED_READY_FOR_REVIEW'], REWORK_REQUIRED: ['REWORK_REQUIRED'],
  BLOCKED: ['BLOCKED'], FAILED: ['FAILED'], DONE: ['DONE','ACCEPTED']
};
if (currentBatch && !(compatible[statusBatchState] || []).includes(state(currentBatch.at(-1)))) fail('T04', `${batch}: status ${statusBatchState} vs queue ${state(currentBatch.at(-1))}`);
const byMilestone = new Map(milestoneRows.map(r => [r[0], r]));
const progressing = milestoneRows.filter(r => state(r[3]) === 'IN_PROGRESS');
if (progressing.length > 1) fail('T05', `multiple IN_PROGRESS milestones: ${progressing.map(r=>r[0]).join(', ')}`);
for (const row of progressing) for (const dep of row[2].match(/M\d+/g) || []) {
  if (state(byMilestone.get(dep)?.[3] || '') !== 'ACCEPTED') fail('T05', `${row[0]} requires ${dep} ACCEPTED`);
}
for (const row of milestoneRows) {
  const exits = mainRows.filter(r => r[0].startsWith(`${row[0]}-EXIT-B`));
  if (exits.length && (state(row[3]) === 'ACCEPTED') !== exits.every(r => state(r.at(-1)) === 'ACCEPTED')) fail('T06', `${row[0]} and Exit acceptance differ`);
}
const riskRows = rows(risks).filter(r => /^(?:ENV|CI|EXIT|M\d+)-[A-Z0-9-]+$/.test(r[0]));
const seenRisk = new Set();
for (const r of riskRows) { if (seenRisk.has(r[0])) fail('T07', `duplicate canonical risk ${r[0]}`); seenRisk.add(r[0]); }
// T08 is enforced by reading only table rows above; prose has no state authority.
const reportStart = log.indexOf(`### ${milestone} Completion Report`);
let report = '';
if (reportStart >= 0) {
  const tail = log.slice(reportStart);
  const next = tail.slice(4).search(/\n## (?!#)/);
  report = next < 0 ? tail : tail.slice(0, next + 4);
  // A later Human Review subsection is historical, even when the report is at the end.
  report = report.split(/\n### [^\n]*Human (?:Milestone )?Review/)[0];
} else if (new RegExp(`^${milestone}-EXIT-B\\d+$`).test(batch)) fail('T09', `current ${milestone} Completion Report missing`);
const governed = [status.split('\n').slice(0, 9).join('\n'), currentMilestone?.join(' | ') || '', currentBatch?.join(' | ') || '', ...riskRows.map(r => r.join(' | ')), report].join('\n');
const formalDir = path.join(root, 'docs');
const formalFiles = fs.existsSync(formalDir) ? fs.readdirSync(formalDir).filter(f => /^QSP-.*\.md$/.test(f)) : [];
const formal = new Map();
for (const file of formalFiles) {
  const code = (file.match(/^(QSP-\d+[A-Z]?)-/) || [,''])[1];
  if (code) formal.set(code, fs.readFileSync(path.join(formalDir, file), 'utf8'));
}
const sections = (doc) => new Set([...doc.matchAll(/^#{1,6}\s+(\d+)\./gm)].map(m => Number(m[1])));
for (const m of governed.matchAll(/(QSP-\d+[A-Z]?)\s+§{1,2}(\d+)(?:\s*[–-]\s*(\d+))?/g)) {
  const doc = formal.get(m[1]); const ids = doc && sections(doc);
  const end = Number(m[3] || m[2]);
  if (!ids || end < Number(m[2]) || end - Number(m[2]) > 1000 || Array.from({length:end-Number(m[2])+1},(_,i)=>Number(m[2])+i).some(n=>!ids.has(n))) fail('T09', `invalid formal section ${m[0]}`);
}
const reportOwners = [...new Set([...report.matchAll(/QSP-\d+[A-Z]?/g)].map(m=>m[0]).filter(c=>formal.has(c)))];
const reportOffset = governed.lastIndexOf(report);
for (const m of governed.matchAll(/(?:QSP-\d+[A-Z]?[-])?REQ-(\d{3})(?:\s*[–-]\s*(?:(QSP-\d+[A-Z]?)-)?REQ-(\d{3}))?/g)) {
  const explicit = (m[0].match(/^(QSP-\d+[A-Z]?)-/) || [,''])[1];
  const line = governed.slice(governed.lastIndexOf('\n', m.index) + 1, governed.indexOf('\n', m.index) < 0 ? undefined : governed.indexOf('\n', m.index));
  const lineOwners = [...new Set([...line.matchAll(/QSP-\d+[A-Z]?/g)].map(x => x[0]).filter(c => formal.has(c)))];
  const code = explicit || (lineOwners.length === 1 ? lineOwners[0] : '') || (m.index >= reportOffset && reportOwners.length === 1 ? reportOwners[0] : '');
  const doc = formal.get(code);
  const end = Number(m[3] || m[1]);
  if (!doc || end < Number(m[1]) || end - Number(m[1]) > 1000 || Array.from({length:end-Number(m[1])+1},(_,i)=>String(Number(m[1])+i).padStart(3,'0')).some(n=>!new RegExp(`^${code}-REQ-${n}\\b`, 'm').test(doc))) fail('T10', `invalid or ambiguous requirement ${m[0]}`);
}
// T11: every claimed acceptance range must exist under the named section, not in a requirement register.
for (const line of report.split('\n')) {
  if (/QSP-\d+[A-Z]?\s+§\d+[^\n]*REQ-\d{3}[^\n]*(?:Final Acceptance Criteria|acceptance matrix)/i.test(line)) {
    fail('T11', `requirement register used as acceptance authority: ${line.trim()}`);
  }
}
for (const m of report.matchAll(/(QSP-\d+[A-Z]?)\s+§(\d+)\s+(?:Final )?Acceptance Criteria\s+(\d+)\s*[–-]\s*(\d+)/gi)) {
  const doc = formal.get(m[1]); const heading = doc?.match(new RegExp(`^#{1,6} ${m[2]}\\. [^\\n]*Acceptance Criteria[^\\n]*$`, 'im'));
  const block = heading ? doc.slice(heading.index).split(/\n#{1,6} \d+\./)[0] : '';
  const nums = new Set([...block.matchAll(/^(\d+)\.\s*/gm)].map(x=>Number(x[1])));
  if (!nums.size || Number(m[4]) < Number(m[3]) || nums.size !== Number(m[4])-Number(m[3])+1 || Array.from({length:Number(m[4])-Number(m[3])+1},(_,i)=>Number(m[3])+i).some(n=>!nums.has(n))) fail('T11', `invalid acceptance authority/range ${m[0]}`);
}
const matrix = report.match(/###\s+(QSP-\d+[A-Z]?)\s+§(\d+)\s+acceptance matrix([\s\S]*)/i);
if (report.includes('Final Acceptance Criteria') && !matrix) fail('T11', 'current acceptance matrix missing');
if (matrix) {
  const doc = formal.get(matrix[1]);
  const heading = doc?.match(new RegExp(`^#{1,6} ${matrix[2]}\\. [^\\n]*Acceptance Criteria[^\\n]*$`, 'im'));
  const block = heading ? doc.slice(heading.index).split(/\n#{1,6} \d+\./)[0] : '';
  const nums = new Set([...block.matchAll(/^(\d+)\.\s*/gm)].map(x=>Number(x[1])));
  const claimed = new Set();
  for (const line of matrix[3].split('\n').filter(l=>/^\|\s*\d+\s*[–-]\s*\d+/.test(l))) {
    const range = line.match(/^\|\s*(\d+)\s*[–-]\s*(\d+)/);
    for(let n=Number(range[1]);n<=Number(range[2]);n++) claimed.add(n);
  }
  if (!nums.size || [...claimed].some(n=>!nums.has(n)) || [...nums].some(n=>!claimed.has(n)) || /REQ-\d+/.test(matrix[3].split('\n')[0])) fail('T11', `acceptance matrix differs from ${matrix[1]} §${matrix[2]}`);
}
const activeDevx = devxRows.some(r => !['ACCEPTED','DONE'].includes(state(r.at(-1))));
if (activeDevx && state(currentMilestone?.[3] || '') === 'ACCEPTED') {
  const successor = byMilestone.get(`M${Number(milestone.slice(1))+1}`);
  if (!successor || state(successor[3]) !== 'NOT_STARTED') fail('T12', `${milestone} accepted with active DEVX; successor must be NOT_STARTED`);
}
if (failures.length) { for (const f of failures) console.error(f); process.exit(1); }
console.log('TRACKING PASS (T01–T12)');
