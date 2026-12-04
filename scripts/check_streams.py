import concurrent.futures
import json
import re
import subprocess
from pathlib import Path

source = Path("app/src/main/java/com/olgun/tv/MainActivity.kt").read_text()
rows = re.findall(r'Channel\("([^"]+)","([^"]+)","(https://[^"]+)",true', source)
def check(row):
    name, category, url = row
    try:
        p = subprocess.run(["ffmpeg","-nostdin","-v","error","-rw_timeout","12000000","-user_agent","TV Android Media3","-i",url,"-map","0:v:0","-frames:v","10","-f","framehash","-"],capture_output=True,text=True,timeout=35)
        frames = [x for x in p.stdout.splitlines() if x and not x.startswith("#")]
        return dict(name=name,category=category,url=url,passed=p.returncode==0 and len(frames)>=10,frames=len(frames),error=p.stderr[-600:])
    except Exception as e:
        return dict(name=name,category=category,url=url,passed=False,error=str(e))
with concurrent.futures.ThreadPoolExecutor(max_workers=6) as pool:
    results=list(pool.map(check,rows))
Path("stream-report.json").write_text(json.dumps(results,ensure_ascii=False,indent=2))
print("Passed:",sum(x["passed"] for x in results),"of",len(results))
