#!/usr/bin/env python3
"""Exercise the actual builder in disposable copies, not the working demo."""
import argparse
import hashlib
import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('--verify-baseline', action='store_true')
args = parser.parse_args()
original = (ROOT/'index.html').read_bytes()
original_manifest = (ROOT/'manifest.json').read_bytes()
manifest = json.loads(original_manifest)
checks = []


def run(root, *flags):
    return subprocess.run([sys.executable, str(root/'build.py'), *flags], cwd=root,
                          capture_output=True, text=True, encoding='utf-8', timeout=30)


def expect(result, ok=True, phrase=None):
    if (result.returncode == 0) != ok or (phrase and phrase not in result.stdout+result.stderr):
        raise AssertionError(f'Unexpected build result: {result.returncode}\n{result.stdout}\n{result.stderr}')


def temp_demo(parent):
    root = Path(parent)/'demo'
    root.mkdir()
    for name in ['src','mock']:
        shutil.copytree(ROOT/name,root/name)
    for name in ['build.py','manifest.json','index.html']:
        shutil.copyfile(ROOT/name,root/name)
    return root


def write_manifest(root, fn):
    m = json.loads(original_manifest)
    fn(m)
    (root/'manifest.json').write_text(json.dumps(m,indent=2)+'\n',encoding='utf-8')


def check(label, fn):
    with tempfile.TemporaryDirectory(prefix='qsp-build-reg-') as tmp:
        fn(temp_demo(tmp))
    checks.append(label)
    print('PASS '+label, flush=True)


def reject(root, mutate, phrase, flags=()):
    mutate(root)
    before = (root/'index.html').read_bytes()
    expect(run(root,*flags),False,phrase)
    assert (root/'index.html').read_bytes() == before, 'Failed build changed output'


def clean(root):
    (root/'index.html').unlink()
    flags=['--verify-baseline'] if args.verify_baseline else []
    expect(run(root,*flags))
    assert (root/'index.html').read_bytes()==original
    expect(run(root,'--check',*flags))
    before=(root/'index.html').stat().st_mtime_ns
    expect(run(root,*flags),True,'UNCHANGED')
    assert (root/'index.html').stat().st_mtime_ns==before


def intentional_edit(root):
    src=root/manifest['css'][-1]
    src.write_bytes(src.read_bytes()+b'\n/* build regression only */\n')
    expect(run(root,'--check'),False,'missing or stale')
    assert (root/'index.html').read_bytes()==original
    expect(run(root))
    assert (root/'index.html').read_bytes()!=original
    expect(run(root,'--check'))
    assert (root/'manifest.json').read_bytes()==original_manifest
    if args.verify_baseline:
        expect(run(root,'--verify-baseline'),False,'migration baseline')


def changed_order(root):
    def swap(m):
        m['css'][0],m['css'][1]=m['css'][1],m['css'][0]
    reject(root,lambda r:write_manifest(r,swap),'migration baseline',('--verify-baseline',))


def extra_script(root):
    p=root/manifest['template'];p.write_bytes(p.read_bytes().replace(b'</head>',b'<SCRIPT src="external.js"></SCRIPT></head>',1))


def symlink_source(root):
    p=root/manifest['javascript'][0];target=root/'outside.js';target.write_bytes(p.read_bytes());p.unlink();p.symlink_to(target)


def duplicate_key(root):
    p=root/'manifest.json';p.write_bytes(p.read_bytes().replace(b'{',b'{"schema":1,',1))


check('Clean build, byte equality and unchanged rebuild',clean)
check('Intentional source edit rebuilds; stale output and immutable baseline separated',intentional_edit)
check('Missing listed file rejected atomically',lambda r:reject(r,lambda d:(d/manifest['css'][0]).unlink(),'Missing source'))
check('Duplicate source entry rejected',lambda r:reject(r,lambda d:write_manifest(d,lambda m:m['css'].append(m['css'][0])),'Duplicate fragment'))
check('Removed manifest entry rejected',lambda r:reject(r,lambda d:write_manifest(d,lambda m:m['javascript'].pop()),'missing from manifest'))
check('New unlisted source rejected',lambda r:reject(r,lambda d:(d/'mock/unlisted.js').write_bytes(b'// test\n'),'missing from manifest'))
check('Invalid relative path rejected',lambda r:reject(r,lambda d:write_manifest(d,lambda m:m['javascript'].__setitem__(0,'../outside.js')),'Invalid source path'))
check('Symlink source rejected',lambda r:reject(r,symlink_source,'Symbolic links'))
check('Wrong extension rejected',lambda r:reject(r,lambda d:write_manifest(d,lambda m:m['css'].__setitem__(0,m['javascript'][0])),'Invalid source path'))
check('Duplicate manifest key rejected',lambda r:reject(r,duplicate_key,'Duplicate JSON key'))
check('Missing template marker rejected',lambda r:reject(r,lambda d:(d/manifest['template']).write_bytes(b'<html></html>'),'Template tokens'))
check('Additional external script rejected',lambda r:reject(r,extra_script,'additional or noncanonical script tag'))
check('Invalid UTF-8 rejected',lambda r:reject(r,lambda d:(d/manifest['javascript'][0]).write_bytes(b'\xff'),'codec'))
check('Unexpected CRLF rejected',lambda r:reject(r,lambda d:(d/manifest['javascript'][0]).write_bytes(b'// test\r\n'),'UTF-8/LF'))
check('Changed output path rejected',lambda r:reject(r,lambda d:write_manifest(d,lambda m:m.__setitem__('output','other.html')),'Unsupported manifest'))
if args.verify_baseline:
    check('Cascade order drift rejected during migration verification',changed_order)
assert (ROOT/'index.html').read_bytes()==original and (ROOT/'manifest.json').read_bytes()==original_manifest
print(json.dumps({'status':'PASS','count':len(checks),'checks':checks,
                  'baseline_mode':args.verify_baseline,'tested_output_sha256':hashlib.sha256(original).hexdigest()},ensure_ascii=False))
