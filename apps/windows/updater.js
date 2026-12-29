// Looks for a newer game on the web, checks that it is genuine, and keeps it for this and every later start.
const fs=require('fs'),path=require('path'),crypto=require('crypto');
module.exports=function({dir,url,pub,bundled,get}){
  const key=crypto.createPublicKey({key:Buffer.from(pub,'base64'),format:'der',type:'spki'}),man=path.join(dir,'update.json'),trying=path.join(dir,'trying'),file=v=>path.join(dir,'game-'+v+'.html');
  const parse=t=>{const m=JSON.parse(t);if(!Number.isInteger(m.version)||!/^[0-9a-f]{64}$/.test(m.sha256))throw Error('bad manifest');if(!crypto.verify('sha256',Buffer.from('dawn|'+m.version+'|'+m.sha256),key,Buffer.from(m.sig,'base64')))throw Error('not signed by us');return m};
  const sha=b=>crypto.createHash('sha256').update(b).digest('hex');
  const read=f=>{try{return fs.readFileSync(f,'utf8')}catch(e){return null}};
  function current(){ // the newest good copy on this computer, or null to use the one inside the app
    try{const m=parse(read(man));if(m.version<=bundled)return null;if(read(trying)===String(m.version))return null; // it did not start last time
      if(sha(fs.readFileSync(file(m.version)))!==m.sha256)return null;return{version:m.version,file:file(m.version)}}catch(e){return null}
  }
  return{current,
    starting(v){fs.mkdirSync(dir,{recursive:true});fs.writeFileSync(trying,String(v))},
    started(){try{fs.unlinkSync(trying)}catch(e){}},
    async check(){
      const have=(current()||{version:bundled}).version,bad=Number(read(trying))||0,m=parse((await get(url+'update.json?t='+Date.now(),20000)).toString('utf8'));
      if(m.version<=have||m.version===bad)return null;
      const b=await get(url+'game.html?v='+m.version,12e6);if(sha(b)!==m.sha256)throw Error('damaged download');
      fs.mkdirSync(dir,{recursive:true});fs.writeFileSync(file(m.version)+'.part',b);fs.renameSync(file(m.version)+'.part',file(m.version));
      fs.writeFileSync(man+'.part',JSON.stringify(m));fs.renameSync(man+'.part',man);
      for(const f of fs.readdirSync(dir))if(/^game-\d+\.html$/.test(f)&&f!=='game-'+m.version+'.html'&&f!=='game-'+have+'.html')fs.unlinkSync(path.join(dir,f));
      return m.version;
    }};
};
