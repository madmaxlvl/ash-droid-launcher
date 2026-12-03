#!/usr/bin/env python3
"""Bounded regression runner for the actual pinned MRI CLI, not a mock VM."""
import os, pathlib, resource, subprocess, sys, tempfile
mode, build, fixture = sys.argv[1], pathlib.Path(sys.argv[2]).resolve(), pathlib.Path(sys.argv[3]).resolve()
base = pathlib.Path(tempfile.mkdtemp(prefix='pfd-ruby-paths-'))
def run(name, locale, action):
    directory=base/name;directory.mkdir(parents=True,exist_ok=True)
    environment=os.environ.copy()
    for key in ('RUBYOPT','RUBYLIB','RUBYGEMS_GEMDEPS'):environment.pop(key,None)
    environment.update(LC_ALL=locale,LD_LIBRARY_PATH=str(build)+os.pathsep+environment.get('LD_LIBRARY_PATH',''))
    result=subprocess.run([str(build/'ruby'),'--disable-gems','-EUTF-8:UTF-8',str(fixture),action],
        cwd=directory,env=environment,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=20,
        preexec_fn=lambda:resource.setrlimit(resource.RLIMIT_CORE,(0,0)))
    output=result.stdout.decode('utf-8',errors='replace')
    print(name,locale,'exit',result.returncode,flush=True)
    print(output[:2500],flush=True)
    return result.returncode,output
if mode=='control':
    code,out=run('ASCII-game','C','control')
    assert code==0 and '100 binary Zlib round trips passed' in out,out
    assert 'filesystem=US-ASCII' in out,out
    code,out=run('PokéFusionDS','C','control')
    assert code!=0 and 'stack level too deep' in out,out
    print('Ruby Unicode control: ASCII succeeds; UTF-8 directory reproduces require/converter stack overflow',flush=True)
elif mode=='fixed':
    cases=[('ASCII-game','C'),('PokéFusionDS','C'),('融合/game','C'),
        ('ROMs/Pokemon Infinite Fusion/PokéFusionDS/kanto/game','C'),
        ('ROMs/Pokemon Infinite Fusion/PokéFusionDS/hoenn/game','C.UTF-8'),('PokéFusionDS café','C.UTF-8')]
    for name,locale in cases:
        code,out=run(name,locale,'fixed')
        assert code==0 and 'Unicode require and binary save round trips passed' in out,out
        assert 'filesystem=UTF-8 locale=UTF-8 external=UTF-8 internal=UTF-8' in out,out
    print('Ruby Unicode bootstrap: 2 controls and 6 patched scenarios passed',flush=True)
else:raise ValueError(mode)
