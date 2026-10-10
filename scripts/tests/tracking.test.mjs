import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import {spawnSync} from 'node:child_process';
import {fileURLToPath} from 'node:url';
const repo = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../..');
const needed = ['docs/QSP-15D-M1-Architecture-Persistence与Core-Infrastructure-Execution-Spec-v1.0.md','docs/QSP-03A-市场领域模型与模块边界-v1.0.md','docs/QSP-03D-Market持久化与数据模型-v1.0.md','docs/QSP-15E-M2-Market-Data-Foundation-Execution-Spec-v1.0.md','PROJECT_STATUS.md','docs/implementation/MILESTONE-PLAN.md','docs/implementation/WORK-QUEUE.md','docs/implementation/RISK-REGISTER.md','docs/implementation/WORK-UNIT-LOG.md','docs/QSP-15F-M3-Deterministic-Strategy-Runtime-Execution-Spec-v1.0.md','docs/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md'];
function currentFixture() {
  const root = fs.mkdtempSync(path.join(os.tmpdir(),'qsp-tracking-'));
  for (const file of needed) { const dst=path.join(root,file); fs.mkdirSync(path.dirname(dst),{recursive:true}); fs.copyFileSync(path.join(repo,file),dst); }
  return root;
}
function change(root,file,from,to) { const p=path.join(root,file); const s=fs.readFileSync(p,'utf8'); assert.ok(s.includes(from),`missing fixture token ${from}`); fs.writeFileSync(p,s.replace(from,to)); }
function moveCurrentM4BatchToHistoricalDevx(root) {
  const p=path.join(root,'PROJECT_STATUS.md');
  const s=fs.readFileSync(p,'utf8');
  assert.match(s,/^Current Batch: M4-W\d+-B\d+.*$/m);
  fs.writeFileSync(p,s.replace(/^Current Batch: M4-W\d+-B\d+.*$/m,'Current Batch: DEVX-QSP-HARDEN-B01')
    .replace(/^Batch Status: .*$/m,'Batch Status: COMPLETED_READY_FOR_REVIEW'));
}
// Preserve the accepted-M3/active-DEVX state used by the original checker regressions.
function fixture() {
  const root = currentFixture();
  change(root,'PROJECT_STATUS.md','Current Milestone: M4','Current Milestone: M3');
  change(root,'PROJECT_STATUS.md','State: IN_PROGRESS','State: ACCEPTED（Human post-merge');
  moveCurrentM4BatchToHistoricalDevx(root);
  change(root,'docs/implementation/MILESTONE-PLAN.md','| M4 | Portfolio / Trading Core | M1, M3 | IN_PROGRESS','| M4 | Portfolio / Trading Core | M1, M3 | NOT_STARTED');
  change(root,'docs/implementation/WORK-QUEUE.md','| DEVX-QSP-HARDEN-B01 | #9 | Final Verification / Tracking Consistency Guard | ACCEPTED','| DEVX-QSP-HARDEN-B01 | #9 | Final Verification / Tracking Consistency Guard | COMPLETED_READY_FOR_REVIEW');
  const queuePath=path.join(root,'docs/implementation/WORK-QUEUE.md');
  fs.writeFileSync(queuePath,fs.readFileSync(queuePath,'utf8').split('\n').filter(line=>!/^\| M4-W\d+-B\d+ \|/.test(line)).join('\n'));
  return root;
}
function check(root) { return spawnSync(process.execPath,[path.join(repo,'scripts/check-project-tracking.mjs'),'--root',root],{encoding:'utf8'}); }
function expectFail(root,rule) { const r=check(root); assert.equal(r.status,1,r.stdout); assert.ok(r.stderr.includes(`[TRACKING:${rule}]`), JSON.stringify({stdout:r.stdout,stderr:r.stderr,error:String(r.error),signal:r.signal,status:r.status})); }
const plan='docs/implementation/MILESTONE-PLAN.md', queue='docs/implementation/WORK-QUEUE.md', risk='docs/implementation/RISK-REGISTER.md', log='docs/implementation/WORK-UNIT-LOG.md';
test('current M4 review-ready state passes',t=>{const r=currentFixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));assert.equal(check(r).status,0,check(r).stderr);});
test('historical DEVX state and risk prose pass',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));assert.equal(check(r).status,0,check(r).stderr);});
test('milestone state contradiction fails T02',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,'PROJECT_STATUS.md','State: ACCEPTED（Human post-merge','State: IN_PROGRESS（Human post-merge');expectFail(r,'T02');});
test('batch state contradiction fails T04',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,queue,'| DEVX-QSP-HARDEN-B01 | #9 | Final Verification / Tracking Consistency Guard | COMPLETED_READY_FOR_REVIEW','| DEVX-QSP-HARDEN-B01 | #9 | Final Verification / Tracking Consistency Guard | FAILED');expectFail(r,'T04');});
test('Exit and Milestone contradiction fails T06',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,queue,'| M3-EXIT-B01 | Milestone Exit Review | R2 | W01–W09 | ACCEPTED','| M3-EXIT-B01 | Milestone Exit Review | R2 | W01–W09 | COMPLETED_READY_FOR_REVIEW');expectFail(r,'T06');});
test('duplicate canonical risk fails T07',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));const p=path.join(r,risk);const line=fs.readFileSync(p,'utf8').split('\n').find(x=>x.startsWith('| M3-SIGNAL-01 |'));assert.ok(line);fs.appendFileSync(p,`${line}\n`);expectFail(r,'T07');});
test('historical OPEN risk prose does not override CLOSED table',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,risk,'Historical M3-W04-B02 note','M3-SIGNAL-01 OPEN. Historical M3-W04-B02 note');assert.equal(check(r).status,0,check(r).stderr);});
test('nonexistent section fails T09',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,log,'### M3 Completion Report — QSP-15F §439','### M3 Completion Report — QSP-15F §999');expectFail(r,'T09');});
test('invented requirement fails T10',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,log,'### M3 Completion Report — QSP-15F §439','### M3 Completion Report — QSP-15F §439\nQSP-15F-REQ-999');expectFail(r,'T10');});
test('acceptance authority mismatch fails T11',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,log,'QSP-15F §500 Final Acceptance Criteria 1–250','QSP-15F §415 Final Acceptance Criteria 1–250');expectFail(r,'T11');});
test('PR #8 REQ label on complete 1–250 acceptance matrix fails T11',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,log,'QSP-15F §500 Final Acceptance Criteria 1–250','QSP-15F §500 REQ-001–040 Final Acceptance Criteria 1–250');assert.ok(fs.readFileSync(path.join(r,log),'utf8').includes('| 247–250 No trading/Champion/financial overclaim'));expectFail(r,'T11');});
test('truncated acceptance range still fails T11',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,log,'QSP-15F §500 Final Acceptance Criteria 1–250','QSP-15F §500 Final Acceptance Criteria 1–40');expectFail(r,'T11');});
test('active DEVX cannot start M4',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,plan,'| M4 | Portfolio / Trading Core | M1, M3 | NOT_STARTED','| M4 | Portfolio / Trading Core | M1, M3 | IN_PROGRESS');expectFail(r,'T12');});
test('historical review prose is outside governed report',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));fs.appendFileSync(path.join(r,log),'\n### M3-EXIT-B01 — Human Milestone Review and Rework 2\nQSP-15F §999 QSP-15F-REQ-999\n');assert.equal(check(r).status,0,check(r).stderr);});
test('missing current milestone fails T01',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,'PROJECT_STATUS.md','Current Milestone: M3','Current Milestone: M99');expectFail(r,'T01');});
test('missing current batch fails T03',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,'PROJECT_STATUS.md','Current Batch: DEVX-QSP-HARDEN-B01','Current Batch: DEVX-QSP-MISSING-B01');expectFail(r,'T03');});
test('hard predecessor must be accepted before progress',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,plan,'| M4 | Portfolio / Trading Core | M1, M3 | NOT_STARTED','| M4 | Portfolio / Trading Core | M1, M3 | IN_PROGRESS');change(r,plan,'| M3 | Deterministic Strategy Runtime | M1, M2 | ACCEPTED','| M3 | Deterministic Strategy Runtime | M1, M2 | NOT_STARTED');expectFail(r,'T05');});
test('missing current acceptance matrix fails T11',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,log,'### QSP-15F §500 acceptance matrix','### Unlabeled acceptance matrix');expectFail(r,'T11');});
test('ordinary M4 work needs no Completion Report',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,'PROJECT_STATUS.md','Current Milestone: M3','Current Milestone: M4');change(r,'PROJECT_STATUS.md','State: ACCEPTED（Human post-merge','State: IN_PROGRESS（Human post-merge');change(r,'PROJECT_STATUS.md','Current Batch: DEVX-QSP-HARDEN-B01','Current Batch: M4-W01-B01');change(r,'PROJECT_STATUS.md','Batch Status: COMPLETED_READY_FOR_REVIEW','Batch Status: IN_PROGRESS');change(r,plan,'| M4 | Portfolio / Trading Core | M1, M3 | NOT_STARTED','| M4 | Portfolio / Trading Core | M1, M3 | IN_PROGRESS');change(r,queue,'| DEVX-QSP-HARDEN-B01 | #9 | Final Verification / Tracking Consistency Guard | COMPLETED_READY_FOR_REVIEW','| DEVX-QSP-HARDEN-B01 | #9 | Final Verification / Tracking Consistency Guard | ACCEPTED');fs.appendFileSync(path.join(r,queue),'| M4-W01-B01 | M4 | Portfolio model | P0 | R2 | M3 ACCEPTED | IN_PROGRESS |\n');const result=check(r);assert.equal(result.status,0,result.stderr);});
test('current Exit batch requires its Completion Report',t=>{const r=fixture();t.after(()=>fs.rmSync(r,{recursive:true,force:true}));change(r,'PROJECT_STATUS.md','Current Batch: DEVX-QSP-HARDEN-B01','Current Batch: M3-EXIT-B01');change(r,'PROJECT_STATUS.md','Batch Status: COMPLETED_READY_FOR_REVIEW','Batch Status: ACCEPTED');change(r,log,'### M3 Completion Report — QSP-15F §439','### Historical M3 Report — QSP-15F §439');expectFail(r,'T09');});
