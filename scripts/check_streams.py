import concurrent.futures, json, re, urllib.request
from pathlib import Path
rows=re.findall(r'Channel\("([^"]+)","([^"]+)","(https://[^"]+)"',Path("app/src/main/java/com/olgun/tv/MainActivity.kt").read_text())
def check(row):
    name,category,url=row
    try:
        with urllib.request.urlopen(urllib.request.Request(url,headers={"User-Agent":"TV-directory-link-check/1.0"}),timeout=15) as response:
            return dict(name=name,url=url,status=response.status,reachable=response.status==200,final_url=response.url,playback_verified=False)
    except Exception as e:
        return dict(name=name,url=url,reachable=False,error=str(e),playback_verified=False)
with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:
    results=list(pool.map(check,rows))
Path("stream-report.json").write_text(json.dumps(results,ensure_ascii=False,indent=2))
print("Reachable pages:",sum(x["reachable"] for x in results),"of",len(results))
