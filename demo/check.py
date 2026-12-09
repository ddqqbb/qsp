#!/usr/bin/env python3
"""Verify the generated demo with a single command; no writes to product files.

Python standard library + Node for normal verification. Playwright/Chromium only
for explicit browser modes. A requested test that fails or cannot run is NOT PASS.
"""
import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import time

ROOT=Path(__file__).resolve().parent
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('--verify-baseline',action='store_true',help='Require exact original migration baseline; not normal feature editing')
parser.add_argument('--browser',action='store_true',help='Run Chromium content-load UI checks')
parser.add_argument('--windows',action='store_true',help='Run genuine local HTTP navigation/window/storage checks')
parser.add_argument('--report',type=Path,help='Optional JSON results file outside product source/output')
args=parser.parse_args()
report={'status':'PASS','baseline_mode':args.verify_baseline,'stages':{},'limitations':['Checks apply to the synthetic HTML demo only; not formal V4 engineering, execution or economics acceptance.']}
if args.report:
    report_path=args.report.resolve()
    # Reports cannot overwrite runtime sources, build files, tests or index.html.
    if report_path.is_relative_to(ROOT):
        parser.error('--report must be outside demo/ (avoid accidental product-file writes)')
else:
    report_path=None


def stage(name,command,parse=False,timeout=120):
    start=time.monotonic()
    print('\n== '+name+' ==',flush=True)
    entry={'status':'FAIL'}
    try:
        result=subprocess.run(command,cwd=ROOT,capture_output=True,encoding='utf-8',errors='replace',timeout=timeout)
        print(result.stdout,end='',flush=True)
        if result.stderr:print(result.stderr,end='',file=sys.stderr,flush=True)
        entry['returncode']=result.returncode
        entry['status']='PASS' if result.returncode==0 else 'FAIL'
        if result.returncode:
            entry['diagnostic']=(result.stderr or result.stdout)[-3000:]
        if result.returncode==2 and name=='HTTP windows':
            try:
                detail=json.loads(result.stdout.splitlines()[-1])
                if detail.get('status')=='BLOCKED':entry.update(detail)
            except (IndexError,ValueError):pass
        elif result.returncode==0 and parse:
            raw=result.stdout.splitlines()
            first=next(i for i,line in enumerate(raw) if line.lstrip().startswith('{'))
            detail=json.loads('\n'.join(raw[first:]))
            if detail.get('status')!='PASS': raise ValueError('Test did not return explicit PASS')
            entry.update(detail)
    except (OSError,ValueError,StopIteration,subprocess.TimeoutExpired) as e:
        entry.update(status='FAIL',diagnostic=str(e))
        print(f'{name}: {e}',file=sys.stderr,flush=True)
    entry['seconds']=round(time.monotonic()-start,2)
    report['stages'][name]=entry
    return entry['status']=='PASS'


def skipped(name,reason):
    report['stages'][name]={'status':'NOT_EXECUTED','reason':reason}
    print(name+': NOT_EXECUTED — '+reason,flush=True)


flags=['--verify-baseline'] if args.verify_baseline else []
ok=stage('build consistency',[sys.executable,'build.py','--check',*flags])
if ok:
    b=(ROOT/'index.html').read_bytes()
    report['output']={'bytes':len(b),'sha256':hashlib.sha256(b).hexdigest(),'git_blob':hashlib.sha1(f'blob {len(b)}\0'.encode('ascii')+b).hexdigest()}
    stage('build regression',[sys.executable,'tests/build-regression.py',*flags],parse=True)
    node=shutil.which('node')
    if node:stage('model and JS syntax',[node,'tests/mock-regression.js'],parse=True)
    else:report['stages']['model and JS syntax']={'status':'FAIL','diagnostic':'Node.js is not installed; no model/syntax PASS claimed.'}
    if args.browser:
        for suite in ('core','ux01a','ux01b','ux01c'):
            stage('browser '+suite,[sys.executable,'tests/browser-regression.py','--suite',suite],parse=True)
        for suite in ('lifecycle','storage'):
            stage('scenario '+suite,[sys.executable,'tests/scenario-regression.py','--suite',suite],parse=True)
        stage('rich scenario',[sys.executable,'tests/rich-regression.py'],parse=True)
        stage('M01 entry maintenance',[sys.executable,'tests/entry-maintenance-regression.py'],parse=True)
        stage('M02 judgment desk',[sys.executable,'tests/print-desk-regression.py'],parse=True)
        stage('M03 interface maintenance',[sys.executable,'tests/m03-regression.py'],parse=True)
    else:
        skipped('browser content','Run with --browser and installed Playwright/Chromium')
        skipped('scenario UI','Run with --browser and installed Playwright/Chromium')
    if args.windows:stage('HTTP windows',[sys.executable,'tests/window-regression.py'],parse=True,timeout=60)
    else:skipped('HTTP windows','Run with --windows in a browser environment supporting loopback HTTP and popups')
else:
    for name in ('build regression','model and JS syntax','browser content','HTTP windows'):
        skipped(name,'Generated HTML is stale or invalid; fix the build before testing.')

if any(x['status']=='FAIL' for x in report['stages'].values()):report['status']='FAIL'
elif any(x['status']=='BLOCKED' for x in report['stages'].values()):report['status']='BLOCKED'
elif any(x['status']=='NOT_EXECUTED' for x in report['stages'].values()):report['status']='PASS_WITH_NOTES'
print('\n== SUMMARY ==',flush=True)
for name,entry in report['stages'].items():print(f"{name}: {entry['status']}"+(f" ({entry['count']} checks)" if 'count' in entry else ''))
print('Overall: '+report['status'])
if report_path:report_path.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
sys.exit(1 if report['status']=='FAIL' else 2 if report['status']=='BLOCKED' else 0)
