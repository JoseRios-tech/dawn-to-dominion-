# release.py VERSION : packs source/dawn-to-dominion.html into game.html and signs update.json
# DAWN_KEY must be the path of the private signing key (.jks) and DAWN_KEY_PASS its password. Never put either in this repository.
import re,sys,base64,hashlib,json,subprocess,os,tempfile
R=os.path.dirname(os.path.dirname(os.path.abspath(__file__)));v=int(sys.argv[1]);out=R;key=os.environ['DAWN_KEY'];os.environ['DAWN_KEY_PASS']
h=open(R+'/source/dawn-to-dominion.html',encoding='utf8').read()
lib=open(R+'/tools/vendor/three.min.js',encoding='utf8').read().replace('</script','<\\/script')
h,n=re.subn(r'<script src="https://cdnjs[^"]*three[^"]*"></script>',lambda m:'<script>'+lib+'</script>',h);assert n==1
h,n=re.subn(r'<link[^>]*fonts\.g[^>]*>','',h)
F=R+'/tools/vendor/cinzel-latin-%d-normal.woff2'
face=''.join('@font-face{font-family:Cinzel;font-weight:%d;src:url(data:font/woff2;base64,%s) format("woff2")}'%(w,base64.b64encode(open(F%w,'rb').read()).decode()) for w in (600,800))
h=h.replace('<style>','<style>'+face+'#newv{position:fixed;left:50%;top:max(14px,env(safe-area-inset-top));transform:translateX(-50%);z-index:30;display:none;align-items:center;gap:12px;padding:10px 12px 10px 18px;background:#2a1b0e;border:1px solid #c9a24a;border-radius:8px;color:#f6ead0;font:600 15px/1.3 system-ui,sans-serif;white-space:nowrap}.intro #newv.on{display:flex}#newv button{margin:0}#ver{display:block;margin-top:8px;opacity:.7;font-size:13px}',1)
h=h.replace('</body>','<div id="newv" role="status">A new version is ready <button>Update now</button></div><script>window.BUILD=%d;window.updateReady=n=>document.getElementById("newv").classList.add("on");document.querySelector("#newv button").onclick=()=>{location.href="dawn:update"};{const s=document.createElement("small");s.id="ver";s.textContent="Version "+BUILD;document.getElementById("cfg").append(s)}requestAnimationFrame(()=>requestAnimationFrame(()=>{window.gameRuns=typeof E!=="undefined"&&E.length>0&&!!document.getElementById("start")}))</script></body>'%v,1)
assert 'window.BUILD=' in h
b=h.encode();open(out+'/game.html','wb').write(b);sha=hashlib.sha256(b).hexdigest()
with tempfile.TemporaryDirectory() as t:
    subprocess.run(['keytool','-importkeystore','-srckeystore',key,'-srcstorepass:env','DAWN_KEY_PASS','-destkeystore',t+'/k','-deststoretype','PKCS12','-deststorepass:env','DAWN_KEY_PASS','-srcalias','dawn'],check=True,capture_output=True)
    pem=subprocess.run(['openssl','pkcs12','-in',t+'/k','-passin','env:DAWN_KEY_PASS','-nocerts','-nodes'],check=True,capture_output=True).stdout
    fd=os.open(t+'/p',os.O_CREAT|os.O_WRONLY,0o600);os.write(fd,pem);os.close(fd)
    sig=subprocess.run(['openssl','dgst','-sha256','-sign',t+'/p'],input=('dawn|%d|%s'%(v,sha)).encode(),capture_output=True,check=True).stdout
json.dump({'version':v,'sha256':sha,'sig':base64.b64encode(sig).decode()},open(out+'/update.json','w'));print(v,len(b),sha[:12],'external links:',re.findall(r'(?:src|href)="(https?:[^"]+)',h.replace(lib,''))[:5])

# a small zip for playing in any browser: one click to download, nothing to install
import zipfile
_root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
_txt = ('DAWN TO DOMINION\r\nA Rivers Gaming game\r\n\r\n1. Unzip this folder (right-click it, then Extract All).\r\n2. Double-click "Dawn to Dominion.html". It opens in your browser.\r\n\r\n'
        'Use Chrome, Edge or Firefox. No internet is needed to play.\r\nPress F11 for full screen.\r\n')
if os.path.isdir(os.path.join(_root, 'downloads')):
    with zipfile.ZipFile(os.path.join(_root, 'downloads', 'Dawn-to-Dominion-Play.zip'), 'w', zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        z.write(os.path.join(_root, 'game.html'), 'Dawn to Dominion/Dawn to Dominion.html')
        z.writestr('Dawn to Dominion/READ ME FIRST.txt', _txt)
