import concurrent.futures, json, re, urllib.request
from pathlib import Path
rows=re.findall(r'Channel\("([^"]+)","([^"]+)","(https://[^"]+)"',Path("app/src/main/java/com/olgun/tv/MainActivity.kt").read_text())
def check(row):
    name,category,url=row
    try:
        with urllib.request.urlopen(urllib.request.Request(url,headers={"User-Agent":"Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"}),timeout=15) as response:
            body=response.read(300000).decode("utf-8",errors="ignore")
            title=re.search(r"<title[^>]*>(.*?)</title>",body,re.I|re.S)
            heading=title.group(1) if title else ""
            blocked=bool(re.search(r"access denied|403 forbidden|404 not found|page not found|just a moment|request blocked|error 3030|sayfa bulunamadı|not available in your region",heading,re.I))
            return dict(name=name,url=url,status=response.status,reachable=response.status==200 and not blocked,final_url=response.url,playback_verified=False,title=heading)
    except Exception as e:
        return dict(name=name,url=url,reachable=False,error=str(e),playback_verified=False)
with concurrent.futures.ThreadPoolExecutor(max_workers=16) as pool:
    results=list(pool.map(check,rows))
Path("stream-report.json").write_text(json.dumps(results,ensure_ascii=False,indent=2))
print("Reachable pages:",sum(x["reachable"] for x in results),"of",len(results))
