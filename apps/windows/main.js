const {app,BrowserWindow,Menu,net}=require('electron'),path=require('path'),cfg=require('./update-config.json');
let win,up,running=0;
const get=async(u,max)=>{const r=await net.fetch(u,{cache:'no-store',signal:AbortSignal.timeout(60000)});if(!r.ok)throw Error('web '+r.status);const b=Buffer.from(await r.arrayBuffer());if(b.length>max)throw Error('too big');return b};
function open(){const c=up.current();running=c?c.version:0;if(c)up.starting(c.version);win.loadFile(c?c.file:path.join(__dirname,'game.html'))}
async function look(){try{const v=await up.check();if(v)win.webContents.executeJavaScript('window.updateReady&&updateReady('+v+')')}catch(e){console.log('update check:',e.message)}}
if(!app.requestSingleInstanceLock())app.quit();
else{
  app.on('second-instance',()=>{if(win){if(win.isMinimized())win.restore();win.focus()}});
  app.commandLine.appendSwitch('ignore-gpu-blocklist');
  app.commandLine.appendSwitch('force_high_performance_gpu'); // laptops with two graphics cards use the strong one
  app.whenReady().then(()=>{
    up=require('./updater.js')({dir:path.join(app.getPath('userData'),'update'),url:process.env.DAWN_TEST_URL&&!app.isPackaged?process.env.DAWN_TEST_URL:cfg.url,pub:cfg.pub,bundled:cfg.version,get});
    Menu.setApplicationMenu(null);
    win=new BrowserWindow({width:1360,height:900,minWidth:800,minHeight:600,backgroundColor:'#140a10',title:'Dawn to Dominion',show:false,webPreferences:{contextIsolation:true,nodeIntegration:false,sandbox:true}});
    win.once('ready-to-show',()=>{win.maximize();win.setFullScreen(true);win.show()});
    win.webContents.on('before-input-event',(e,k)=>{if(k.type==='keyDown'&&k.key==='F11'){win.setFullScreen(!win.isFullScreen());e.preventDefault()}});
    win.webContents.setWindowOpenHandler(()=>({action:'deny'}));
    win.webContents.on('will-navigate',(e,u)=>{e.preventDefault();if(u==='dawn:update')setImmediate(open)});
    // a new version that fails to start is dropped, and the last good one opens instead
    win.webContents.on('did-finish-load',()=>setTimeout(async()=>{if(!running)return;let ok=false;try{ok=await win.webContents.executeJavaScript('window.gameRuns===true')}catch(e){}if(ok)up.started();else open()},2500));
    open();setTimeout(look,4000);setInterval(look,6*3600e3);
  });
  app.on('window-all-closed',()=>app.quit());
}
