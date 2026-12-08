#!/usr/bin/env python3
"""Opt-in genuine same-origin HTTP window/storage smoke checks.

Starts a disposable loopback-only static server. No external resources,
no application backend, no user's browser profile or actual account data.
Requires Playwright/Chromium and an environment allowing normal HTTP navigation.
"""
from functools import partial
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from threading import Thread
import json
import os
import shutil
import sys

from playwright.sync_api import sync_playwright, Error as BrowserError

ROOT=Path(__file__).resolve().parents[1]
HTML=(ROOT/'index.html').read_bytes()
checks=[]
errors=[]
external=[]


class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        if self.path.split('?',1)[0] in ('/','/index.html'):
            self.send_response(200)
            self.send_header('Content-Type','text/html; charset=utf-8')
            self.send_header('Content-Length',str(len(HTML)))
            self.end_headers()
            self.wfile.write(HTML)
        else:
            self.send_error(404)
    def log_message(self,*args):pass


def check(name,condition=True):
    if not condition:raise AssertionError(name)
    checks.append(name)
    print('PASS '+name,flush=True)


def blocked(reason):
    print(json.dumps({'status':'BLOCKED','reason':reason,'count':len(checks),'checks':checks},ensure_ascii=False))
    sys.exit(2)


try:
    server=ThreadingHTTPServer(('127.0.0.1',0),Handler)
except OSError as exc:
    blocked('Cannot create a loopback HTTP server: '+str(exc))
thread=Thread(target=server.serve_forever,daemon=True)
thread.start()
origin=f'http://127.0.0.1:{server.server_port}'
url=origin+'/index.html'
try:
    with sync_playwright() as pw:
        launch={'headless':True,'args':['--disable-dev-shm-usage']}
        exe=os.environ.get('QSP_CHROMIUM') or shutil.which('chromium')
        if exe:launch['executable_path']=exe
        if hasattr(os,'geteuid') and os.geteuid()==0:launch['args'].append('--no-sandbox')
        browser=pw.chromium.launch(**launch)
        context=browser.new_context(viewport={'width':1440,'height':900})
        context.on('page',lambda p:p.on('pageerror',lambda e:errors.append(str(e))))
        context.on('request',lambda r:external.append(r.url) if r.url.startswith(('http:','https:')) and not r.url.startswith(origin+'/') else None)
        home=context.new_page()
        try:
            response=home.goto(url+'?scenario=default',wait_until='load',timeout=6000)
        except BrowserError as exc:
            # Do not turn a denied navigation into a successful storage test.
            msg=str(exc)
            if any(x in msg for x in ('ERR_BLOCKED_BY_CLIENT','ERR_BLOCKED_BY_ADMINISTRATOR','ERR_ACCESS_DENIED','ERR_CONNECTION_REFUSED','ERR_PROXY_CONNECTION_FAILED','ERR_TUNNEL_CONNECTION_FAILED','ERR_NETWORK_ACCESS_DENIED')):
                blocked('Browser cannot navigate to the loopback origin: '+msg)
            raise
        check('HTTP navigation returns the actual standalone HTML',response is not None and response.ok)
        home.locator('.home-dashboard').wait_for(timeout=5000)
        check('Independent public homepage',home.evaluate("view.sym===''&&stored===true"))
        with home.expect_popup(timeout=5000) as popup:
            home.locator('[data-action="openPair"][data-id="BTC"]').first.click()
        btc=popup.value
        btc.locator('#candles').wait_for(timeout=5000)
        check('Actual BTC popup and distinct homepage',btc.evaluate("view.sym==='BTC'&&view.page==='market'&&stored===true") and home.evaluate("view.sym===''"))
        btc.locator('.nav-item[data-id="strategy"]').click()
        btc.locator('[data-action="newStrategy"]').click()
        btc.locator('[data-bind="name"]').fill('QSP 窗口隔离回归')
        btc.locator('[data-action="saveEditor"]').click()
        btc.locator('#strategyResults').wait_for(timeout=5000)
        btc.wait_for_function("state.pairs.BTC.strategies.some(s=>s.name==='QSP 窗口隔离回归')")
        revision=btc.evaluate('state.rev')
        home.wait_for_function("state.pairs.BTC.strategies.some(s=>s.name==='QSP 窗口隔离回归')")
        check('Native storage event synchronizes source save and revision',home.evaluate('state.rev')==revision)
        btc.reload(wait_until='load',timeout=6000)
        btc.locator('#candles').wait_for(timeout=5000)
        check('Real HTTP reload restores BTC identity and saved state',btc.evaluate("view.sym==='BTC'&&state.pairs.BTC.strategies.some(s=>s.name==='QSP 窗口隔离回归')") and btc.evaluate('state.rev')==revision)
        with home.expect_popup(timeout=5000) as eth_popup:
            home.locator('[data-action="openPair"][data-id="ETH"]').first.click()
        eth=eth_popup.value
        eth.locator('#candles').wait_for(timeout=5000)
        check('Independent ETH window, no cross-symbol strategy insertion',eth.evaluate("view.sym==='ETH'&&!state.pairs.ETH.strategies.some(s=>s.name==='QSP 窗口隔离回归')") and btc.evaluate("view.sym==='BTC'"))
        # UX02-A: new isolated scenario in the same origin. Original windows keep default scope.
        default_key=home.evaluate('KEY');default_raw=home.evaluate('localStorage.getItem(KEY)')
        home.locator('.scenario-entry').click();home.locator('dialog [data-action="scenarioChoose"][data-id="v4-start"]').click();home.locator('#confirmDialogYes').click()
        home.wait_for_function("scenarioId==='v4-start'&&stored")
        check('Native switch changes scenario URL while old windows retain default key',home.evaluate("new URLSearchParams(location.search).get('scenario')==='v4-start'") and btc.evaluate('KEY')==default_key and eth.evaluate('KEY')==default_key)
        with home.expect_popup(timeout=5000) as v4_popup:
            home.locator('[data-action="openPair"][data-id="BTC"]').first.click()
        v4=v4_popup.value;v4.locator('#candles').wait_for(timeout=5000)
        check('Native V4 BTC popup is separate from default BTC window',v4 is not btc and v4.evaluate("scenarioId==='v4-start'&&view.sym==='BTC'&&KEY!==DEFAULT_STORAGE_KEY&&state.demoScenario==='v4-start'"))
        v4.locator('.nav-item[data-id="strategy"]').click();v4.locator('[data-action="newStrategy"]').click();v4.locator('[data-bind="name"]').fill('V4 窗口回归策略');v4.locator('[data-action="saveEditor"]').click();v4.locator('#strategyResults').wait_for(timeout=5000)
        home.wait_for_function("state.pairs.BTC.strategies.some(s=>s.name==='V4 窗口回归策略')")
        check('Native same-scenario storage synchronization with default isolation',home.evaluate('localStorage.getItem(DEFAULT_STORAGE_KEY)')==default_raw and btc.evaluate("!state.pairs.BTC.strategies.some(s=>s.name==='V4 窗口回归策略')"))
        v4.reload(wait_until='load',timeout=6000);v4.locator('#candles').wait_for(timeout=5000)
        check('Native reload restores explicit V4 scenario and its saved progress',v4.evaluate("scenarioId==='v4-start'&&state.pairs.BTC.strategies.some(s=>s.name==='V4 窗口回归策略')"))
        v4_raw=v4.evaluate('localStorage.getItem(KEY)');home.locator('.scenario-entry').click();home.locator('dialog [data-action="scenarioChoose"][data-id="default"]').click();home.locator('#confirmDialogYes').click()
        check('Native switch back restores default without rewriting V4',home.evaluate("scenarioId==='default'&&JSON.stringify(state)===localStorage.getItem(KEY)") and home.evaluate('localStorage.getItem(KEY)')==default_raw and v4.evaluate('localStorage.getItem(KEY)')==v4_raw)
        check('No script errors or external HTTP requests',not errors and not external)
        context.close();browser.close()
finally:
    server.shutdown();server.server_close();thread.join(timeout=3)
print(json.dumps({'status':'PASS','count':len(checks),'checks':checks,'mode':'Genuine loopback HTTP / fresh Chromium context','limitations':['Representative independent window/reload/storage smoke checks; not all races or storage failure cases.']},ensure_ascii=False))
